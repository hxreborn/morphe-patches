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
package app.hxreborn.extension.redreader;

import java.util.EnumMap;
import java.util.Map;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import app.hxreborn.extension.redreader.filter.FilterField;
import app.hxreborn.extension.redreader.filter.FilterRules;

@SuppressWarnings("unused")
public final class PatchSettings {

    public static final String LOG_TAG = "hxRedReader";

    static final String PREFERENCES_NAME = "hx_redreader_patches";

    private static SharedPreferences preferences;

    private static volatile FilterRules rules = new FilterRules(new EnumMap<>(FilterField.class));

    private PatchSettings() {
    }

    public static synchronized void initialize(Context context) {
        if (preferences != null) {
            return;
        }
        preferences = context.getApplicationContext().getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        try {
            rules = new FilterRules(savedText());
        } catch (IllegalArgumentException ex) {
            Log.w(LOG_TAG, "Saved post filter rules are invalid", ex);
        }
    }

    public static synchronized String value(FilterField field) {
        return (preferences != null) ? preferences.getString(field.key(), "") : "";
    }

    public static synchronized void save(FilterField edited, String text) {
        Map<FilterField, String> updatedText = savedText();
        updatedText.put(edited, text);
        store(updatedText);
    }

    public static boolean isFiltered(Map<FilterField, String> post) {
        return rules.matches(post);
    }

    public static synchronized void resetToDefaults() {
        store(new EnumMap<>(FilterField.class));
    }

    private static void store(Map<FilterField, String> text) {
        FilterRules updated = new FilterRules(text);
        if (preferences == null) {
            throw new IllegalStateException("Post filter preferences are not initialized");
        }
        SharedPreferences.Editor editor = preferences.edit();
        for (FilterField field : FilterField.values()) {
            String lines = text.get(field);
            editor.putString(field.key(), (lines != null) ? lines : "");
        }
        editor.apply();
        rules = updated;
    }

    private static Map<FilterField, String> savedText() {
        Map<FilterField, String> text = new EnumMap<>(FilterField.class);
        for (FilterField field : FilterField.values()) {
            text.put(field, value(field));
        }
        return text;
    }

}
