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
package app.hxreborn.extension.weather24.forecast;

import android.content.SharedPreferences;

import app.hxreborn.extension.weather24.PatchSettings;

@SuppressWarnings("unused")
public final class RememberedList {

    private static final String LIST_KEY = "hx_forecast_list";

    private static final long UNSET_TIMESTAMP_MILLIS = -1000L;

    private static SharedPreferences preferences;

    private RememberedList() {
    }

    public static void attach(SharedPreferences hostPreferences) {
        preferences = hostPreferences;
    }

    public static void save(Enum<?> list) {
        preferences.edit().putString(LIST_KEY, list.name()).apply();
    }

    public static Enum<?> listToOpen(Enum<?> hostList, long timestampMillis) {
        if (timestampMillis != UNSET_TIMESTAMP_MILLIS
                || !PatchSettings.isEnabled(PatchSettings.REMEMBER_FORECAST_LIST)) {
            return hostList;
        }
        String savedName = preferences.getString(LIST_KEY, null);
        for (Enum<?> list : hostList.getDeclaringClass().getEnumConstants()) {
            if (list.name().equals(savedName)) {
                return list;
            }
        }
        return hostList;
    }

}
