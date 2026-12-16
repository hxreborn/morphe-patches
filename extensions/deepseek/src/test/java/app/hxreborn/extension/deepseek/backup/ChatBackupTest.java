/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.deepseek.backup;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import android.content.Context;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class ChatBackupTest {

    private static final String ACCOUNT_DATABASE = "deepseek_chat_e5e907a0-0021-44e9-9703-64285395bb4d.db";

    private static final String ACCOUNT_WAL = ACCOUNT_DATABASE + "-wal";

    private static final String TOKEN_DATABASE = "deepseek_chat.db";

    private static final String[] OTHER_DATABASES = { "npth_log.db", "apm_monitor_t1.db", "lib_log_queue.db",
            "8f2c@bd_tea_agent.db" };

    private TimeZone defaultZone;

    private Context context;

    @Before
    public void prepare() {
        this.defaultZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        this.context = RuntimeEnvironment.getApplication();
        File directory = this.context.getDatabasePath("chat").getParentFile();
        directory.mkdirs();
        for (File file : directory.listFiles()) {
            file.delete();
        }
    }

    @After
    public void restoreZone() {
        TimeZone.setDefault(this.defaultZone);
    }

    @Test
    public void acceptAnAccountDatabaseAndRejectItsWal() {
        Assert.assertTrue(ChatBackup.isAccountDatabase(ACCOUNT_DATABASE));
        Assert.assertFalse(ChatBackup.isAccountDatabase(ACCOUNT_WAL));
    }

    @Test
    public void rejectTheTokenDatabase() {
        Assert.assertFalse(ChatBackup.isAccountDatabase(TOKEN_DATABASE));
        Assert.assertFalse(ChatBackup.isAccountDatabase(TOKEN_DATABASE + "-wal"));
    }

    @Test
    public void rejectEveryOtherHostDatabase() {
        for (String name : OTHER_DATABASES) {
            Assert.assertFalse(name, ChatBackup.isAccountDatabase(name));
            Assert.assertFalse(name, ChatBackup.isAccountDatabase(name + "-wal"));
        }
    }

    @Test
    public void rejectSharedMemoryAndJournalFiles() {
        Assert.assertFalse(ChatBackup.isAccountDatabase(ACCOUNT_DATABASE + "-shm"));
        Assert.assertFalse(ChatBackup.isAccountDatabase(ACCOUNT_DATABASE + "-journal"));
    }

    @Test
    public void nameTheZipAfterTheLocalTime() {
        Assert.assertEquals("deepseek_chat_backup_19700101_000000.zip", ChatBackup.backupFileName(0));
        Assert.assertEquals("deepseek_chat_backup_20261214_201530.zip",
                ChatBackup.backupFileName(1797279330000L));
    }

    @Test
    public void listOnlyAccountDatabases() throws IOException {
        write(ACCOUNT_DATABASE, "chats");
        write(ACCOUNT_WAL, "log");
        write(TOKEN_DATABASE, "token");
        for (String name : OTHER_DATABASES) {
            write(name, "other");
        }

        Assert.assertEquals(1, ChatBackup.databaseFiles(this.context).size());
        Assert.assertEquals(ACCOUNT_DATABASE, ChatBackup.databaseFiles(this.context).get(0).getName());
    }

    @Test
    public void listNothingWhenNoAccountDatabaseExists() throws IOException {
        write(TOKEN_DATABASE, "token");

        Assert.assertTrue(ChatBackup.databaseFiles(this.context).isEmpty());
    }

    @Test
    public void changeTheSignatureWhenTheWalGrows() throws IOException {
        File database = write(ACCOUNT_DATABASE, "chats");
        long[] before = ChatBackup.signature(database);
        write(ACCOUNT_WAL, "log");

        Assert.assertFalse(Arrays.equals(before, ChatBackup.signature(database)));
    }

    @Test
    public void keepTheSignatureWhenNothingChanged() throws IOException {
        File database = write(ACCOUNT_DATABASE, "chats");
        write(ACCOUNT_WAL, "log");

        Assert.assertArrayEquals(ChatBackup.signature(database), ChatBackup.signature(database));
    }

    @Test
    public void zipTheDatabaseAndWalWithoutTheToken() throws IOException {
        write(ACCOUNT_DATABASE, "chats");
        write(ACCOUNT_WAL, "log");
        write(TOKEN_DATABASE, "token");
        ByteArrayOutputStream zip = new ByteArrayOutputStream();

        ChatBackup.writeZip(this.context, zip);

        Map<String, String> entries = read(zip.toByteArray());
        Assert.assertEquals(2, entries.size());
        Assert.assertEquals("chats", entries.get(ACCOUNT_DATABASE));
        Assert.assertEquals("log", entries.get(ACCOUNT_WAL));
    }

    @Test
    public void zipADatabaseWithoutAWal() throws IOException {
        write(ACCOUNT_DATABASE, "chats");
        ByteArrayOutputStream zip = new ByteArrayOutputStream();

        ChatBackup.writeZip(this.context, zip);

        Assert.assertEquals(1, read(zip.toByteArray()).size());
    }

    @Test
    public void writeNothingWhenNoDatabaseExists() throws IOException {
        write(TOKEN_DATABASE, "token");
        ByteArrayOutputStream zip = new ByteArrayOutputStream();

        int written = ChatBackup.writeZip(this.context, zip);

        Assert.assertEquals(0, written);
        Assert.assertEquals(0, zip.size());
    }

    @Test
    public void countTheDatabasesWritten() throws IOException {
        write(ACCOUNT_DATABASE, "chats");

        Assert.assertEquals(1, ChatBackup.writeZip(this.context, new ByteArrayOutputStream()));
    }

    @Test
    public void sweepStagedCopiesLeftByAnEarlierRun() throws IOException {
        write(ACCOUNT_DATABASE, "chats");
        File staging = new File(this.context.getCacheDir(), "hx_chat_backup");
        Assert.assertTrue(staging.mkdirs());
        Assert.assertTrue(new File(staging, "deepseek_chat_old.db").createNewFile());

        ChatBackup.writeZip(this.context, new ByteArrayOutputStream());

        Assert.assertEquals(0, staging.listFiles().length);
    }

    @Test
    public void leaveNoStagedCopyBehind() throws IOException {
        write(ACCOUNT_DATABASE, "chats");
        write(ACCOUNT_WAL, "log");

        ChatBackup.writeZip(this.context, new ByteArrayOutputStream());

        File[] staged = new File(this.context.getCacheDir(), "hx_chat_backup").listFiles();
        Assert.assertEquals(0, staged.length);
    }

    private File write(String name, String content) throws IOException {
        File file = new File(this.context.getDatabasePath("chat").getParentFile(), name);
        try (FileOutputStream output = new FileOutputStream(file)) {
            output.write(content.getBytes(StandardCharsets.UTF_8));
        }
        return file;
    }

    private static Map<String, String> read(byte[] zip) throws IOException {
        Map<String, String> entries = new HashMap<>();
        try (ZipInputStream input = new ZipInputStream(new ByteArrayInputStream(zip))) {
            ZipEntry entry;
            while ((entry = input.getNextEntry()) != null) {
                ByteArrayOutputStream content = new ByteArrayOutputStream();
                byte[] buffer = new byte[256];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    content.write(buffer, 0, read);
                }
                entries.put(entry.getName(), new String(content.toByteArray(), StandardCharsets.UTF_8));
            }
        }
        return entries;
    }

}
