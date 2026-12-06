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
package app.hxreborn.extension.tradingview.watchlist;

import java.util.List;

@SuppressWarnings("unused")
public final class WatchlistBar {

    private static final int SINGLE_LIST_COUNT = 1;

    private static volatile boolean paidPlan = true;

    private static volatile boolean singleList;

    private static volatile boolean editing;

    private WatchlistBar() {
    }

    public static void setPaidPlan(boolean paid) {
        paidPlan = paid;
    }

    public static boolean showsAddListChip() {
        return paidPlan;
    }

    public static void setChips(List<?> chips) {
        singleList = chips.size() == SINGLE_LIST_COUNT;
    }

    public static void setEditing(boolean editMode) {
        editing = editMode;
    }

    public static boolean isEditing() {
        return editing;
    }

    public static boolean isBarHidden() {
        return editing || !paidPlan && singleList;
    }

}
