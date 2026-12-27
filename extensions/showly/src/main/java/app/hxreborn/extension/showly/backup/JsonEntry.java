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
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.util.JsonReader;
import android.util.JsonToken;

final class JsonEntry {

    private final Map<String, Object> values = new HashMap<>();

    private final Map<String, List<JsonEntry>> children = new HashMap<>();

    static JsonEntry read(JsonReader reader) throws IOException {
        JsonEntry entry = new JsonEntry();
        reader.beginObject();
        while (reader.hasNext()) {
            String name = reader.nextName();
            if (reader.peek() == JsonToken.BEGIN_ARRAY) {
                entry.children.put(name, readAll(reader));
            } else if (reader.peek() == JsonToken.BEGIN_OBJECT || reader.peek() == JsonToken.BOOLEAN) {
                reader.skipValue();
            } else {
                entry.values.put(name, LibraryFormat.readValue(reader));
            }
        }
        reader.endObject();
        return entry;
    }

    static List<JsonEntry> readAll(JsonReader reader) throws IOException {
        List<JsonEntry> entries = new ArrayList<>();
        reader.beginArray();
        while (reader.hasNext()) {
            if (reader.peek() == JsonToken.BEGIN_OBJECT) {
                entries.add(read(reader));
            } else {
                reader.skipValue();
            }
        }
        reader.endArray();
        return entries;
    }

    List<JsonEntry> children(String name) {
        List<JsonEntry> entries = this.children.get(name);
        return (entries != null) ? entries : Collections.emptyList();
    }

    Long optionalNumber(String name) {
        Object value = this.values.get(name);
        return (value instanceof Long) ? (Long) value : null;
    }

    long number(String name) throws InvalidBackupException {
        Long value = optionalNumber(name);
        if (value == null) {
            throw InvalidBackupException.damaged("The backup has an entry without " + name);
        }
        return value;
    }

    String optionalText(String name) {
        Object value = this.values.get(name);
        return (value != null) ? value.toString() : null;
    }

    String text(String name) throws InvalidBackupException {
        String value = optionalText(name);
        if (value == null) {
            throw InvalidBackupException.damaged("The backup has an entry without " + name);
        }
        return value;
    }

    Long optionalTime(String name) throws InvalidBackupException {
        return (optionalText(name) != null) ? (Long) time(name) : null;
    }

    long time(String name) throws InvalidBackupException {
        Long time = IsoTime.parse(text(name));
        if (time == null) {
            throw InvalidBackupException.damaged("The backup has an entry with an invalid " + name);
        }
        return time;
    }

}
