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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@SuppressWarnings("unused")
public final class NavigationTabs {

    private static final int MAX_TABS_WITHOUT_OVERFLOW = 6;

    private static final int TABS_BESIDE_OVERFLOW = 5;

    private NavigationTabs() {
    }

    public static Object arrange(Object tabsState) {
        Set<Object> hidden = hiddenTabs();
        if (hidden.isEmpty()) {
            return tabsState;
        }
        hidden.remove(HostTabs.selectedTab(tabsState));
        return hidden.isEmpty() ? tabsState
                : HostTabs.withTabItems(tabsState, withoutHiddenTabs(HostTabs.tabItems(tabsState), hidden));
    }

    private static Set<Object> hiddenTabs() {
        Set<Object> hidden = new HashSet<>();
        addIfHidden(hidden, NavigationTab.QUESTS, HostTabs.questsTab());
        addIfHidden(hidden, NavigationTab.LEAGUES, HostTabs.leaguesTab());
        addIfHidden(hidden, NavigationTab.FEED, HostTabs.feedTab());
        addIfHidden(hidden, NavigationTab.SHOP, HostTabs.shopTab());
        addIfHidden(hidden, NavigationTab.SUPER, HostTabs.superTab());
        return hidden;
    }

    private static void addIfHidden(Set<Object> hidden, NavigationTab tab, Object hostTab) {
        if (tab.isHidden()) {
            hidden.add(hostTab);
        }
    }

    private static ArrayList<Object> withoutHiddenTabs(List<?> items, Set<Object> hidden) {
        boolean overflows = countShown(items, hidden) > MAX_TABS_WITHOUT_OVERFLOW;
        ArrayList<Object> arranged = new ArrayList<>(items.size());
        int position = 0;
        for (Object item : items) {
            Object tab = HostTabs.tabOf(item);
            if (isShown(item, hidden)) {
                arranged.add(HostTabs.visibleItem(tab, overflows && position >= TABS_BESIDE_OVERFLOW));
                position++;
            } else {
                arranged.add(HostTabs.hiddenItem(tab));
            }
        }
        return arranged;
    }

    private static int countShown(List<?> items, Set<Object> hidden) {
        int shown = 0;
        for (Object item : items) {
            if (isShown(item, hidden)) {
                shown++;
            }
        }
        return shown;
    }

    private static boolean isShown(Object item, Set<Object> hidden) {
        return HostTabs.isVisible(item) && !hidden.contains(HostTabs.tabOf(item));
    }

}
