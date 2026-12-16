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
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import android.database.Cursor;
import android.database.DatabaseErrorHandler;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteDatabaseLockedException;
import android.database.sqlite.SQLiteException;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;

final class ChatDatabases {

    static final String FILE_PREFIX = "deepseek_chat_";

    static final String MESSAGE_TABLE_PREFIX = "chat_session_messages_";

    private static final String FILE_SUFFIX = ".db";

    private static final String SESSION_TABLE = "chat_session_list";

    private static final String LIST_TABLES = "SELECT name FROM sqlite_master WHERE type = 'table'";

    private static final String LIST_SESSIONS = "SELECT id, current_message_id, inserted_at FROM " + SESSION_TABLE;

    private static final String LIST_MESSAGES = "SELECT message_id, parent_id, role, fragments FROM ";

    private static final int OPEN_ATTEMPTS = 3;

    private static final long RETRY_DELAY_MS = 300;

    private ChatDatabases() {
    }

    static ChatStatistics read(File directory) {
        ChatStatistics statistics = new ChatStatistics(Collections.<ChatCounts>emptyList(), 0);
        for (File file : accountFiles(directory)) {
            statistics = statistics.combine(readAccount(file));
        }
        return statistics;
    }

    static List<File> accountFiles(File directory) {
        File[] listed = (directory != null) ? directory.listFiles() : null;
        List<File> files = new ArrayList<>();
        if (listed != null) {
            for (File file : listed) {
                if (isChatDatabase(file.getName())) {
                    files.add(file);
                }
            }
        }
        Collections.sort(files, (first, second) -> first.getName().compareTo(second.getName()));
        return files;
    }

    static boolean isChatDatabase(String fileName) {
        return fileName.startsWith(FILE_PREFIX) && fileName.endsWith(FILE_SUFFIX)
                && fileName.length() > FILE_PREFIX.length() + FILE_SUFFIX.length();
    }

    static String accountId(File file) {
        String name = file.getName();
        return name.substring(FILE_PREFIX.length(), name.length() - FILE_SUFFIX.length());
    }

    static boolean isMessageTable(String tableName) {
        return tableName.startsWith(MESSAGE_TABLE_PREFIX) && tableName.length() > MESSAGE_TABLE_PREFIX.length();
    }

    static String quoteIdentifier(String name) {
        return '"' + name.replace("\"", "\"\"") + '"';
    }

    private static ChatStatistics readAccount(File file) {
        for (int attempt = 1; attempt <= OPEN_ATTEMPTS; attempt++) {
            try {
                return readFile(file, accountId(file));
            } catch (SQLiteDatabaseLockedException ex) {
                Log.w(PatchSettings.LOG_TAG, "Chat database is locked");
                if (attempt < OPEN_ATTEMPTS && !pause()) {
                    break;
                }
            } catch (SQLiteException ex) {
                Log.w(PatchSettings.LOG_TAG, "Reading the chat database failed");
                break;
            }
        }
        return new ChatStatistics(Collections.<ChatCounts>emptyList(), 1);
    }

    private static boolean pause() {
        try {
            Thread.sleep(RETRY_DELAY_MS);
            return true;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static ChatStatistics readFile(File file, String accountId) {
        int flags = SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.NO_LOCALIZED_COLLATORS;
        DatabaseErrorHandler keepFile = (corrupted) -> Log.w(PatchSettings.LOG_TAG, "Chat database looks corrupted");
        try (SQLiteDatabase database = SQLiteDatabase.openDatabase(file.getPath(), null, flags, keepFile)) {
            List<String> tables = readTables(database);
            Map<String, Long> currentIds = new HashMap<>();
            ChatCounts counts = tables.contains(SESSION_TABLE) ? readSessions(database, currentIds)
                    : ChatCounts.EMPTY;
            int unreadable = 0;
            for (String table : tables) {
                if (!isMessageTable(table)) {
                    continue;
                }
                Long currentId = currentIds.get(table.substring(MESSAGE_TABLE_PREFIX.length()));
                try {
                    counts = counts.add(readMessages(database, table,
                            (currentId != null) ? currentId : ChatMessage.NO_ID));
                } catch (SQLiteException ex) {
                    Log.w(PatchSettings.LOG_TAG, "Reading a chat table failed");
                    unreadable++;
                }
            }
            return new ChatStatistics(Collections.singletonList(counts), Collections.singletonList(accountId),
                    unreadable);
        }
    }

    private static List<String> readTables(SQLiteDatabase database) {
        List<String> tables = new ArrayList<>();
        try (Cursor cursor = database.rawQuery(LIST_TABLES, null)) {
            while (cursor.moveToNext()) {
                tables.add(cursor.getString(0));
            }
        }
        return tables;
    }

    private static ChatCounts readSessions(SQLiteDatabase database, Map<String, Long> currentIds) {
        ChatCounts counts = ChatCounts.EMPTY;
        try (Cursor cursor = database.rawQuery(LIST_SESSIONS, null)) {
            while (cursor.moveToNext()) {
                currentIds.put(cursor.getString(0), cursor.isNull(1) ? ChatMessage.NO_ID : cursor.getLong(1));
                counts = counts.add(ChatCounts.ofChat((long) cursor.getDouble(2)));
            }
        }
        return counts;
    }

    private static ChatCounts readMessages(SQLiteDatabase database, String table, long currentId) {
        Map<Long, ChatMessage> messages = new LinkedHashMap<>();
        try (Cursor cursor = database.rawQuery(LIST_MESSAGES + quoteIdentifier(table), null)) {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(0);
                messages.put(id, new ChatMessage(id, cursor.isNull(1) ? ChatMessage.NO_ID : cursor.getLong(1),
                        cursor.getString(2), cursor.getString(3)));
            }
        }
        ChatCounts counts = ChatCounts.ofStoredChat();
        for (ChatMessage message : ChatBranch.walk(messages, currentId)) {
            counts = counts.add(ChatCounts.ofMessage(message.fromUser(),
                    FragmentText.characters(message.fragments, message.fromUser())));
        }
        return counts;
    }

}
