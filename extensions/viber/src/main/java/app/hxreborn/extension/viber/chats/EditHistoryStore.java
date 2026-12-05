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
package app.hxreborn.extension.viber.chats;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import app.hxreborn.extension.viber.PatchSettings;

final class EditHistoryStore extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "hx_viber_edit_history.db";

    private static final int SCHEMA_VERSION = 1;

    private static final String TABLE = "versions";

    private static final String MESSAGE_TOKEN = "message_token";

    private static final String EDIT_TOKEN = "edit_token";

    private static final String TEXT = "text";

    private static final String DATE = "date";

    private static final String CREATE_TABLE = "CREATE TABLE " + TABLE + " (" + MESSAGE_TOKEN + " INTEGER NOT NULL, "
            + EDIT_TOKEN + " INTEGER NOT NULL, " + TEXT + " TEXT NOT NULL, " + DATE
            + " INTEGER NOT NULL, PRIMARY KEY (" + MESSAGE_TOKEN + ", " + EDIT_TOKEN + "))";

    private static final String[] VERSION_COLUMNS = { EDIT_TOKEN, TEXT, DATE };

    private static final String BY_MESSAGE = MESSAGE_TOKEN + " = ?";

    private final File file;

    EditHistoryStore(Context context) {
        super(context, DATABASE_NAME, null, SCHEMA_VERSION);
        this.file = context.getDatabasePath(DATABASE_NAME);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
    }

    void add(long messageToken, List<EditVersion> versions) {
        try {
            SQLiteDatabase database = getWritableDatabase();
            database.beginTransaction();
            try {
                for (EditVersion version : versions) {
                    ContentValues values = new ContentValues();
                    values.put(MESSAGE_TOKEN, messageToken);
                    values.put(EDIT_TOKEN, version.editToken);
                    values.put(TEXT, version.text);
                    values.put(DATE, version.date);
                    database.insertWithOnConflict(TABLE, null, values, SQLiteDatabase.CONFLICT_IGNORE);
                }
                database.setTransactionSuccessful();
            } finally {
                database.endTransaction();
            }
        } catch (SQLiteException ex) {
            Log.w(PatchSettings.LOG_TAG, "Edit history write failed", ex);
        } finally {
            close();
        }
    }

    List<EditVersion> readVersions(long messageToken) {
        if (!this.file.exists()) {
            return Collections.emptyList();
        }
        List<EditVersion> versions = new ArrayList<>();
        String[] message = { Long.toString(messageToken) };
        try (Cursor cursor = getReadableDatabase().query(TABLE, VERSION_COLUMNS, BY_MESSAGE, message, null, null,
                EDIT_TOKEN)) {
            while (cursor.moveToNext()) {
                versions.add(new EditVersion(cursor.getLong(0), cursor.getString(1), cursor.getLong(2)));
            }
            return versions;
        } catch (SQLiteException ex) {
            Log.w(PatchSettings.LOG_TAG, "Edit history read failed", ex);
            return Collections.emptyList();
        } finally {
            close();
        }
    }

}
