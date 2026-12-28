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
package app.hxreborn.extension.deepseek.localapi.openai;

import java.util.Iterator;
import java.util.TreeMap;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Assert;

final class JsonAssert {

    private JsonAssert() {
    }

    static void assertSame(String expected, JSONObject actual) throws JSONException {
        Assert.assertEquals(ordered(new JSONObject(expected)), ordered(actual));
    }

    private static String ordered(Object value) throws JSONException {
        if (value instanceof JSONObject) {
            JSONObject object = (JSONObject) value;
            TreeMap<String, String> fields = new TreeMap<>();
            Iterator<String> names = object.keys();
            while (names.hasNext()) {
                String name = names.next();
                fields.put(name, ordered(object.get(name)));
            }
            return fields.toString();
        }
        if (value instanceof JSONArray) {
            JSONArray array = (JSONArray) value;
            StringBuilder items = new StringBuilder("[");
            for (int index = 0; index < array.length(); index++) {
                items.append(ordered(array.get(index))).append(',');
            }
            return items.append(']').toString();
        }
        return (value instanceof String) ? JSONObject.quote((String) value) : value.toString();
    }

}
