/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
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
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */
package app.hxreborn.extension.showly.backup;

import java.io.Closeable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import android.app.ActivityManager;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import android.text.TextUtils;
import android.util.Log;

import app.hxreborn.extension.showly.PatchSettings;

final class LibraryDatabase implements Closeable {

    static final Set<LibraryTable> EXPORTED_TABLES = Collections
        .unmodifiableSet(EnumSet.complementOf(EnumSet.of(LibraryTable.SHOWS_SYNC_LOG, LibraryTable.MOVIES_SYNC_LOG)));

    private static final String FILE_NAME = "SHOWLY2_DB_2";

    private static final Set<LibraryTable> TITLE_CACHE = Collections
        .unmodifiableSet(EnumSet.of(LibraryTable.SHOWS, LibraryTable.MOVIES));

    private static final Set<String> DEVICE_SETTINGS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList("id",
            "is_initial_run", "push_notifications_enabled", "episodes_notifications_enabled", "trakt_sync_schedule")));

    private static final List<String> SYNC_STATE = Collections.unmodifiableList(Arrays.asList("trakt_sync_queue",
            "sync_trakt_log", LibraryTable.SHOWS_SYNC_LOG.sqlName(), LibraryTable.MOVIES_SYNC_LOG.sqlName()));

    private static final String LIBRARY_SHOWS = " WHERE id_trakt IN (SELECT id_trakt FROM shows_my_shows"
            + " UNION SELECT id_trakt FROM shows_see_later UNION SELECT id_trakt FROM shows_archive"
            + " UNION SELECT id_show_trakt FROM episodes"
            + " UNION SELECT id_trakt FROM custom_list_item WHERE type = 'show'"
            + " UNION SELECT id_trakt FROM ratings WHERE type = 'show')";

    private static final String LIBRARY_MOVIES = " WHERE id_trakt IN (SELECT id_trakt FROM movies_my_movies"
            + " UNION SELECT id_trakt FROM movies_see_later UNION SELECT id_trakt FROM movies_archive"
            + " UNION SELECT id_trakt FROM custom_list_item WHERE type = 'movie'"
            + " UNION SELECT id_trakt FROM ratings WHERE type = 'movie')";

    private final SQLiteDatabase database;

    private LibraryDatabase(SQLiteDatabase database) {
        this.database = database;
    }

    static LibraryDatabase open(Context context) {
        ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        int journal = activityManager.isLowRamDevice() ? 0 : SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING;
        SQLiteDatabase database = SQLiteDatabase.openDatabase(context.getDatabasePath(FILE_NAME).getPath(), null,
                SQLiteDatabase.OPEN_READWRITE | journal,
                (corrupted) -> Log.e(PatchSettings.LOG_TAG, "The library database is corrupted"));
        database.setForeignKeyConstraintsEnabled(true);
        return new LibraryDatabase(database);
    }

    int version() {
        return this.database.getVersion();
    }

    Map<LibraryTable, TableRows> read() {
        this.database.beginTransactionNonExclusive();
        try {
            return readTables();
        } finally {
            this.database.endTransaction();
        }
    }

    private Map<LibraryTable, TableRows> readTables() {
        Map<LibraryTable, TableRows> tables = new EnumMap<>(LibraryTable.class);
        for (LibraryTable table : EXPORTED_TABLES) {
            tables.put(table, read(table));
        }
        return tables;
    }

    BackupSummary summary() {
        return new BackupSummary(
                count(LibraryTable.MY_SHOWS) + count(LibraryTable.WATCHLIST_SHOWS) + count(LibraryTable.HIDDEN_SHOWS),
                count(LibraryTable.MY_MOVIES) + count(LibraryTable.WATCHLIST_MOVIES)
                        + count(LibraryTable.HIDDEN_MOVIES),
                (int) DatabaseUtils.queryNumEntries(this.database, LibraryTable.EPISODES.sqlName(), "is_watched = 1"),
                count(LibraryTable.CUSTOM_LISTS), count(LibraryTable.RATINGS));
    }

    private int count(LibraryTable table) {
        return (int) DatabaseUtils.queryNumEntries(this.database, table.sqlName());
    }

    private TableRows read(LibraryTable table) {
        List<String> columns = columns(table);
        String filter = "";
        if (table == LibraryTable.SHOWS) {
            filter = LIBRARY_SHOWS;
        } else if (table == LibraryTable.MOVIES) {
            filter = LIBRARY_MOVIES;
        }
        TableRows rows = new TableRows(columns);
        try (Cursor cursor = this.database
            .rawQuery("SELECT " + TextUtils.join(", ", columns) + " FROM " + table.sqlName() + filter, null)) {
            while (cursor.moveToNext()) {
                Object[] row = new Object[columns.size()];
                for (int index = 0; index < row.length; index++) {
                    row[index] = value(cursor, index);
                }
                rows.add(row);
            }
        }
        return rows;
    }

    private static Object value(Cursor cursor, int index) {
        switch (cursor.getType(index)) {
            case Cursor.FIELD_TYPE_NULL:
                return null;
            case Cursor.FIELD_TYPE_INTEGER:
                return cursor.getLong(index);
            case Cursor.FIELD_TYPE_FLOAT:
                return cursor.getDouble(index);
            default:
                return cursor.getString(index);
        }
    }

    private List<String> columns(LibraryTable table) {
        try (Cursor cursor = this.database.rawQuery("SELECT * FROM " + table.sqlName() + " LIMIT 0", null)) {
            List<String> columns = new ArrayList<>(Arrays.asList(cursor.getColumnNames()));
            if (table == LibraryTable.SETTINGS) {
                columns.removeAll(DEVICE_SETTINGS);
            }
            return columns;
        }
    }

    Map<LibraryTable, TableRows> fit(Map<LibraryTable, TableRows> tables) {
        Map<LibraryTable, TableRows> fitted = new EnumMap<>(LibraryTable.class);
        for (Map.Entry<LibraryTable, TableRows> table : tables.entrySet()) {
            TableRows rows = fit(table.getKey(), table.getValue());
            if (rows == null) {
                return null;
            }
            fitted.put(table.getKey(), rows);
        }
        return fitted;
    }

    private TableRows fit(LibraryTable table, TableRows rows) {
        List<String> columns = columns(table);
        if (!columns.containsAll(rows.columns())) {
            return null;
        }
        if (table == LibraryTable.SETTINGS || columns.equals(rows.columns())) {
            return rows;
        }
        Map<String, Object> defaults = defaults(table);
        for (String column : columns) {
            if (!rows.columns().contains(column) && !defaults.containsKey(column)) {
                return null;
            }
        }
        TableRows fitted = new TableRows(columns);
        for (TableRow row : rows) {
            Object[] values = new Object[columns.size()];
            for (int index = 0; index < values.length; index++) {
                String column = columns.get(index);
                values[index] = row.has(column) ? row.value(column) : defaults.get(column);
            }
            fitted.add(values);
        }
        return fitted;
    }

    private Map<String, Object> defaults(LibraryTable table) {
        Map<String, Object> defaults = new HashMap<>();
        try (Cursor column = this.database.rawQuery("PRAGMA table_info(" + table.sqlName() + ")", null)) {
            int name = column.getColumnIndexOrThrow("name");
            int required = column.getColumnIndexOrThrow("notnull");
            int literal = column.getColumnIndexOrThrow("dflt_value");
            while (column.moveToNext()) {
                if (!column.isNull(literal)) {
                    defaults.put(column.getString(name), evaluate(column.getString(literal)));
                } else if (column.getInt(required) == 0) {
                    defaults.put(column.getString(name), null);
                }
            }
        }
        return defaults;
    }

    private Object evaluate(String literal) {
        try (Cursor cursor = this.database.rawQuery("SELECT " + literal, null)) {
            cursor.moveToFirst();
            return value(cursor, 0);
        }
    }

    void restore(Map<LibraryTable, TableRows> backup, ImportMode mode, CommitCallback callback) throws IOException {
        this.database.beginTransaction();
        try {
            Map<LibraryTable, TableRows> tables = fit(backup);
            if (tables == null) {
                throw InvalidBackupException.damaged("The backup has other columns than the library");
            }
            if (mode == ImportMode.ADD) {
                tables = new LibraryMerge(readTables(), tables).merge();
            } else {
                clearSyncState();
            }
            replace(tables);
            callback.beforeCommit();
            this.database.setTransactionSuccessful();
        } finally {
            this.database.endTransaction();
        }
    }

    private void clearSyncState() {
        for (String table : SYNC_STATE) {
            this.database.delete(table, null, null);
        }
    }

    private void replace(Map<LibraryTable, TableRows> tables) {
        List<LibraryTable> childrenFirst = new ArrayList<>(tables.keySet());
        Collections.reverse(childrenFirst);
        for (LibraryTable table : childrenFirst) {
            if (table != LibraryTable.SETTINGS && !TITLE_CACHE.contains(table)) {
                this.database.delete(table.sqlName(), null, null);
            }
        }
        for (Map.Entry<LibraryTable, TableRows> table : tables.entrySet()) {
            write(table.getKey(), table.getValue());
        }
    }

    private void write(LibraryTable table, TableRows rows) {
        try (SQLiteStatement statement = this.database.compileStatement(writeSql(table, rows.columns()))) {
            for (TableRow row : rows) {
                Object[] values = row.values();
                statement.clearBindings();
                for (int index = 0; index < values.length; index++) {
                    bind(statement, index + 1, values[index]);
                }
                statement.execute();
            }
        }
    }

    private static String writeSql(LibraryTable table, List<String> columns) {
        if (table == LibraryTable.SETTINGS) {
            return "UPDATE " + table.sqlName() + " SET " + TextUtils.join(" = ?, ", columns) + " = ?";
        }
        String conflict = TITLE_CACHE.contains(table) ? "IGNORE" : "REPLACE";
        return "INSERT OR " + conflict + " INTO " + table.sqlName() + " (" + TextUtils.join(", ", columns)
                + ") VALUES (" + TextUtils.join(", ", Collections.nCopies(columns.size(), "?")) + ")";
    }

    private static void bind(SQLiteStatement statement, int position, Object value) {
        if (value == null) {
            statement.bindNull(position);
        } else if (value instanceof Long) {
            statement.bindLong(position, (Long) value);
        } else if (value instanceof Double) {
            statement.bindDouble(position, (Double) value);
        } else {
            statement.bindString(position, (String) value);
        }
    }

    @Override
    public void close() {
        this.database.close();
    }

}
