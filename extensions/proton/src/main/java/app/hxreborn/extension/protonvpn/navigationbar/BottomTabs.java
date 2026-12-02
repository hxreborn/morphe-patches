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

import android.content.Context;
import android.graphics.drawable.Drawable;

import app.hxreborn.extension.proton.floatingbar.BarTabs;

final class BottomTabs implements BarTabs {

    static final BottomTabs DEFAULT = of(true, false, VpnTab.HOME, EnumSet.noneOf(VpnTab.class));

    private static final int RESOURCES_PER_TAB = 3;

    private static final int SELECTED_ICON_OFFSET = 1;

    private static final int LABEL_OFFSET = 2;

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

    @Override
    public int count() {
        return this.tabs.size();
    }

    @Override
    public int selectedIndex() {
        return this.tabs.indexOf(this.selected);
    }

    @Override
    public boolean hasSameTabs(BarTabs other) {
        return other instanceof BottomTabs shown && this.tabs.equals(shown.tabs);
    }

    @Override
    public Drawable icon(Context context, int index, boolean selected, int color) {
        Drawable drawable = context.getDrawable(resource(index, selected ? SELECTED_ICON_OFFSET : 0));
        if (drawable == null) {
            return null;
        }
        Drawable tinted = drawable.mutate();
        tinted.setTint(color);
        return tinted;
    }

    @Override
    public String label(Context context, int index) {
        return context.getString(resource(index, LABEL_OFFSET));
    }

    @Override
    public boolean hasDot(int index) {
        return this.dots.contains(this.tabs.get(index));
    }

    @Override
    public boolean opensPage(int index) {
        return true;
    }

    @Override
    public BarTabs select(int index) {
        return new BottomTabs(this.tabs, this.tabs.get(index), this.dots);
    }

    @Override
    public void open(int index) {
        VpnNavigationBar.navigate(this.tabs.get(index));
    }

    private int resource(int index, int offset) {
        return resourceIds()[this.tabs.get(index).ordinal() * RESOURCES_PER_TAB + offset];
    }

    private static int[] resourceIds() {
        return new int[0];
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
