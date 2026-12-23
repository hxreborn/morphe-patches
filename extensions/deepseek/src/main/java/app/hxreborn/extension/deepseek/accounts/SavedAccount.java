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
package app.hxreborn.extension.deepseek.accounts;

import java.util.regex.Pattern;

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.host.AccountLabel;

final class SavedAccount {

    private static final Pattern ID_PATTERN = Pattern.compile("[A-Za-z0-9_-]+");

    private static final String ID_FIELD = "id";

    private static final String TOKEN_FIELD = "token";

    private static final String PROFILES_FIELD = "id_profiles";

    private static final String[] PROFILE_LABEL_FIELDS = { "email", "name" };

    final String id;

    final String label;

    final String session;

    private SavedAccount(String id, String label, String session) {
        this.id = id;
        this.label = label;
        this.session = session;
    }

    static SavedAccount parse(String session) {
        if (session == null) {
            return null;
        }
        try {
            JSONObject user = new JSONObject(session);
            String id = user.optString(ID_FIELD, "");
            if (!isId(id) || user.isNull(TOKEN_FIELD) || user.optString(TOKEN_FIELD, "").isEmpty()) {
                return null;
            }
            return new SavedAccount(id, label(user), session);
        } catch (JSONException ex) {
            Log.w(PatchSettings.LOG_TAG, "The signed-in account could not be read");
            return null;
        }
    }

    static SavedAccount unreadable(String id) {
        return new SavedAccount(id, "", null);
    }

    static boolean isId(String id) {
        return ID_PATTERN.matcher(id).matches();
    }

    boolean isReadable() {
        return this.session != null;
    }

    private static String label(JSONObject user) {
        String label = AccountLabel.of(user);
        JSONArray profiles = user.optJSONArray(PROFILES_FIELD);
        JSONObject profile = (profiles != null) ? profiles.optJSONObject(0) : null;
        if (!label.isEmpty() || profile == null) {
            return label;
        }
        for (String field : PROFILE_LABEL_FIELDS) {
            if (!profile.isNull(field) && !profile.optString(field, "").isEmpty()) {
                return profile.optString(field, "");
            }
        }
        return "";
    }

}
