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
package app.hxreborn.extension.snapseed.export;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

import app.hxreborn.extension.snapseed.PatchSettings;

@SuppressWarnings("unused")
public final class ExportSizes {

    public static final List<String> OFFERED = List.of("8000", "6000", "5000", "3000", "2500", "1600", "1080");

    private static final Set<String> DEFAULT_SELECTED = Set.of("3000", "2500");

    private ExportSizes() {
    }

    public static String[] values(String[] hostValues) {
        return withSelected(hostValues, hostValues, selected());
    }

    public static String[] names(String[] hostNames, String[] hostValues) {
        return withSelected(hostNames, hostValues, selected());
    }

    static String[] withSelected(String[] hostTexts, String[] hostValues, Set<String> selected) {
        List<String> texts = new ArrayList<>(Arrays.asList(hostTexts));
        List<String> values = new ArrayList<>(Arrays.asList(hostValues));
        int lastHostIndex = hostValues.length - 1;
        for (String size : OFFERED) {
            if (selected.contains(size) && !values.contains(size)) {
                int index = insertionIndex(values, Integer.parseInt(size));
                values.add(index, size);
                texts.add(index, hostTexts[lastHostIndex].replace(hostValues[lastHostIndex], size));
            }
        }
        return texts.toArray(new String[0]);
    }

    private static int insertionIndex(List<String> values, int size) {
        int index = 1;
        while (index < values.size() && Integer.parseInt(values.get(index)) > size) {
            index++;
        }
        return index;
    }

    private static Set<String> selected() {
        SharedPreferences preferences = PatchSettings.preferences();
        return (preferences != null) ? selected(preferences) : Collections.emptySet();
    }

    public static HashSet<String> selected(Context context) {
        return selected(PatchSettings.preferences(context));
    }

    private static HashSet<String> selected(SharedPreferences preferences) {
        return new HashSet<>(preferences.getStringSet(PatchSettings.EXPORT_SIZES, DEFAULT_SELECTED));
    }

    @SuppressLint("ApplySharedPref")
    public static boolean save(Context context, Set<String> sizes) {
        return PatchSettings.preferences(context)
            .edit()
            .putStringSet(PatchSettings.EXPORT_SIZES, new HashSet<>(sizes))
            .commit();
    }

}
