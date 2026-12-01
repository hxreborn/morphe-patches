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
package app.hxreborn.extension.protonpass.navigationbar;

import java.lang.ref.WeakReference;

import app.hxreborn.extension.proton.floatingbar.BarTabs;
import app.hxreborn.extension.proton.floatingbar.FloatingNavigationBar;

@SuppressWarnings("unused")
public final class PassNavigationBar {

    private static final Object[] SELECTIONS = selections();

    private static final Object[] EVENTS = events();

    private static volatile PassTabs tabs = PassTabs.DEFAULT;

    private static volatile WeakReference<Object> onEvent = new WeakReference<>(null);

    private static volatile boolean planIndicatorShown;

    private PassNavigationBar() {
    }

    public static void showTabs(Object selection, boolean showExplore, Object onEvent) {
        if (!FloatingNavigationBar.isEnabled()) {
            return;
        }
        PassNavigationBar.onEvent = new WeakReference<>(onEvent);
        PassTab tab = tabOf(selection);
        FloatingNavigationBar.setOnTabRoute(tab != null);
        show(tabs.show(showExplore, tab));
    }

    public static void showSecurityIcon(int icon) {
        if (FloatingNavigationBar.isEnabled()) {
            show(tabs.withSecurityIcon(icon, false));
        }
    }

    public static void showSecurityBadge() {
        if (FloatingNavigationBar.isEnabled()) {
            PassTabs current = tabs;
            show(current.withSecurityIcon(current.securityIcon(), true));
        }
    }

    public static void markPlanIndicator() {
        planIndicatorShown = true;
    }

    public static void showProfileIcon() {
        if (FloatingNavigationBar.isEnabled()) {
            show(tabs.withPaidProfile(planIndicatorShown));
        }
        planIndicatorShown = false;
    }

    public static BarTabs defaultTabs() {
        return PassTabs.DEFAULT;
    }

    static void select(PassTab tab) {
        Object handler = onEvent.get();
        Object event = EVENTS[tab.ordinal()];
        if (handler != null && event != null) {
            invokeEvent(handler, event);
        }
    }

    private static void show(PassTabs shown) {
        tabs = shown;
        FloatingNavigationBar.show(shown);
    }

    private static PassTab tabOf(Object selection) {
        if (selection == null) {
            return null;
        }
        for (int index = 0; index < SELECTIONS.length; index++) {
            if (SELECTIONS[index] == selection) {
                return PassTab.values()[index];
            }
        }
        return null;
    }

    private static Object[] selections() {
        return new Object[0];
    }

    private static Object[] events() {
        return new Object[0];
    }

    private static void invokeEvent(Object onEvent, Object event) {
    }

}
