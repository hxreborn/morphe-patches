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
package app.hxreborn.extension.aliexpress.navigation;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import app.hxreborn.extension.aliexpress.PatchSettings;

@SuppressWarnings("unused")
public final class NavigationButtons {

    private static final Set<View> WATCHED_BARS = Collections.newSetFromMap(new WeakHashMap<>());

    private NavigationButtons() {
    }

    private static int categoriesTabId() {
        return 0;
    }

    private static int choiceTabId() {
        return 0;
    }

    private static int cartTabId() {
        return 0;
    }

    private static int accountTabId() {
        return 0;
    }

    private static int tabOverlayId() {
        return 0;
    }

    public static void hideTabs(View bar, Menu menu) {
        boolean hidesTab = false;
        for (NavigationTab tab : NavigationTab.values()) {
            final MenuItem item = menu.findItem(tabId(tab));
            if (item == null) {
                continue;
            }
            final boolean shown = !PatchSettings.isTabHidden(tab);
            if (item.isVisible() != shown) {
                item.setVisible(shown);
            }
            hidesTab |= !shown;
        }
        if (WATCHED_BARS.add(bar)) {
            final boolean alignsOverlay = hidesTab;
            bar.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
                recordTabTitles(menu);
                if (alignsOverlay) {
                    alignChoiceOverlay(bar);
                }
            });
        }
    }

    private static void recordTabTitles(Menu menu) {
        for (NavigationTab tab : NavigationTab.values()) {
            final MenuItem item = menu.findItem(tabId(tab));
            if (item != null) {
                PatchSettings.recordOfferedTab(tab, item.getTitle());
            }
        }
    }

    private static void alignChoiceOverlay(View bar) {
        final View choice = bar.findViewById(choiceTabId());
        final View overlay = findAbove(bar, tabOverlayId());
        if (choice == null || overlay == null) {
            return;
        }
        if (choice.getVisibility() == View.GONE) {
            if (overlay.getVisibility() == View.VISIBLE) {
                overlay.setVisibility(View.INVISIBLE);
            }
            return;
        }
        final int[] position = new int[2];
        choice.getLocationOnScreen(position);
        final float choiceCenter = position[0] + choice.getWidth() / 2f;
        overlay.getLocationOnScreen(position);
        final float overlayCenter = position[0] - overlay.getTranslationX() + overlay.getWidth() / 2f;
        final float shift = choiceCenter - overlayCenter;
        if (overlay.getTranslationX() != shift) {
            overlay.setTranslationX(shift);
        }
    }

    private static View findAbove(View view, int id) {
        for (ViewParent parent = view.getParent(); parent instanceof ViewGroup group; parent = group.getParent()) {
            final View found = group.findViewById(id);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private static int tabId(NavigationTab tab) {
        return switch (tab) {
            case CATEGORIES -> categoriesTabId();
            case CHOICE -> choiceTabId();
            case CART -> cartTabId();
            case ACCOUNT -> accountTabId();
        };
    }

}
