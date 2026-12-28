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
package app.hxreborn.extension.blockit.suitcases;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.content.SharedPreferences;

@SuppressWarnings("unused")
public final class SuitcaseApps {

    private static final String ALL_SUITCASES_KEY = "hx_all_suitcases";

    private static final String PREMIUM_KEY = "is_ad_remove";

    private static final String BIG_SUITCASE_KEY = "bag_six_owned";

    private static final String ACTIVE_SUITCASE_KEY = "active_bag";

    private static final String APPS_KEY = "whitelist_apps";

    private static final String APP_SEPARATOR = "#";

    private static final int SUITCASE_COUNT = 3;

    private static final int SMALL_SUITCASE_SIZE = 3;

    private static final int BIG_SUITCASE_SIZE = 6;

    private SuitcaseApps() {

    }

    public static void addOtherSuitcases(List<String> allowedApps, SharedPreferences preferences) {
        for (List<String> apps : usableSuitcases(preferences)) {
            for (String app : apps) {
                if (!allowedApps.contains(app)) {
                    allowedApps.add(app);
                }
            }
        }
    }

    static boolean areAllUsable(SharedPreferences preferences) {
        return preferences.getBoolean(ALL_SUITCASES_KEY, true);
    }

    static boolean saveAllUsable(SharedPreferences preferences, boolean allUsable) {
        return preferences.edit().putBoolean(ALL_SUITCASES_KEY, allUsable).commit();
    }

    static List<List<String>> usableSuitcases(SharedPreferences preferences) {
        if (!areAllUsable(preferences) || !preferences.getBoolean(PREMIUM_KEY, false)) {
            return Collections.emptyList();
        }
        List<List<String>> suitcases = new ArrayList<>();
        int active = activeSuitcase(preferences);
        for (int offset = 0; offset < SUITCASE_COUNT; offset++) {
            List<String> apps = apps(preferences, (active + offset) % SUITCASE_COUNT);
            if (!apps.isEmpty()) {
                suitcases.add(apps);
            }
        }
        return suitcases;
    }

    private static int activeSuitcase(SharedPreferences preferences) {
        int active = preferences.getInt(ACTIVE_SUITCASE_KEY, 0);
        return (active < 0 || active >= SUITCASE_COUNT) ? 0 : active;
    }

    private static List<String> apps(SharedPreferences preferences, int suitcase) {
        String key = (suitcase == 0) ? APPS_KEY : APPS_KEY + "_" + suitcase;
        String[] slots = preferences.getString(key, "").split(APP_SEPARATOR, -1);
        int size = preferences.getBoolean(BIG_SUITCASE_KEY, false) ? BIG_SUITCASE_SIZE : SMALL_SUITCASE_SIZE;
        List<String> apps = new ArrayList<>();
        for (int slot = 0; slot < Math.min(size, slots.length); slot++) {
            if (!slots[slot].isEmpty()) {
                apps.add(slots[slot]);
            }
        }
        return apps;
    }

}
