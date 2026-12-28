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

import java.util.List;

import android.app.Activity;
import android.content.SharedPreferences;
import android.view.View;

@SuppressWarnings("unused")
public final class BlockedAppRow {

    private static int shownSuitcase;

    private static boolean showingNext;

    private static boolean hasNext;

    private BlockedAppRow() {

    }

    public static void selectApps(List<String> rowApps, SharedPreferences preferences) {
        if (!showingNext) {
            shownSuitcase = 0;
        }
        List<List<String>> suitcases = SuitcaseApps.usableSuitcases(preferences);
        hasNext = suitcases.size() > 1;
        if (suitcases.isEmpty()) {
            return;
        }
        shownSuitcase %= suitcases.size();
        rowApps.clear();
        rowApps.addAll(suitcases.get(shownSuitcase));
    }

    public static void updateNextButton(Activity activity) {
        View button = activity.findViewById(nextButtonId());
        if (button == null) {
            return;
        }
        button.setVisibility(hasNext ? View.VISIBLE : View.GONE);
        button.setOnClickListener((view) -> showNextSuitcase(activity));
    }

    private static void showNextSuitcase(Activity activity) {
        shownSuitcase++;
        showingNext = true;
        redraw(activity);
        showingNext = false;
    }

    private static int nextButtonId() {
        return 0;
    }

    private static void redraw(Activity activity) {

    }

}
