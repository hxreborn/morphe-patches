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
package app.hxreborn.extension.weather24;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public final class PatchSettings {

    public static final String LOG_TAG = "hxWeather24";

    public static final String HIDE_FORECAST_VIDEOS = "hide_forecast_videos";

    public static final String HIDE_SKI_AREAS = "hide_ski_areas";

    public static final String REMEMBER_FORECAST_LIST = "remember_forecast_list";

    static final String PREFERENCES_NAME = "hx_weather24_patches";

    private PatchSettings() {
    }

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(String key) {
        Context context = application();
        return context == null || isEnabled(context, key);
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
    private static Context application() {
        try {
            return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
        } catch (ReflectiveOperationException ex) {
            Log.w(LOG_TAG, "ActivityThread.currentApplication failed", ex);
            return null;
        }
    }

}
