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
package app.hxreborn.extension.snapseed;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public final class PatchSettings {

    public static final String LOG_TAG = "hxSnapseed";

    public static final String FILE_BROWSER = "file_browser";

    public static final String RECENT_PHOTOS = "recent_photos";

    public static final String CROP_RATIOS = "crop_ratios";

    public static final String AUTO_BUTTON = "auto_button";

    public static final String EXPORT_FOLDER = "export_folder";

    public static final String EXPORT_SIZES = "export_sizes";

    public static final String HIDDEN_FEATURES = "hidden_features";

    public static final String MISSING_FEATURES = "missing_features";

    public static final String PLAIN_FONT = "plain_font";

    public static final String DISABLE_PROMPTS = "disable_prompts";

    public static final String DISABLE_ANALYTICS = "disable_analytics";

    private static final String PREFERENCES_NAME = "hx_snapseed_patches";

    private static volatile SharedPreferences cachedPreferences;

    private PatchSettings() {
    }

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public static SharedPreferences preferences() {
        if (cachedPreferences == null) {
            Context context = application();
            if (context != null) {
                cachedPreferences = preferences(context);
            }
        }
        return cachedPreferences;
    }

    public static boolean isEnabled(String key) {
        SharedPreferences preferences = preferences();
        return preferences == null || preferences.getBoolean(key, true);
    }

    public static boolean isEnabled(Context context, String key) {
        return preferences(context).getBoolean(key, true);
    }

    @SuppressLint("ApplySharedPref")
    public static boolean setEnabled(Context context, String key, boolean enabled) {
        return preferences(context).edit().putBoolean(key, enabled).commit();
    }

    @SuppressLint("ApplySharedPref")
    public static boolean resetToDefaults(Context context) {
        return preferences(context).edit().clear().commit();
    }

    @SuppressLint({ "PrivateApi", "DiscouragedPrivateApi" })
    public static Context application() {
        try {
            return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
        } catch (ReflectiveOperationException ex) {
            Log.w(LOG_TAG, "ActivityThread.currentApplication failed", ex);
            return null;
        }
    }

}
