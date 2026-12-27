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
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

final class StoredPreferences {

    static final String PINNED_SHOWS = "PREFERENCES_WATCHLIST";

    static final String PINNED_MOVIES = "PREFERENCES_PROGRESS_MOVIES";

    static final String ON_HOLD_SHOWS = "PREFERENCES_PROGRESS_SHOWS_ON_HOLD";

    private static final String SETTINGS = "PREFERENCES_MISC";

    static final Set<String> FILES = Collections.unmodifiableSet(new LinkedHashSet<>(
            Arrays.asList(SETTINGS, "PREFERENCES_SPOILERS", PINNED_SHOWS, PINNED_MOVIES, ON_HOLD_SHOWS)));

    private static final Set<String> TITLE_FILES = Collections
        .unmodifiableSet(new LinkedHashSet<>(Arrays.asList(PINNED_SHOWS, PINNED_MOVIES, ON_HOLD_SHOWS)));

    private static final String ACCOUNT = "PREFERENCES_NETWORK";

    private static final String TRAKT_TOKEN = "TRAKT_ACCESS_TOKEN";

    private static final String LANGUAGE_APPLIED = "LOCALE_INITIALISED";

    private static final Set<String> DEVICE_KEYS = Collections
        .unmodifiableSet(new HashSet<>(Arrays.asList("KEY_PREMIUM", "KEY_USER_ID", "INSTALL_TIMESTAMP",
                "KEY_RATE_APP_COUNT", "KEY_RATE_APP_TIMESTAMP", "APP_VERSION", "APP_VERSION_NAME",
                "KEY_LAST_SYNC_TIMESTAMP", "TWITTER_AD_ENABLED")));

    private final Context context;

    StoredPreferences(Context context) {
        this.context = context;
    }

    Map<String, Map<String, Object>> read() {
        Map<String, Map<String, Object>> files = new LinkedHashMap<>();
        for (String file : FILES) {
            Map<String, Object> values = new TreeMap<>(open(file).getAll());
            values.keySet().removeAll(DEVICE_KEYS);
            files.put(file, values);
        }
        return files;
    }

    boolean hasTraktToken() {
        return open(ACCOUNT).contains(TRAKT_TOKEN);
    }

    Map<String, Map<String, Object>> readForBackup() {
        Map<String, Map<String, Object>> files = read();
        files.get(SETTINGS).remove(LANGUAGE_APPLIED);
        return files;
    }

    void restore(Map<String, Map<String, Object>> files, ImportMode mode) throws IOException {
        replace((mode == ImportMode.ADD) ? addTitles(files) : files);
    }

    private Map<String, Map<String, Object>> addTitles(Map<String, Map<String, Object>> files) {
        Map<String, Map<String, Object>> merged = read();
        merged.keySet().retainAll(TITLE_FILES);
        for (Map.Entry<String, Map<String, Object>> file : merged.entrySet()) {
            Map<String, Object> added = files.get(file.getKey());
            if (added != null) {
                file.getValue().putAll(added);
            }
        }
        return merged;
    }

    @SuppressLint("ApplySharedPref")
    void replace(Map<String, Map<String, Object>> files) throws IOException {
        for (Map.Entry<String, Map<String, Object>> file : files.entrySet()) {
            SharedPreferences preferences = open(file.getKey());
            SharedPreferences.Editor editor = preferences.edit();
            for (String key : preferences.getAll().keySet()) {
                if (!DEVICE_KEYS.contains(key)) {
                    editor.remove(key);
                }
            }
            for (Map.Entry<String, Object> preference : file.getValue().entrySet()) {
                if (!DEVICE_KEYS.contains(preference.getKey())) {
                    put(editor, preference.getKey(), preference.getValue());
                }
            }
            if (!editor.commit()) {
                throw new IOException("Preferences were not saved");
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void put(SharedPreferences.Editor editor, String key, Object value) {
        if (value instanceof Boolean) {
            editor.putBoolean(key, (Boolean) value);
        } else if (value instanceof Integer) {
            editor.putInt(key, (Integer) value);
        } else if (value instanceof Long) {
            editor.putLong(key, (Long) value);
        } else if (value instanceof Float) {
            editor.putFloat(key, (Float) value);
        } else if (value instanceof String) {
            editor.putString(key, (String) value);
        } else {
            editor.putStringSet(key, (Set<String>) value);
        }
    }

    private SharedPreferences open(String file) {
        return this.context.getSharedPreferences(file, Context.MODE_PRIVATE);
    }

}
