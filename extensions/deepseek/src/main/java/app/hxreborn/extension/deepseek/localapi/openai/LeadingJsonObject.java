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

import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

final class LeadingJsonObject {

    final JSONObject json;

    final String rest;

    private LeadingJsonObject(JSONObject json, String rest) {
        this.json = json;
        this.rest = rest;
    }

    static LeadingJsonObject of(String text) {
        try {
            JSONTokener tokener = new JSONTokener(text);
            Object value = tokener.nextValue();
            if (!(value instanceof JSONObject)) {
                return null;
            }
            StringBuilder rest = new StringBuilder();
            while (tokener.more()) {
                rest.append(tokener.next());
            }
            return new LeadingJsonObject((JSONObject) value, rest.toString().trim());
        } catch (JSONException | StackOverflowError ex) {
            return null;
        }
    }

    static String normalized(String text) {
        LeadingJsonObject object = of(text);
        return (object != null && object.rest.isEmpty()) ? textOf(object.json) : null;
    }

    static String textOf(JSONObject json) {
        try {
            return json.toString();
        } catch (StackOverflowError ex) {
            return null;
        }
    }

}
