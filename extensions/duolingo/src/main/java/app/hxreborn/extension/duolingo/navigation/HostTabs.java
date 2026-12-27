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
package app.hxreborn.extension.duolingo.navigation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class HostTabs {

    private HostTabs() {
    }

    static Object questsTab() {
        return null;
    }

    static Object leaguesTab() {
        return null;
    }

    static Object feedTab() {
        return null;
    }

    static Object shopTab() {
        return null;
    }

    static Object superTab() {
        return null;
    }

    static List<?> tabItems(Object tabsState) {
        return Collections.emptyList();
    }

    static Object selectedTab(Object tabsState) {
        return null;
    }

    static boolean isVisible(Object item) {
        return false;
    }

    static Object tabOf(Object item) {
        return null;
    }

    static Object visibleItem(Object tab, boolean inOverflow) {
        return null;
    }

    static Object hiddenItem(Object tab) {
        return null;
    }

    static Object withTabItems(Object tabsState, ArrayList<Object> items) {
        return tabsState;
    }

}
