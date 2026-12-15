/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.hiddensettings;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import app.hxreborn.extension.hiddensettings.theme.AmoledSurfaces;

public final class PatchSettings {

    public static final String LOG_TAG = "hxHiddenSettings";

    public static final String AMOLED_THEME = "amoled_theme";

    public static final String AMOLED_SURFACES = "amoled_surfaces";

    private static final String PREFERENCES_NAME = "hx_hiddensettings_patches";

    private PatchSettings() {
    }

    public static boolean amoledTheme(Context context) {
        return preferences(context).getBoolean(AMOLED_THEME, false);
    }

    public static boolean setAmoledTheme(Context context, boolean enabled) {
        boolean saved = preferences(context).edit().putBoolean(AMOLED_THEME, enabled).commit();
        if (!saved) {
            Log.w(LOG_TAG, "AMOLED theme setting could not be saved");
        }
        return saved;
    }

    public static AmoledSurfaces amoledSurfaces(Context context) {
        return AmoledSurfaces.fromKey(preferences(context).getString(AMOLED_SURFACES, null));
    }

    public static boolean setAmoledSurfaces(Context context, AmoledSurfaces surfaces) {
        boolean saved = preferences(context).edit().putString(AMOLED_SURFACES, surfaces.key()).commit();
        if (!saved) {
            Log.w(LOG_TAG, "AMOLED surfaces setting could not be saved");
        }
        return saved;
    }

    public static boolean resetToDefaults(Context context) {
        boolean saved = preferences(context).edit().clear().commit();
        if (!saved) {
            Log.w(LOG_TAG, "Patch settings could not be reset");
        }
        return saved;
    }

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

}
