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

import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import android.util.JsonReader;
import android.util.JsonToken;
import android.util.JsonWriter;

final class LibraryFormat {

    private static final int VERSION = 1;

    private static final String VERSION_NAME = "formatVersion";

    private static final String DATABASE = "database";

    private static final String PREFERENCES = "preferences";

    private static final String TABLES = "tables";

    private static final String COLUMNS = "columns";

    private static final String ROWS = "rows";

    private static final String BOOLEAN = "boolean";

    private static final String INT = "int";

    private static final String LONG = "long";

    private static final String FLOAT = "float";

    private static final String STRING = "string";

    private static final String STRINGS = "strings";

    private LibraryFormat() {
    }

    static void write(JsonWriter writer, LibraryBackup backup, int databaseVersion) throws IOException {
        writer.beginObject();
        writer.name(VERSION_NAME).value(VERSION);
        writer.name(DATABASE).value(databaseVersion);
        writer.name(PREFERENCES).beginObject();
        for (Map.Entry<String, Map<String, Object>> file : backup.preferences().entrySet()) {
            writer.name(file.getKey()).beginObject();
            for (Map.Entry<String, Object> preference : file.getValue().entrySet()) {
                writer.name(preference.getKey());
                writePreference(writer, preference.getValue());
            }
            writer.endObject();
        }
        writer.endObject();
        writer.name(TABLES).beginObject();
        for (Map.Entry<LibraryTable, TableRows> table : backup.tables().entrySet()) {
            writer.name(table.getKey().sqlName());
            writeTable(writer, table.getValue());
        }
        writer.endObject();
        writer.endObject();
    }

    private static void writePreference(JsonWriter writer, Object value) throws IOException {
        writer.beginArray();
        if (value instanceof Boolean) {
            writer.value(BOOLEAN).value((Boolean) value);
        } else if (value instanceof Integer) {
            writer.value(INT).value((Integer) value);
        } else if (value instanceof Long) {
            writer.value(LONG).value((Long) value);
        } else if (value instanceof Float) {
            writer.value(FLOAT).value((Float) value);
        } else if (value instanceof String) {
            writer.value(STRING).value((String) value);
        } else {
            writer.value(STRINGS);
            for (Object item : (Set<?>) value) {
                writer.value((String) item);
            }
        }
        writer.endArray();
    }

    private static void writeTable(JsonWriter writer, TableRows table) throws IOException {
        writer.beginObject();
        writer.name(COLUMNS).beginArray();
        for (String column : table.columns()) {
            writer.value(column);
        }
        writer.endArray();
        writer.name(ROWS).beginArray();
        for (TableRow row : table) {
            writer.beginArray();
            for (Object value : row.values()) {
                if (value instanceof Number) {
                    writer.value((Number) value);
                } else {
                    writer.value((String) value);
                }
            }
            writer.endArray();
        }
        writer.endArray();
        writer.endObject();
    }

    static LibraryBackup read(JsonReader reader, int databaseVersion) throws IOException {
        reader.beginObject();
        requireName(reader, VERSION_NAME);
        if (reader.nextInt() != VERSION) {
            return skipRest(reader);
        }
        requireName(reader, DATABASE);
        if (reader.nextInt() > databaseVersion) {
            return skipRest(reader);
        }
        requireName(reader, PREFERENCES);
        Map<String, Map<String, Object>> preferences = readPreferences(reader);
        requireName(reader, TABLES);
        Map<LibraryTable, TableRows> tables = readTables(reader);
        reader.endObject();
        preferences.keySet().retainAll(StoredPreferences.FILES);
        return tables.keySet().equals(LibraryDatabase.EXPORTED_TABLES) ? new LibraryBackup(tables, preferences) : null;
    }

    private static LibraryBackup skipRest(JsonReader reader) throws IOException {
        while (reader.hasNext()) {
            reader.nextName();
            reader.skipValue();
        }
        reader.endObject();
        return null;
    }

    private static Map<LibraryTable, TableRows> readTables(JsonReader reader) throws IOException {
        Map<LibraryTable, TableRows> tables = new EnumMap<>(LibraryTable.class);
        reader.beginObject();
        while (reader.hasNext()) {
            LibraryTable table = LibraryTable.named(reader.nextName());
            if (table != null) {
                tables.put(table, readTable(reader));
            } else {
                reader.skipValue();
            }
        }
        reader.endObject();
        return tables;
    }

    private static void requireName(JsonReader reader, String expected) throws IOException {
        if (!expected.equals(reader.nextName())) {
            throw InvalidBackupException.damaged("The backup has no " + expected);
        }
    }

    private static Map<String, Map<String, Object>> readPreferences(JsonReader reader) throws IOException {
        Map<String, Map<String, Object>> files = new LinkedHashMap<>();
        reader.beginObject();
        while (reader.hasNext()) {
            Map<String, Object> values = new LinkedHashMap<>();
            files.put(reader.nextName(), values);
            reader.beginObject();
            while (reader.hasNext()) {
                values.put(reader.nextName(), readPreference(reader));
            }
            reader.endObject();
        }
        reader.endObject();
        return files;
    }

    private static Object readPreference(JsonReader reader) throws IOException {
        reader.beginArray();
        Object value;
        switch (reader.nextString()) {
            case BOOLEAN:
                value = reader.nextBoolean();
                break;
            case INT:
                value = reader.nextInt();
                break;
            case LONG:
                value = reader.nextLong();
                break;
            case FLOAT:
                value = (float) reader.nextDouble();
                break;
            case STRING:
                value = reader.nextString();
                break;
            case STRINGS:
                Set<String> items = new LinkedHashSet<>();
                while (reader.hasNext()) {
                    items.add(reader.nextString());
                }
                value = items;
                break;
            default:
                throw InvalidBackupException.damaged("Unknown preference type in the backup");
        }
        reader.endArray();
        return value;
    }

    private static TableRows readTable(JsonReader reader) throws IOException {
        reader.beginObject();
        requireName(reader, COLUMNS);
        List<String> columns = new ArrayList<>();
        reader.beginArray();
        while (reader.hasNext()) {
            columns.add(reader.nextString());
        }
        reader.endArray();
        requireName(reader, ROWS);
        TableRows table = new TableRows(columns);
        reader.beginArray();
        while (reader.hasNext()) {
            Object[] row = new Object[columns.size()];
            reader.beginArray();
            for (int index = 0; index < row.length; index++) {
                row[index] = readValue(reader);
            }
            reader.endArray();
            table.add(row);
        }
        reader.endArray();
        reader.endObject();
        return table;
    }

    static Object readValue(JsonReader reader) throws IOException {
        JsonToken token = reader.peek();
        if (token == JsonToken.NULL) {
            reader.nextNull();
            return null;
        }
        String text = reader.nextString();
        if (token == JsonToken.STRING) {
            return text;
        }
        boolean decimal = text.indexOf('.') >= 0 || text.indexOf('e') >= 0 || text.indexOf('E') >= 0;
        if (decimal) {
            return Double.valueOf(text);
        }
        return Long.valueOf(text);
    }

}
