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
package app.hxreborn.extension.musicolet.navigation;

import java.util.List;

import android.view.View;

@SuppressWarnings("unused")
public final class TabOrder {

    static final int QUEUES = 0;

    static final int NOW_PLAYING = 1;

    private static final int DIVIDER = -1;

    private TabOrder() {

    }

    public static boolean canMove(List<Integer> tabs, int enabledCount, int fromRow, int toRow) {
        int moved = tabAt(tabs, enabledCount, fromRow);
        if (moved == NOW_PLAYING) {
            return false;
        }
        if (moved == QUEUES) {
            return true;
        }
        int displaced = tabAt(tabs, enabledCount, toRow);
        boolean displacesEnabledQueues = displaced == QUEUES && toRow < enabledCount;
        return displaced != NOW_PLAYING && !displacesEnabledQueues;
    }

    public static void returnQueuesToFront(View rows, List<Integer> tabs, int enabledCount) {
        int position = tabs.indexOf(QUEUES);
        if (position <= 0 || position >= enabledCount) {
            return;
        }
        tabs.add(0, tabs.remove(position));
        rows.post(() -> reloadRows(rows));
    }

    private static int tabAt(List<Integer> tabs, int enabledCount, int row) {
        if (row == enabledCount) {
            return DIVIDER;
        }
        return tabs.get((row > enabledCount) ? row - 1 : row);
    }

    private static void reloadRows(View rows) {

    }

}
