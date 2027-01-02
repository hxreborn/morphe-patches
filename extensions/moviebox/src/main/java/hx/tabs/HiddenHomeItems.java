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
package hx.tabs;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import hx.platform.PatchSwitches;

public final class HiddenHomeItems {

    public static final String CATEGORIES_KEY = "hidden_home_categories";

    public static final String ROWS_KEY = "hidden_home_rows";

    public static final String BOTTOM_TABS_KEY = "hidden_bottom_tabs";

    private static final String VERSION_MARK = "-hx";

    private HiddenHomeItems() {
    }

    public static HashSet<String> categories(Context context) {
        return read(context, CATEGORIES_KEY);
    }

    public static HashSet<String> bottomTabs(Context context) {
        return read(context, BOTTOM_TABS_KEY);
    }

    public static HashSet<String> savedRows(Context context) {
        return read(context, ROWS_KEY);
    }

    public static List<HomeRow> rows(Context context) {
        return parseRows(savedRows(context));
    }

    static List<HomeRow> parseRows(Set<String> savedRows) {
        List<HomeRow> rows = new ArrayList<>();
        for (String saved : savedRows) {
            HomeRow row = HomeRow.parse(saved);
            if (row != null) {
                rows.add(row);
            }
        }
        return rows;
    }

    public static boolean saveCategories(Context context, Set<String> codes) {
        return write(context, CATEGORIES_KEY, codes);
    }

    public static boolean saveBottomTabs(Context context, Set<String> codes) {
        return write(context, BOTTOM_TABS_KEY, codes);
    }

    public static boolean saveRows(Context context, Collection<HomeRow> rows) {
        Set<String> saved = new HashSet<>();
        for (HomeRow row : rows) {
            saved.add(row.serialize());
        }
        return write(context, ROWS_KEY, saved);
    }

    static String versionMark(Set<String> hidden) {
        return hidden.isEmpty() ? "" : VERSION_MARK + Integer.toHexString(new TreeSet<>(hidden).toString().hashCode());
    }

    static boolean hasVersionMark(String version) {
        return version.contains(VERSION_MARK);
    }

    private static HashSet<String> read(Context context, String key) {
        return new HashSet<>(preferences(context).getStringSet(key, Collections.emptySet()));
    }

    @SuppressLint("ApplySharedPref")
    private static boolean write(Context context, String key, Set<String> values) {
        return preferences(context).edit().putStringSet(key, values).commit();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PatchSwitches.PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

}
