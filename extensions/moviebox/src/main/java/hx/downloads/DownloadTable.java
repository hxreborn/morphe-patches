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
package hx.downloads;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.util.Base64;
import android.util.Log;
import android.webkit.MimeTypeMap;
import hx.util.Logs;

final class DownloadTable {

    private static final String DATABASE = "oneroom-db";

    private static final String FINISHED_DOWNLOADS = "SELECT * FROM download_table WHERE status = 5 "
            + "ORDER BY rowid DESC";

    private static final String PATH = "path";

    private static final String NAME = "name";

    private static final String SUBJECT_NAME = "subjectName";

    private static final String SIZE = "size";

    private static final String RESOLUTION = "resolution";

    private static final String SEASON = "se";

    private static final String EPISODE = "ep";

    private static final String PRIVATE_MODE = "isPrivateMode";

    private static final String ENCRYPTION_VERSION = "encryptionVersion";

    private static final String ACCESS_TYPE = "downloadAccessType";

    private static final String IV = "encryptionIv";

    private static final String STORED_KEY = "contentEncryptionKey";

    private static final String DETAIL_SEPARATOR = " | ";

    private static final long MEBIBYTE = 1L << 20;

    private static final long GIBIBYTE = 1L << 30;

    private DownloadTable() {
    }

    static List<DownloadRow> readFinished(Context context) {
        File database = context.getDatabasePath(DATABASE);
        if (!database.isFile()) {
            return Collections.emptyList();
        }
        List<DownloadRow> rows = new ArrayList<>();
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(database.getPath(), null, SQLiteDatabase.OPEN_READONLY);
                Cursor cursor = db.rawQuery(FINISHED_DOWNLOADS, null)) {
            while (cursor.moveToNext()) {
                DownloadRow row = rowAt(cursor);
                if (row != null) {
                    rows.add(row);
                }
            }
        } catch (SQLiteException ex) {
            Log.e(Logs.TAG, "cannot read the finished downloads", ex);
        }
        return rows;
    }

    private static DownloadRow rowAt(Cursor cursor) {
        String path = text(cursor, PATH);
        if (path == null || integer(cursor, PRIVATE_MODE) != 0) {
            return null;
        }
        File file = new File(path);
        if (!file.isFile()) {
            return null;
        }
        String fileName = file.getName();
        String subject = text(cursor, SUBJECT_NAME);
        String name = text(cursor, NAME);
        String title = (subject != null && !subject.isEmpty()) ? subject
                : withoutExtension((name != null) ? name : fileName);
        String mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extensionOf(fileName));
        long size = file.length();
        return new DownloadRow(path, fileName, mimeType, title, details(cursor, size), size,
                integer(cursor, ENCRYPTION_VERSION), integer(cursor, ACCESS_TYPE), base64(cursor, IV),
                base64(cursor, STORED_KEY));
    }

    private static String details(Cursor cursor, long size) {
        StringBuilder details = new StringBuilder();
        int resolution = integer(cursor, RESOLUTION);
        if (resolution > 0) {
            details.append(resolution).append('P').append(DETAIL_SEPARATOR);
        }
        int season = integer(cursor, SEASON);
        int episode = integer(cursor, EPISODE);
        if (season > 0 || episode > 0) {
            details.append(String.format(Locale.ROOT, "S%02d E%02d", season, episode)).append(DETAIL_SEPARATOR);
        }
        return details.append(sizeLabel(size)).toString();
    }

    private static String sizeLabel(long size) {
        if (size >= GIBIBYTE) {
            return String.format(Locale.ROOT, "%.1fGB", (double) size / GIBIBYTE);
        }
        return String.format(Locale.ROOT, "%.1fMB", (double) size / MEBIBYTE);
    }

    private static String withoutExtension(String name) {
        int dot = name.lastIndexOf('.');
        return (dot > 0) ? name.substring(0, dot) : name;
    }

    private static String extensionOf(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return (dot < 0) ? "" : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private static String text(Cursor cursor, String column) {
        int index = cursor.getColumnIndex(column);
        return (index < 0 || cursor.isNull(index)) ? null : cursor.getString(index);
    }

    private static int integer(Cursor cursor, String column) {
        int index = cursor.getColumnIndex(column);
        return (index < 0 || cursor.isNull(index)) ? 0 : cursor.getInt(index);
    }

    private static byte[] base64(Cursor cursor, String column) {
        String value = text(cursor, column);
        if (value == null) {
            return null;
        }
        try {
            return Base64.decode(value, Base64.NO_WRAP);
        } catch (IllegalArgumentException ex) {
            Log.w(Logs.TAG, "malformed " + column + " in a finished download");
            return null;
        }
    }

}
