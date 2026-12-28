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
package app.hxreborn.extension.ridmik;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

@SuppressWarnings("unused")
public final class PatchSettings {

    public static final String LOG_TAG = "hxRidmik";

    public static final String DISABLE_LONG_PRESS_EDITING = "disable_long_press_editing";

    public static final String DISABLE_SPACE_BAR_CURSOR = "disable_space_bar_cursor";

    static final String PREFERENCES_NAME = "hx_ridmik_patches";

    private PatchSettings() {
    }

    public static boolean isLongPressEditingDisabled() {
        return isEnabled(DISABLE_LONG_PRESS_EDITING);
    }

    public static boolean isSpaceBarCursorDisabled() {
        return isEnabled(DISABLE_SPACE_BAR_CURSOR);
    }

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context context, String key) {
        return preferences(context).getBoolean(key, isOnByDefault(key));
    }

    @SuppressLint("ApplySharedPref")
    public static boolean setEnabled(Context context, String key, boolean enabled) {
        return preferences(context).edit().putBoolean(key, enabled).commit();
    }

    @SuppressLint("ApplySharedPref")
    public static boolean resetToDefaults(Context context) {
        return preferences(context).edit().clear().commit();
    }

    private static boolean isEnabled(String key) {
        Context context = application();
        return (context != null) ? isEnabled(context, key) : isOnByDefault(key);
    }

    private static boolean isOnByDefault(String key) {
        return !DISABLE_SPACE_BAR_CURSOR.equals(key);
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
