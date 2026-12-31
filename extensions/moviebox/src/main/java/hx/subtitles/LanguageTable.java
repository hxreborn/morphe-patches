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
package hx.subtitles;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

final class LanguageTable implements AutoCloseable {

    private static final String DATABASE = "oneroom-db";

    private static final String TABLE = "subtitle_language_map_table";

    private static final String CODE = "lan";

    private static final String THREE_LETTER_CODE = "lanIOS3";

    private static final String NAME = "lanName";

    private static final String IN_SEARCH = "inSearch";

    private final SQLiteDatabase database;

    LanguageTable(SQLiteDatabase database) {
        this.database = database;
    }

    static LanguageTable open(Context context) {
        File file = context.getDatabasePath(DATABASE);
        return file.isFile() ? new LanguageTable(SQLiteDatabase.openDatabase(file.getPath(), null,
                SQLiteDatabase.OPEN_READWRITE | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING)) : null;
    }

    Set<String> codes() {
        Set<String> codes = new HashSet<>();
        try (Cursor cursor = this.database.query(TABLE, new String[] { CODE }, null, null, null, null, null)) {
            while (cursor.moveToNext()) {
                codes.add(cursor.getString(0));
            }
        }
        return codes;
    }

    void remove(SubtitleLanguage language) {
        this.database.delete(TABLE, CODE + " = ?", new String[] { language.code });
    }

    void add(SubtitleLanguage language) {
        ContentValues values = new ContentValues();
        values.put(CODE, language.code);
        values.put(THREE_LETTER_CODE, language.threeLetterCode);
        values.put(NAME, language.searchName);
        values.put(IN_SEARCH, 0);
        this.database.insertWithOnConflict(TABLE, null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    @Override
    public void close() {
        this.database.close();
    }

}
