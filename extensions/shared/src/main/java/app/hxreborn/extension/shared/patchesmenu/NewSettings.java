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
package app.hxreborn.extension.shared.patchesmenu;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.format.DateUtils;

import app.hxreborn.extension.shared.BuildConfig;

final class NewSettings {

    static final String FILE_NAME = "hx_patches_menu";

    static final String BUNDLE_KEY = "bundle";

    private static final String KNOWN_KEY = "known";

    private static final String UNSEEN_KEY = "unseen";

    private static final String SINCE_KEY = "since";

    private static final long DOT_DURATION_MS = 2 * DateUtils.DAY_IN_MILLIS;

    private final SharedPreferences preferences;

    private final String bundleVersion;

    private final Set<String> unopened = new HashSet<>();

    private Set<String> opened = Collections.emptySet();

    NewSettings(SharedPreferences preferences, String bundleVersion) {
        this.preferences = preferences;
        this.bundleVersion = bundleVersion;
    }

    static NewSettings of(Context context) {
        return new NewSettings(context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE),
                BuildConfig.BUNDLE_VERSION);
    }

    void record(Collection<String> settings, long nowMs) {
        Set<String> known = read(KNOWN_KEY);
        Set<String> unseen = read(UNSEEN_KEY);
        long sinceMs = this.preferences.getLong(SINCE_KEY, nowMs);
        if (Math.abs(nowMs - sinceMs) >= DOT_DURATION_MS) {
            unseen.clear();
        }
        boolean updated = !known.isEmpty() && !this.bundleVersion.equals(this.preferences.getString(BUNDLE_KEY, null));
        for (String key : settings) {
            if (known.add(key) && updated) {
                unseen.add(key);
                sinceMs = nowMs;
            }
        }
        this.unopened.addAll(unseen);
        this.preferences.edit()
            .putString(BUNDLE_KEY, this.bundleVersion)
            .putStringSet(KNOWN_KEY, known)
            .putStringSet(UNSEEN_KEY, unseen)
            .putLong(SINCE_KEY, sinceMs)
            .apply();
    }

    Set<String> unopened() {
        return this.unopened;
    }

    Set<String> opened() {
        return this.opened;
    }

    void open(Collection<String> keys) {
        this.opened = new HashSet<>(this.unopened);
        this.opened.retainAll(keys);
        this.unopened.removeAll(this.opened);
        markSeen(keys);
    }

    void markSeen(Collection<String> keys) {
        Set<String> unseen = read(UNSEEN_KEY);
        if (unseen.removeAll(keys)) {
            this.preferences.edit().putStringSet(UNSEEN_KEY, unseen).apply();
        }
    }

    private Set<String> read(String key) {
        return new HashSet<>(this.preferences.getStringSet(key, Collections.emptySet()));
    }

}
