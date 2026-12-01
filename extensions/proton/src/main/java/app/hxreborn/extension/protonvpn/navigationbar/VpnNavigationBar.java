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
package app.hxreborn.extension.protonvpn.navigationbar;

import java.util.EnumSet;
import java.util.Set;

import app.hxreborn.extension.proton.floatingbar.BarTabs;
import app.hxreborn.extension.proton.floatingbar.FloatingNavigationBar;

@SuppressWarnings("unused")
public final class VpnNavigationBar {

    private static volatile Object[] targets;

    private static volatile Object navigate;

    private VpnNavigationBar() {
    }

    public static BarTabs defaultTabs() {
        return BottomTabs.DEFAULT;
    }

    public static void showTabs(boolean showCountries, boolean showGateways, Object selected, Set<?> dots,
            Object navigate) {
        if (!FloatingNavigationBar.isEnabled()) {
            return;
        }
        VpnNavigationBar.navigate = navigate;
        Set<VpnTab> dotTabs = EnumSet.noneOf(VpnTab.class);
        for (Object dot : dots) {
            VpnTab tab = tabOf(dot);
            if (tab != null) {
                dotTabs.add(tab);
            }
        }
        FloatingNavigationBar.show(BottomTabs.of(showCountries, showGateways, tabOf(selected), dotTabs));
    }

    static void navigate(VpnTab tab) {
        Object handler = navigate;
        if (handler != null) {
            invokeNavigate(handler, hostTargets()[tab.ordinal()]);
        }
    }

    private static VpnTab tabOf(Object target) {
        Object[] hostTargets = hostTargets();
        for (int index = 0; index < hostTargets.length; index++) {
            if (hostTargets[index] == target) {
                return VpnTab.values()[index];
            }
        }
        return null;
    }

    private static Object[] hostTargets() {
        Object[] cached = targets;
        if (cached == null) {
            cached = targets();
            targets = cached;
        }
        return cached;
    }

    private static Object[] targets() {
        return new Object[0];
    }

    private static void invokeNavigate(Object navigate, Object target) {
    }

}
