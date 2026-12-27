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
package app.hxreborn.extension.deepseek.localapi.host;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

final class JsonText {

    private JsonText() {
    }

    static JSONObject objectOrNull(String text) {
        Object value = valueOrNull(text);
        return (value instanceof JSONObject) ? (JSONObject) value : null;
    }

    static JSONArray arrayOrNull(String text) {
        Object value = valueOrNull(text);
        return (value instanceof JSONArray) ? (JSONArray) value : null;
    }

    static String stringOrEmpty(JSONObject object, String name) {
        Object value = object.opt(name);
        return (value instanceof String) ? (String) value : "";
    }

    private static Object valueOrNull(String text) {
        if (text == null) {
            return null;
        }
        try {
            JSONTokener tokener = new JSONTokener(text);
            Object value = tokener.nextValue();
            return (tokener.nextClean() == 0) ? value : null;
        } catch (JSONException ex) {
            return null;
        }
    }

}
