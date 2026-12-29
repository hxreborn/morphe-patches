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

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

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

    public static final String HIDE_ALL_TAB = "hide_all_tab";

    public static final String HIDE_HOME_TAB = "hide_home_tab";

    public static final String PREFERENCES_NAME = "hx_botim_patches";

    private static final Set<String> OFF_BY_DEFAULT = Collections
        .unmodifiableSet(new HashSet<>(Arrays.asList(HIDE_ALL_TAB, HIDE_HOME_TAB)));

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

    public static boolean isAllTabHidden() {
        return isEnabled(HIDE_ALL_TAB);
    }

    public static boolean isHomeTabHidden() {
        return isEnabled(HIDE_HOME_TAB);
    }

    private static boolean isEnabled(String key) {
        return isEnabled(Utils.getContext(), key);
    }

    public static boolean isEnabled(Context context, String key) {
        boolean fallback = !OFF_BY_DEFAULT.contains(key);
        return (context != null) ? preferences(context).getBoolean(key, fallback) : fallback;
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
