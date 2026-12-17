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
package app.hxreborn.extension.terabox.navigation;

import java.util.Arrays;
import java.util.List;

import android.view.View;

@SuppressWarnings("unused")
public final class NavigationButtons {

    private NavigationButtons() {
    }

    static int homeTabId() {
        return 0;
    }

    static int homeIconId() {
        return 0;
    }

    static int homeAnimationId() {
        return 0;
    }

    static int homeLabelId() {
        return 0;
    }

    static int teraAiTabId() {
        return 0;
    }

    static int raisedBackgroundId() {
        return 0;
    }

    public static void arrangeTabBar(View tabBar) {
        if (tabBar == null) {
            return;
        }
        boolean homeHidden = isHomeTabHidden();
        if (homeHidden) {
            hideHomeTab(tabBar);
        }
        if (homeHidden || NavigationTab.DISCOVER.isHidden()) {
            alignRaisedBackground(tabBar);
        }
    }

    private static void hideHomeTab(View tabBar) {
        List<Integer> homeViews = Arrays.asList(homeTabId(), homeIconId(), homeAnimationId(), homeLabelId());
        for (int id : homeViews) {
            View view = tabBar.findViewById(id);
            if (view != null) {
                view.setVisibility(View.GONE);
            }
        }
    }

    private static void alignRaisedBackground(View tabBar) {
        View background = tabBar.findViewById(raisedBackgroundId());
        View teraAiTab = tabBar.findViewById(teraAiTabId());
        if (background != null && teraAiTab != null) {
            tabBar.addOnLayoutChangeListener(new RaisedBackgroundAligner(background, teraAiTab));
        }
    }

    public static boolean isHomeTabHidden() {
        return NavigationTab.HOME.isHidden();
    }

    public static boolean showTeraAiTab(boolean shown) {
        return shown && !NavigationTab.TERA_AI.isHidden();
    }

    public static boolean showDiscoverTab(boolean shown) {
        return shown && !NavigationTab.DISCOVER.isHidden();
    }

    public static String availableTab(String tabTag) {
        return (StartPage.HOME.tabTag.equals(tabTag) && isHomeTabHidden()) ? StartPage.FILES.tabTag : tabTag;
    }

}
