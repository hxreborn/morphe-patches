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
package app.hxreborn.extension.pepper;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

public final class PatchSettings {

    public static final String LOG_TAG = "hxPepper";

    public static final String MATERIAL_YOU = "material_you";

    public static final String DEAL_CARD_DENSITY = "deal_card_density";

    public static final String FILTER_DEALS = "filter_deals";

    public static final String MATERIAL3_SWITCHES = "material3_switches";

    public static final String MATERIAL3_LOADING_INDICATOR = "material3_loading_indicator";

    public static final String MARK_ALERTS_READ_ON_OPEN = "mark_alerts_read_on_open";

    private static final String PREFERENCES = "hx_pepper_settings";

    private PatchSettings() {
    }

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    public static boolean materialYou(Context context) {
        return preferences(context).getBoolean(MATERIAL_YOU, false);
    }

    public static boolean setMaterialYou(Context context, boolean enabled) {
        SharedPreferences.Editor editor = preferences(context).edit();
        if (enabled) {
            editor.putBoolean(MATERIAL_YOU, true);
        } else {
            editor.remove(MATERIAL_YOU);
        }
        return editor.commit();
    }

    public static boolean markAlertsReadOnOpen(Context context) {
        return preferences(context).getBoolean(MARK_ALERTS_READ_ON_OPEN, false);
    }

    public static boolean isEnabled(Context context, String key) {
        return preferences(context).getBoolean(key, true);
    }

    public static boolean setEnabled(Context context, String key, boolean enabled) {
        return preferences(context).edit().putBoolean(key, enabled).commit();
    }

    @SuppressLint("ApplySharedPref")
    public static boolean resetToDefaults(Context context) {
        SharedPreferences preferences = preferences(context);
        SharedPreferences.Editor editor = preferences.edit();
        for (String key : preferences.getAll().keySet()) {
            editor.remove(key);
        }
        return editor.commit();
    }

}
