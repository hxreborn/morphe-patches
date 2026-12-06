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

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.JsonReader;
import android.util.JsonWriter;
import android.util.Log;

import app.hxreborn.extension.shared.patchesmenu.storage.SavedData;
import app.hxreborn.extension.viber.PatchSettings;

final class EditHistoryStore extends SQLiteOpenHelper implements SavedData {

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

    private static final String[] EXPORT_COLUMNS = { MESSAGE_TOKEN, EDIT_TOKEN, TEXT, DATE };

    private static final String BY_MESSAGE = MESSAGE_TOKEN + " = ?";

    private static final String EXPORT_FILE_NAME = "viber-edit-history.json";

    private static final String EXPORT_MIME_TYPE = "application/json";

    private static final String EXPORT_FORMAT_NAME = "format";

    private static final String EXPORT_FORMAT = "hx-viber-edit-history-1";

    private static final String EXPORT_VERSIONS_NAME = "versions";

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
                    insert(database, messageToken, version);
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
        try {
            return versions(getReadableDatabase(), messageToken);
        } catch (SQLiteException ex) {
            Log.w(PatchSettings.LOG_TAG, "Edit history read failed", ex);
            return Collections.emptyList();
        } finally {
            close();
        }
    }

    @Override
    public String exportFileName() {
        return EXPORT_FILE_NAME;
    }

    @Override
    public String exportMimeType() {
        return EXPORT_MIME_TYPE;
    }

    @Override
    public long sizeBytes() {
        return this.file.length();
    }

    @Override
    public boolean clear() {
        close();
        return !this.file.exists() || SQLiteDatabase.deleteDatabase(this.file);
    }

    @Override
    public void exportTo(OutputStream output) throws IOException {
        JsonWriter writer = new JsonWriter(new BufferedWriter(new OutputStreamWriter(output, StandardCharsets.UTF_8)));
        writer.beginObject();
        writer.name(EXPORT_FORMAT_NAME).value(EXPORT_FORMAT);
        writer.name(EXPORT_VERSIONS_NAME).beginArray();
        if (this.file.exists()) {
            exportVersions(writer);
        }
        writer.endArray();
        writer.endObject();
        writer.flush();
    }

    @Override
    public int importFrom(InputStream input) throws IOException {
        Map<Long, List<EditVersion>> exported;
        try {
            exported = readExport(new JsonReader(new InputStreamReader(input, StandardCharsets.UTF_8)));
        } catch (IllegalStateException | NumberFormatException ex) {
            throw new IOException("Cannot read the edit history export", ex);
        }
        try {
            SQLiteDatabase database = getWritableDatabase();
            database.beginTransaction();
            try {
                int added = 0;
                for (Map.Entry<Long, List<EditVersion>> message : exported.entrySet()) {
                    List<EditVersion> stored = versions(database, message.getKey());
                    for (EditVersion version : versionsMissingFrom(stored, message.getValue())) {
                        if (insert(database, message.getKey(), version)) {
                            added++;
                        }
                    }
                }
                database.setTransactionSuccessful();
                return added;
            } finally {
                database.endTransaction();
            }
        } catch (SQLiteException ex) {
            throw new IOException("Cannot store the imported edit history", ex);
        } finally {
            close();
        }
    }

    private void exportVersions(JsonWriter writer) throws IOException {
        try (Cursor cursor = getReadableDatabase().query(TABLE, EXPORT_COLUMNS, null, null, null, null,
                MESSAGE_TOKEN + ", " + EDIT_TOKEN)) {
            while (cursor.moveToNext()) {
                writer.beginObject();
                writer.name(MESSAGE_TOKEN).value(cursor.getLong(0));
                writer.name(EDIT_TOKEN).value(cursor.getLong(1));
                writer.name(TEXT).value(cursor.getString(2));
                writer.name(DATE).value(cursor.getLong(3));
                writer.endObject();
            }
        } catch (SQLiteException ex) {
            throw new IOException("Cannot read the edit history", ex);
        } finally {
            close();
        }
    }

    private static Map<Long, List<EditVersion>> readExport(JsonReader reader) throws IOException {
        Map<Long, List<EditVersion>> exported = new LinkedHashMap<>();
        boolean recognized = false;
        reader.beginObject();
        while (reader.hasNext()) {
            String name = reader.nextName();
            if (EXPORT_FORMAT_NAME.equals(name)) {
                recognized = EXPORT_FORMAT.equals(reader.nextString());
            } else if (EXPORT_VERSIONS_NAME.equals(name)) {
                reader.beginArray();
                while (reader.hasNext()) {
                    readExportedVersion(reader, exported);
                }
                reader.endArray();
            } else {
                reader.skipValue();
            }
        }
        reader.endObject();
        if (!recognized) {
            throw new IOException("Not an edit history export");
        }
        return exported;
    }

    private static void readExportedVersion(JsonReader reader, Map<Long, List<EditVersion>> exported)
            throws IOException {
        Long messageToken = null;
        Long editToken = null;
        String text = null;
        long date = EditVersion.UNKNOWN_DATE;
        reader.beginObject();
        while (reader.hasNext()) {
            String name = reader.nextName();
            if (MESSAGE_TOKEN.equals(name)) {
                messageToken = reader.nextLong();
            } else if (EDIT_TOKEN.equals(name)) {
                editToken = reader.nextLong();
            } else if (TEXT.equals(name)) {
                text = reader.nextString();
            } else if (DATE.equals(name)) {
                date = reader.nextLong();
            } else {
                reader.skipValue();
            }
        }
        reader.endObject();
        if (messageToken == null || editToken == null || text == null) {
            throw new IOException("Edit history export entry lacks a token or text");
        }
        List<EditVersion> versions = exported.get(messageToken);
        if (versions == null) {
            versions = new ArrayList<>();
            exported.put(messageToken, versions);
        }
        versions.add(new EditVersion(editToken, text, date));
    }

    private static List<EditVersion> versions(SQLiteDatabase database, long messageToken) {
        List<EditVersion> versions = new ArrayList<>();
        String[] message = { Long.toString(messageToken) };
        try (Cursor cursor = database.query(TABLE, VERSION_COLUMNS, BY_MESSAGE, message, null, null, EDIT_TOKEN)) {
            while (cursor.moveToNext()) {
                versions.add(new EditVersion(cursor.getLong(0), cursor.getString(1), cursor.getLong(2)));
            }
        }
        return versions;
    }

    private static List<EditVersion> versionsMissingFrom(List<EditVersion> stored, List<EditVersion> imported) {
        Collections.sort(imported, (first, second) -> Long.compare(first.editToken, second.editToken));
        int[][] shared = new int[stored.size() + 1][imported.size() + 1];
        for (int storedAt = stored.size() - 1; storedAt >= 0; storedAt--) {
            for (int importedAt = imported.size() - 1; importedAt >= 0; importedAt--) {
                if (stored.get(storedAt).text.equals(imported.get(importedAt).text)) {
                    shared[storedAt][importedAt] = shared[storedAt + 1][importedAt + 1] + 1;
                } else {
                    shared[storedAt][importedAt] = Math.max(shared[storedAt + 1][importedAt],
                            shared[storedAt][importedAt + 1]);
                }
            }
        }
        List<EditVersion> missing = new ArrayList<>();
        int storedAt = 0;
        int importedAt = 0;
        while (importedAt < imported.size()) {
            if (storedAt == stored.size()) {
                missing.add(imported.get(importedAt++));
            } else if (stored.get(storedAt).text.equals(imported.get(importedAt).text)) {
                storedAt++;
                importedAt++;
            } else if (shared[storedAt + 1][importedAt] >= shared[storedAt][importedAt + 1]) {
                storedAt++;
            } else {
                missing.add(imported.get(importedAt++));
            }
        }
        return missing;
    }

    private static boolean insert(SQLiteDatabase database, long messageToken, EditVersion version) {
        ContentValues values = new ContentValues();
        values.put(MESSAGE_TOKEN, messageToken);
        values.put(EDIT_TOKEN, version.editToken);
        values.put(TEXT, version.text);
        values.put(DATE, version.date);
        return database.insertWithOnConflict(TABLE, null, values, SQLiteDatabase.CONFLICT_IGNORE) >= 0;
    }

}
