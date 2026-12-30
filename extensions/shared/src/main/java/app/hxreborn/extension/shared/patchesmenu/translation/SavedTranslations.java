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
package app.hxreborn.extension.shared.patchesmenu.translation;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import android.content.SharedPreferences;
import android.util.Log;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

final class SavedTranslations {

    static final String KEY = "translations";

    private static final String LANGUAGE = "language";

    private static final String TEXTS = "texts";

    private static int clearings;

    private final SharedPreferences preferences;

    SavedTranslations(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    static synchronized int clearings() {
        return clearings;
    }

    static synchronized void clear(SharedPreferences preferences) {
        clearings++;
        preferences.edit().remove(KEY).apply();
    }

    Map<String, String> read(String language) {
        Map<String, String> texts = new HashMap<>();
        if (language == null) {
            return texts;
        }
        try {
            String stored = this.preferences.getString(KEY, null);
            if (stored == null) {
                return texts;
            }
            JSONObject saved = new JSONObject(stored);
            if (!language.equals(saved.getString(LANGUAGE))) {
                return texts;
            }
            JSONObject translations = saved.getJSONObject(TEXTS);
            Iterator<String> originals = translations.keys();
            while (originals.hasNext()) {
                String original = originals.next();
                texts.put(original, translations.getString(original));
            }
            return texts;
        } catch (JSONException | ClassCastException ex) {
            Log.w(SettingsRows.LOG_TAG, "Saved changelog translations are unreadable");
            return new HashMap<>();
        }
    }

    boolean writeUnlessCleared(int clearingsBefore, String language, Map<String, String> texts) {
        synchronized (SavedTranslations.class) {
            return clearings == clearingsBefore && write(language, texts);
        }
    }

    private boolean write(String language, Map<String, String> texts) {
        try {
            String saved = new JSONObject().put(LANGUAGE, language).put(TEXTS, new JSONObject(texts)).toString();
            if (this.preferences.edit().putString(KEY, saved).commit()) {
                return true;
            }
            Log.w(SettingsRows.LOG_TAG, "Changelog translations could not be saved");
        } catch (JSONException ex) {
            Log.w(SettingsRows.LOG_TAG, "Changelog translations could not be encoded");
        }
        return false;
    }

}
