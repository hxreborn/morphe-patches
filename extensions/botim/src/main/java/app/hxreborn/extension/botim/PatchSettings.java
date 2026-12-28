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
package app.hxreborn.extension.botim;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import app.morphe.extension.shared.Utils;

@SuppressWarnings("unused")
public final class PatchSettings {

    public static final String LOG_TAG = "hxBotim";

    public static final String REMOVE_BOTIM_AI = "remove_botim_ai";

    public static final String REMOVE_HOME_SECTIONS = "remove_home_sections";

    public static final String PREFERENCES_NAME = "hx_botim_patches";

    private PatchSettings() {
    }

    public static void attach(Application application) {
        Utils.setContext(application);
    }

    public static boolean isBotimAiRemoved() {
        return isEnabled(REMOVE_BOTIM_AI);
    }

    public static boolean areHomeSectionsRemoved() {
        return isEnabled(REMOVE_HOME_SECTIONS);
    }

    private static boolean isEnabled(String key) {
        return isEnabled(Utils.getContext(), key);
    }

    public static boolean isEnabled(Context context, String key) {
        return (context == null) || preferences(context).getBoolean(key, true);
    }

    @SuppressLint("ApplySharedPref")
    public static boolean setEnabled(Context context, String key, boolean enabled) {
        return preferences(context).edit().putBoolean(key, enabled).commit();
    }

    @SuppressLint("ApplySharedPref")
    public static void resetToDefaults(Context context) {
        if (!preferences(context).edit().clear().commit()) {
            Log.w(LOG_TAG, "Patch settings could not be reset");
        }
    }

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

}
