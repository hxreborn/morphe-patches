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

final class OfficialSection {

    private final Map<String, List<JsonEntry>> entries = new HashMap<>();

    private final Map<String, List<Long>> ids = new HashMap<>();

    static OfficialSection read(JsonReader reader) throws IOException {
        OfficialSection section = new OfficialSection();
        reader.beginObject();
        while (reader.hasNext()) {
            String name = reader.nextName();
            if (reader.peek() == JsonToken.BEGIN_ARRAY) {
                section.readArray(reader, name);
            } else {
                reader.skipValue();
            }
        }
        reader.endObject();
        return section;
    }

    private void readArray(JsonReader reader, String name) throws IOException {
        List<JsonEntry> objects = new ArrayList<>();
        List<Long> numbers = new ArrayList<>();
        reader.beginArray();
        while (reader.hasNext()) {
            if (reader.peek() == JsonToken.BEGIN_OBJECT) {
                objects.add(JsonEntry.read(reader));
            } else if (reader.peek() == JsonToken.NUMBER) {
                Object number = LibraryFormat.readValue(reader);
                if (number instanceof Long) {
                    numbers.add((Long) number);
                }
            } else {
                reader.skipValue();
            }
        }
        reader.endArray();
        this.entries.put(name, objects);
        this.ids.put(name, numbers);
    }

    List<JsonEntry> entries(String name) {
        List<JsonEntry> found = this.entries.get(name);
        return (found != null) ? found : Collections.emptyList();
    }

    List<Long> ids(String name) {
        List<Long> found = this.ids.get(name);
        return (found != null) ? found : Collections.emptyList();
    }

}
