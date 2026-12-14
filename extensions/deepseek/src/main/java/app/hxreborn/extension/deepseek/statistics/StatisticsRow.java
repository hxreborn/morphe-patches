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
package app.hxreborn.extension.deepseek.statistics;

import android.app.Activity;
import android.widget.LinearLayout;

import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;

@SuppressWarnings("unused")
public final class StatisticsRow {

    private static final String ICON = "hx_deepseek_ic_stats";

    private StatisticsRow() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu) {
        Activity activity = menu.activity();
        String name = AppliedPatches.chatStatisticsName();
        menu.rows().patchStates().report(name, true);
        String title = MenuStrings.patchName(activity, name);
        menu.rows()
            .actionRow(card, ICON, title,
                    MenuStrings.patchDescription(activity, name, AppliedPatches.chatStatisticsDescription()),
                    () -> new StatisticsDialog(activity, menu.style()).show(title));
    }

}
