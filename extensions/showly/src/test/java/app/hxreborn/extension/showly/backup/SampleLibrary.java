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

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

final class SampleLibrary {

    static final int DATABASE_VERSION = 38;

    static final long CREATED_AT = 1_700_000_000_000L;

    static final String TRAKT_TOKEN = "trakt-token-value";

    static final List<String> LIBRARY_TABLES = Arrays.asList("shows", "movies", "custom_images", "seasons", "episodes",
            "shows_my_shows", "shows_see_later", "shows_archive", "movies_my_movies", "movies_see_later",
            "movies_archive", "ratings", "custom_lists", "custom_list_item");

    private static final String DATABASE = "SHOWLY2_DB_2";

    private static final String SCHEMA = "/showly/library-schema-38.sql";

    private SampleLibrary() {
    }

    static void createEmpty(Context context) throws IOException {
        File file = context.getDatabasePath(DATABASE);
        file.getParentFile().mkdirs();
        try (SQLiteDatabase database = SQLiteDatabase.openOrCreateDatabase(file, null)) {
            for (String statement : readSchema().split("\n")) {
                database.execSQL(statement);
            }
            database.execSQL("INSERT INTO settings (id, is_initial_run) VALUES (1, 0)");
            database.setVersion(DATABASE_VERSION);
        }
    }

    static void createFilled(Context context) throws IOException {
        createEmpty(context);
        execute(context,
                "INSERT INTO shows (id_trakt, title, rating) VALUES (1, 'Dark \"1\" ü 日本', 8.61234),"
                        + " (2, 'Severance', 8), (3, 'Hidden show', 7), (4, 'Listed show', 6), (5, 'Only cached', 5)",
                "INSERT INTO movies (id_trakt, title) VALUES (11, 'Heat'), (12, 'Alien'), (13, 'Cats'), (14, 'Cached')",
                "INSERT INTO seasons VALUES (100, 1, 1, 'Season 1', '', NULL, 2, 2, 8.5, 0),"
                        + " (101, 1, 2, 'Season 2', 'Text', 1500000000000, 1, 1, NULL, 1)",
                "INSERT INTO episodes VALUES (1000, 100, 1, 1, '', 1, 1, 1, NULL, '', 'Pilot', 1500000000000, 3, 8.1, 50,"
                        + " 9, 1, 1600000000123), (1001, 100, 1, 1, '', 1, 1, 2, 2, '', 'Two', NULL, 0, 0, 50, 0, 0, NULL),"
                        + " (1002, 101, 1, 1, '', 1, 2, 1, 3, '', 'Three', 1500000000000, 0, 0, 50, 0, 1, NULL)",
                "INSERT INTO shows_my_shows VALUES (7, 1, 1600000000001, 1600000000002, 1600000000003)",
                "INSERT INTO shows_see_later VALUES (3, 2, 1600000000001, 1600000000002)",
                "INSERT INTO shows_archive VALUES (4, 3, 1600000000001, 1600000000002)",
                "INSERT INTO movies_my_movies VALUES (5, 11, 1600000000001, 1600000000002)",
                "INSERT INTO movies_see_later VALUES (6, 12, 1600000000001, 1600000000002)",
                "INSERT INTO movies_archive VALUES (7, 13, 1600000000001, 1600000000002)",
                "INSERT INTO ratings VALUES (1, 'show', 9, NULL, NULL, 1600000000001, 1, 2),"
                        + " (1000, 'episode', 10, 1, 1, 1600000000001, 1, 2), (11, 'movie', 8, NULL, NULL, 1, 1, 2)",
                "INSERT INTO custom_lists VALUES (2, NULL, 'best', 'Best', NULL, 'private', 0, 1, 'rank', 'asc', 'rank',"
                        + " 'asc', 'show,movie', 2, 0, 0, 1600000000001, 1600000000002)",
                "INSERT INTO custom_list_item VALUES (8, 2, 4, 'show', 1, 1600000000001, 1, 2),"
                        + " (9, 2, 11, 'movie', 2, 1600000000001, 1, 2)",
                "INSERT INTO custom_images VALUES (1, 1, 'show', 'poster', 'poster.jpg')",
                "UPDATE settings SET my_shows_recent_amount = 4, quick_rate_enabled = 1, trakt_sync_schedule = 'EVERY_HOUR'",
                "INSERT INTO user (id, trakt_token, trakt_username) VALUES (1, '" + TRAKT_TOKEN + "', 'viewer-name')");
    }

    static void delete(Context context) {
        context.deleteDatabase(DATABASE);
    }

    static void execute(Context context, String... statements) {
        try (SQLiteDatabase database = open(context)) {
            for (String statement : statements) {
                database.execSQL(statement);
            }
        }
    }

    static Map<String, List<String>> rows(Context context, List<String> tables, String condition) {
        Map<String, List<String>> rows = new LinkedHashMap<>();
        try (SQLiteDatabase database = open(context)) {
            for (String table : tables) {
                List<String> found = new ArrayList<>();
                try (Cursor cursor = database.rawQuery("SELECT * FROM " + table + condition + " ORDER BY 1, 2", null)) {
                    while (cursor.moveToNext()) {
                        StringBuilder row = new StringBuilder();
                        for (int index = 0; index < cursor.getColumnCount(); index++) {
                            row.append(cursor.getType(index)).append('=').append(cursor.getString(index)).append('|');
                        }
                        found.add(row.toString());
                    }
                }
                rows.put(table, found);
            }
        }
        return rows;
    }

    static String export(Context context) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        BackupFile.write(new LibraryStore(context).read(), DATABASE_VERSION, CREATED_AT, output);
        return output.toString("UTF-8");
    }

    static BackupFile parse(String text) throws InvalidBackupException {
        return BackupFile.read(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)), DATABASE_VERSION);
    }

    private static SQLiteDatabase open(Context context) {
        return SQLiteDatabase.openDatabase(context.getDatabasePath(DATABASE).getPath(), null,
                SQLiteDatabase.OPEN_READWRITE);
    }

    private static String readSchema() throws IOException {
        try (InputStream input = SampleLibrary.class.getResourceAsStream(SCHEMA)) {
            ByteArrayOutputStream text = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) != -1) {
                text.write(buffer, 0, read);
            }
            return text.toString("UTF-8").trim();
        }
    }

}
