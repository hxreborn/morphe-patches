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

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

final class BottomTabs {

    static final BottomTabs DEFAULT = of(true, false, VpnTab.HOME, EnumSet.noneOf(VpnTab.class));

    private final List<VpnTab> tabs;

    private final VpnTab selected;

    private final Set<VpnTab> dots;

    private BottomTabs(List<VpnTab> tabs, VpnTab selected, Set<VpnTab> dots) {
        this.tabs = tabs;
        this.selected = selected;
        this.dots = dots;
    }

    static BottomTabs of(boolean showCountries, boolean showGateways, VpnTab selected, Set<VpnTab> dots) {
        List<VpnTab> tabs = new ArrayList<>();
        for (VpnTab tab : VpnTab.values()) {
            if ((tab != VpnTab.COUNTRIES || showCountries) && (tab != VpnTab.GATEWAYS || showGateways)) {
                tabs.add(tab);
            }
        }
        Set<VpnTab> shownDots = EnumSet.noneOf(VpnTab.class);
        shownDots.addAll(dots);
        return new BottomTabs(Collections.unmodifiableList(tabs), selected, Collections.unmodifiableSet(shownDots));
    }

    List<VpnTab> tabs() {
        return this.tabs;
    }

    int selectedIndex() {
        return this.tabs.indexOf(this.selected);
    }

    boolean isSelected(VpnTab tab) {
        return tab == this.selected;
    }

    boolean hasDot(VpnTab tab) {
        return this.dots.contains(tab);
    }

    BottomTabs select(VpnTab tab) {
        return new BottomTabs(this.tabs, tab, this.dots);
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof BottomTabs shown)) {
            return false;
        }
        return this.tabs.equals(shown.tabs) && this.selected == shown.selected && this.dots.equals(shown.dots);
    }

    @Override
    public int hashCode() {
        int hash = this.tabs.hashCode();
        hash = 31 * hash + ((this.selected != null) ? this.selected.hashCode() : 0);
        return 31 * hash + this.dots.hashCode();
    }

}
