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
package app.hxreborn.extension.grammarly.suggestions;

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

@SuppressWarnings("unused")
public final class LockedSuggestions {

    private static final String TAG = "hxGrammarly";

    private static final String LOCK_KEY = "free_premium";

    private LockedSuggestions() {
    }

    public static String unlock(String message) {
        if (!message.contains(LOCK_KEY)) {
            return message;
        }
        try {
            JSONObject alert = new JSONObject(message);
            JSONArray replacements = alert.optJSONArray("replacements");
            JSONObject transform = alert.optJSONObject("transformJson");
            if (!alert.optBoolean("hidden") || replacements == null || transform == null) {
                return message;
            }
            if (!transform.has("alternatives")) {
                int start = alert.getInt("begin") - transform.getJSONObject("context").getInt("s");
                int length = alert.getInt("end") - alert.getInt("begin");
                transform.put("alternatives", alternatives(start, length, replacements));
            }
            alert.getJSONObject("extra_properties").remove(LOCK_KEY);
            return alert.put("hidden", false).put("free", true).toString();
        } catch (JSONException ex) {
            Log.w(TAG, "Locked suggestion has an unknown format");
            return message;
        }
    }

    private static JSONArray alternatives(int start, int length, JSONArray replacements) throws JSONException {
        JSONArray alternatives = new JSONArray();
        for (int i = 0; i < replacements.length(); i++) {
            JSONArray ops = new JSONArray();
            if (start > 0) {
                ops.put(new JSONObject().put("retain", start));
            }
            if (length > 0) {
                ops.put(mainEdit("delete", length));
            }
            ops.put(mainEdit("insert", replacements.getString(i)));
            alternatives.put(new JSONObject().put("ops", ops));
        }
        return alternatives;
    }

    private static JSONObject mainEdit(String operation, Object value) throws JSONException {
        return new JSONObject().put(operation, value).put("attributes", new JSONObject().put("type", "main"));
    }

}
