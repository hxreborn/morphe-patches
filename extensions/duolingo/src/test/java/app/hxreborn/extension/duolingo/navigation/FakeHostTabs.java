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
import java.util.List;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@SuppressWarnings({ "unused", "unchecked" })
@Implements(HostTabs.class)
public final class FakeHostTabs {

    static final String OVERFLOW = "/overflow";

    static final String HIDDEN = "/hidden";

    static Object tabsState(String selectedTab, List<String> items) {
        List<String> state = new ArrayList<>();
        state.add(selectedTab);
        state.addAll(items);
        return state;
    }

    @Implementation
    public static Object questsTab() {
        return "GOALS";
    }

    @Implementation
    public static Object leaguesTab() {
        return "LEAGUES";
    }

    @Implementation
    public static Object feedTab() {
        return "FEED";
    }

    @Implementation
    public static Object shopTab() {
        return "SHOP";
    }

    @Implementation
    public static Object superTab() {
        return "SUBSCRIPTION";
    }

    @Implementation
    public static List<?> tabItems(Object tabsState) {
        List<String> state = (List<String>) tabsState;
        return state.subList(1, state.size());
    }

    @Implementation
    public static Object selectedTab(Object tabsState) {
        return ((List<String>) tabsState).get(0);
    }

    @Implementation
    public static boolean isVisible(Object item) {
        return !((String) item).endsWith(HIDDEN);
    }

    @Implementation
    public static Object tabOf(Object item) {
        return ((String) item).split("/")[0];
    }

    @Implementation
    public static Object visibleItem(Object tab, boolean inOverflow) {
        return inOverflow ? tab + OVERFLOW : tab;
    }

    @Implementation
    public static Object hiddenItem(Object tab) {
        return tab + HIDDEN;
    }

    @Implementation
    public static Object withTabItems(Object tabsState, ArrayList<Object> items) {
        List<Object> state = new ArrayList<>(items);
        state.add(0, selectedTab(tabsState));
        return state;
    }

}
