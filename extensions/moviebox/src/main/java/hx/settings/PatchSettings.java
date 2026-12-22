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
package hx.settings;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import app.morphe.extension.shared.Utils;
import hx.downloads.DownloadConnections;
import hx.platform.PatchSwitches;

public final class PatchSettings {

    public static final String LOG_TAG = "hxMovieBox";

    public static final String PREFERENCES_NAME = PatchSwitches.PREFERENCES_NAME;

    private PatchSettings() {
    }

    @SuppressLint("ApplySharedPref")
    static boolean setEnabled(Context context, String key, boolean enabled) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(key, enabled)
            .commit();
    }

    @SuppressLint("ApplySharedPref")
    static boolean setDownloadConnections(Context context, int connections) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(DownloadConnections.KEY, connections)
            .commit();
    }

    @SuppressLint("ApplySharedPref")
    public static boolean resetToDefaults() {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.edit().clear().commit();
    }

    static SharedPreferences preferences() {
        Context context = Utils.getContext();
        return (context != null) ? context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE) : null;
    }

}
