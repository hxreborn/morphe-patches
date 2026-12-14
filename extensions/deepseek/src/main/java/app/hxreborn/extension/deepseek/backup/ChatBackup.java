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

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import android.content.Context;

final class ChatBackup {

    private static final Pattern ACCOUNT_DATABASE = Pattern.compile("^deepseek_chat_.+\\.db$");

    private static final String WAL_SUFFIX = "-wal";

    private static final String DATABASE_DIRECTORY_PROBE = "chat";

    private static final String STAGING_DIRECTORY = "hx_chat_backup";

    private static final String FILE_NAME_PREFIX = "deepseek_chat_backup_";

    private static final String FILE_NAME_TIME_PATTERN = "yyyyMMdd_HHmmss";

    private static final String FILE_NAME_SUFFIX = ".zip";

    private static final int COPY_ATTEMPTS = 3;

    private static final int BUFFER_BYTES = 64 * 1024;

    private ChatBackup() {
    }

    static boolean isAccountDatabase(String name) {
        return ACCOUNT_DATABASE.matcher(name).matches();
    }

    static String backupFileName(long timeMillis) {
        return FILE_NAME_PREFIX + new SimpleDateFormat(FILE_NAME_TIME_PATTERN, Locale.ROOT).format(new Date(timeMillis))
                + FILE_NAME_SUFFIX;
    }

    static List<File> databaseFiles(Context context) {
        File directory = context.getDatabasePath(DATABASE_DIRECTORY_PROBE).getParentFile();
        File[] files = (directory != null) ? directory.listFiles() : null;
        if (files == null) {
            return Collections.emptyList();
        }
        List<File> databases = new ArrayList<>();
        for (File file : files) {
            String name = file.getName();
            if (isAccountDatabase(name) && file.isFile()) {
                databases.add(file);
            }
        }
        Collections.sort(databases);
        return databases;
    }

    static long[] signature(File database) {
        File wal = walOf(database);
        return new long[] { database.length(), database.lastModified(), wal.length(), wal.lastModified() };
    }

    static synchronized int writeZip(Context context, OutputStream output) throws IOException {
        List<File> databases = databaseFiles(context);
        if (databases.isEmpty()) {
            return 0;
        }
        File staging = stagingDirectory(context);
        clear(staging);
        try (ZipOutputStream zip = new ZipOutputStream(output)) {
            for (File database : databases) {
                List<File> copies = stage(database, staging);
                try {
                    for (File copy : copies) {
                        addEntry(zip, copy);
                    }
                } finally {
                    delete(copies);
                }
            }
        }
        return databases.size();
    }

    private static File walOf(File database) {
        return new File(database.getParentFile(), database.getName() + WAL_SUFFIX);
    }

    private static File stagingDirectory(Context context) throws IOException {
        File staging = new File(context.getCacheDir(), STAGING_DIRECTORY);
        if (!staging.isDirectory() && !staging.mkdirs()) {
            throw new IOException("Cannot create the backup staging directory");
        }
        return staging;
    }

    private static List<File> stage(File database, File staging) throws IOException {
        File wal = walOf(database);
        for (int attempt = 0; attempt < COPY_ATTEMPTS; attempt++) {
            long[] before = signature(database);
            List<File> copies = new ArrayList<>();
            try {
                copies.add(copy(database, staging));
                if (wal.isFile()) {
                    copies.add(copy(wal, staging));
                }
            } catch (IOException ex) {
                delete(copies);
                throw ex;
            }
            if (Arrays.equals(before, signature(database))) {
                return copies;
            }
            delete(copies);
        }
        throw new IOException("A chat database kept changing while it was copied");
    }

    private static File copy(File source, File staging) throws IOException {
        File target = new File(staging, source.getName());
        try (InputStream input = new FileInputStream(source); OutputStream output = new FileOutputStream(target)) {
            byte[] buffer = new byte[BUFFER_BYTES];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
        } catch (IOException ex) {
            target.delete();
            throw ex;
        }
        return target;
    }

    private static void addEntry(ZipOutputStream zip, File file) throws IOException {
        zip.putNextEntry(new ZipEntry(file.getName()));
        try (InputStream input = new FileInputStream(file)) {
            byte[] buffer = new byte[BUFFER_BYTES];
            int read;
            while ((read = input.read(buffer)) != -1) {
                zip.write(buffer, 0, read);
            }
        }
        zip.closeEntry();
    }

    private static void clear(File directory) {
        File[] stale = directory.listFiles();
        if (stale != null) {
            delete(Arrays.asList(stale));
        }
    }

    private static void delete(List<File> files) {
        for (File file : files) {
            file.delete();
        }
    }

}
