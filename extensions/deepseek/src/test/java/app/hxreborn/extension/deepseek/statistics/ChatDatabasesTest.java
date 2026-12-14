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
package app.hxreborn.extension.deepseek.statistics;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class ChatDatabasesTest {

    private static final String SESSION = "51cb785d-8dec-4ec3-8950-6e7e1d4ecc3c";

    private static final String REQUEST = "[{\"type\":\"REQUEST\",\"content\":\"Hello\"}]";

    private static final String REPLY = "[{\"type\":\"THINK\",\"content\":\"ab\"},"
            + "{\"type\":\"RESPONSE\",\"content\":\"Hi there\"}]";

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private SQLiteDatabase create(String name) throws IOException {
        return SQLiteDatabase.openOrCreateDatabase(this.folder.newFile(name), null);
    }

    private static void createSessionList(SQLiteDatabase database) {
        database.execSQL("CREATE TABLE chat_session_list(id TEXT PRIMARY KEY, current_message_id INTEGER, "
                + "inserted_at REAL DEFAULT 0 NOT NULL)");
    }

    private static void addSession(SQLiteDatabase database, String id, Long current, double insertedAt) {
        ContentValues values = new ContentValues();
        values.put("id", id);
        values.put("current_message_id", current);
        values.put("inserted_at", insertedAt);
        database.insertOrThrow("chat_session_list", null, values);
    }

    private static void createMessages(SQLiteDatabase database, String table) {
        database.execSQL("CREATE TABLE " + ChatDatabases.quoteIdentifier(table)
                + "(message_id INTEGER PRIMARY KEY NOT NULL, parent_id INTEGER, role TEXT, fragments TEXT)");
    }

    private static void addMessage(SQLiteDatabase database, String table, long id, Long parent, String role,
            String fragments) {
        ContentValues values = new ContentValues();
        values.put("message_id", id);
        values.put("parent_id", parent);
        values.put("role", role);
        values.put("fragments", fragments);
        database.insertOrThrow(ChatDatabases.quoteIdentifier(table), null, values);
    }

    @Test
    public void countOnlyTheCurrentBranchOfAChat() throws IOException {
        SQLiteDatabase database = create("deepseek_chat_one.db");
        createSessionList(database);
        addSession(database, SESSION, 2L, 1797000000);
        String table = ChatDatabases.MESSAGE_TABLE_PREFIX + SESSION;
        createMessages(database, table);
        addMessage(database, table, 1, null, "USER", REQUEST);
        addMessage(database, table, 2, 1L, "ASSISTANT", REPLY);
        addMessage(database, table, 3, 1L, "ASSISTANT", REPLY);
        database.close();

        ChatStatistics statistics = ChatDatabases.read(this.folder.getRoot());

        ChatCounts total = statistics.total();
        Assert.assertEquals(1, statistics.accounts.size());
        Assert.assertEquals(0, statistics.unreadable);
        Assert.assertEquals(1, total.chats);
        Assert.assertEquals(1, total.chatsWithMessages);
        Assert.assertEquals(1, total.yourMessages);
        Assert.assertEquals(1, total.replies);
        Assert.assertEquals(5, total.yourCharacters);
        Assert.assertEquals(8, total.replyCharacters);
        Assert.assertEquals(2, total.reasoningCharacters);
        Assert.assertEquals(1797000000L, total.oldestChatSeconds);
    }

    @Test
    public void readATableNameThatHoldsADoubleQuote() throws IOException {
        SQLiteDatabase database = create("deepseek_chat_one.db");
        createSessionList(database);
        String table = ChatDatabases.MESSAGE_TABLE_PREFIX + "a\"b";
        createMessages(database, table);
        addMessage(database, table, 1, null, "USER", REQUEST);
        database.close();

        ChatCounts total = ChatDatabases.read(this.folder.getRoot()).total();

        Assert.assertEquals(1, total.chatsWithMessages);
        Assert.assertEquals(1, total.yourMessages);
    }

    @Test
    public void useTheLargestMessageWhenTheSessionHasNoCurrentMessage() throws IOException {
        SQLiteDatabase database = create("deepseek_chat_one.db");
        createSessionList(database);
        addSession(database, SESSION, null, 5);
        String table = ChatDatabases.MESSAGE_TABLE_PREFIX + SESSION;
        createMessages(database, table);
        addMessage(database, table, 1, null, "USER", REQUEST);
        addMessage(database, table, 2, 1L, "ASSISTANT", REPLY);
        database.close();

        ChatCounts total = ChatDatabases.read(this.folder.getRoot()).total();

        Assert.assertEquals(2, total.messages());
    }

    @Test
    public void countAChatThatHasNoMessagesTable() throws IOException {
        SQLiteDatabase database = create("deepseek_chat_one.db");
        createSessionList(database);
        addSession(database, SESSION, 1L, 5);
        database.close();

        ChatCounts total = ChatDatabases.read(this.folder.getRoot()).total();

        Assert.assertEquals(1, total.chats);
        Assert.assertEquals(0, total.chatsWithMessages);
        Assert.assertEquals(0, total.messages());
    }

    @Test
    public void readADatabaseWithoutASessionList() throws IOException {
        SQLiteDatabase database = create("deepseek_chat_one.db");
        database.execSQL("CREATE TABLE other(a INTEGER)");
        database.close();

        ChatStatistics statistics = ChatDatabases.read(this.folder.getRoot());

        Assert.assertEquals(1, statistics.accounts.size());
        Assert.assertEquals(0, statistics.total().chats);
        Assert.assertEquals(0, statistics.unreadable);
    }

    @Test
    public void keepPartialCountsWhenOneTableLacksColumns() throws IOException {
        SQLiteDatabase database = create("deepseek_chat_one.db");
        createSessionList(database);
        String good = ChatDatabases.MESSAGE_TABLE_PREFIX + SESSION;
        createMessages(database, good);
        addMessage(database, good, 1, null, "USER", REQUEST);
        database.execSQL("CREATE TABLE \"" + ChatDatabases.MESSAGE_TABLE_PREFIX + "broken\"(message_id INTEGER)");
        database.close();

        ChatStatistics statistics = ChatDatabases.read(this.folder.getRoot());

        Assert.assertEquals(1, statistics.unreadable);
        Assert.assertEquals(1, statistics.total().yourMessages);
    }

    @Test
    public void reportAFileThatIsNotADatabase() throws IOException {
        File file = this.folder.newFile("deepseek_chat_two.db");
        Files.write(file.toPath(), "not sqlite at all, just text".getBytes("UTF-8"));

        ChatStatistics statistics = ChatDatabases.read(this.folder.getRoot());

        Assert.assertEquals(1, statistics.unreadable);
        Assert.assertTrue(statistics.accounts.isEmpty());
        Assert.assertTrue(file.isFile());
    }

    @Test
    public void readNothingFromAFolderWithoutDatabases() {
        ChatStatistics statistics = ChatDatabases.read(this.folder.getRoot());

        Assert.assertTrue(statistics.accounts.isEmpty());
        Assert.assertEquals(0, statistics.unreadable);
    }

    @Test
    public void readNothingFromAMissingFolder() {
        Assert.assertTrue(ChatDatabases.read(new File(this.folder.getRoot(), "missing")).accounts.isEmpty());
    }

    @Test
    public void listAccountDatabasesByNameAndSkipOtherFiles() throws IOException {
        File older = this.folder.newFile("deepseek_chat_old.db");
        File newer = this.folder.newFile("deepseek_chat_new.db");
        this.folder.newFile("deepseek_chat.db");
        this.folder.newFile("deepseek_chat_new.db-wal");
        this.folder.newFile("deepseek_chat_new.db-shm");
        Assert.assertTrue(older.setLastModified(2_000_000L));
        Assert.assertTrue(newer.setLastModified(1_000_000L));

        List<File> files = ChatDatabases.accountFiles(this.folder.getRoot());

        Assert.assertEquals(java.util.Arrays.asList(newer, older), files);
    }

    @Test
    public void countRowsThatOnlyTheWriteAheadLogHolds() throws IOException {
        SQLiteDatabase database = create("deepseek_chat_one.db");
        Assert.assertTrue(database.enableWriteAheadLogging());
        createSessionList(database);
        addSession(database, SESSION, 1L, 1797000000);
        String table = ChatDatabases.MESSAGE_TABLE_PREFIX + SESSION;
        createMessages(database, table);
        addMessage(database, table, 1, null, "USER", REQUEST);
        File log = new File(this.folder.getRoot(), "deepseek_chat_one.db-wal");
        Assert.assertTrue(log.length() > 0);

        ChatCounts total = ChatDatabases.read(this.folder.getRoot()).total();
        database.close();

        Assert.assertEquals(1, total.yourMessages);
    }

    @Test
    public void readTheLiveFileWithoutChangingIt() throws IOException {
        SQLiteDatabase database = create("deepseek_chat_one.db");
        createSessionList(database);
        addSession(database, SESSION, 1L, 1797000000);
        String table = ChatDatabases.MESSAGE_TABLE_PREFIX + SESSION;
        createMessages(database, table);
        addMessage(database, table, 1, null, "USER", REQUEST);
        database.close();
        File source = new File(this.folder.getRoot(), "deepseek_chat_one.db");
        byte[] before = Files.readAllBytes(source.toPath());

        ChatCounts total = ChatDatabases.read(this.folder.getRoot()).total();

        Assert.assertEquals(1, total.yourMessages);
        Assert.assertArrayEquals(before, Files.readAllBytes(source.toPath()));
    }

    @Test
    public void matchOnlyAccountDatabaseNames() {
        Assert.assertTrue(ChatDatabases.isChatDatabase("deepseek_chat_abc.db"));
        Assert.assertFalse(ChatDatabases.isChatDatabase("deepseek_chat.db"));
        Assert.assertFalse(ChatDatabases.isChatDatabase("deepseek_chat_.db"));
        Assert.assertFalse(ChatDatabases.isChatDatabase("deepseek_chat_abc.db-wal"));
        Assert.assertFalse(ChatDatabases.isChatDatabase("other_abc.db"));
    }

    @Test
    public void matchOnlyMessageTables() {
        Assert.assertTrue(ChatDatabases.isMessageTable("chat_session_messages_abc"));
        Assert.assertFalse(ChatDatabases.isMessageTable("chat_session_messages_"));
        Assert.assertFalse(ChatDatabases.isMessageTable("chat_session_list"));
    }

    @Test
    public void doubleEmbeddedQuotesInIdentifiers() {
        Assert.assertEquals("\"chat_session_messages_1-2\"", ChatDatabases.quoteIdentifier("chat_session_messages_1-2"));
        Assert.assertEquals("\"a\"\"b\"", ChatDatabases.quoteIdentifier("a\"b"));
    }

}
