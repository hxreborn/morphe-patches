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

import java.util.List;

import android.content.Context;
import android.graphics.drawable.Drawable;

import app.hxreborn.extension.proton.floatingbar.BarTabs;

final class PassTabs implements BarTabs {

    private static final List<PassTab> WITHOUT_EXPLORE = List.of(PassTab.HOME, PassTab.ITEM_CREATE,
            PassTab.SECURITY_CENTER, PassTab.PROFILE);

    private static final List<PassTab> WITH_EXPLORE = List.of(PassTab.HOME, PassTab.SECURITY_CENTER,
            PassTab.ITEM_CREATE, PassTab.EXPLORE, PassTab.PROFILE);

    static final PassTabs DEFAULT = new PassTabs(WITHOUT_EXPLORE, PassTab.HOME, 0, false, false);

    private final List<PassTab> tabs;

    private final PassTab selected;

    private final int securityIcon;

    private final boolean securityBadge;

    private final boolean paidProfile;

    private PassTabs(List<PassTab> tabs, PassTab selected, int securityIcon, boolean securityBadge,
            boolean paidProfile) {
        this.tabs = tabs;
        this.selected = selected;
        this.securityIcon = securityIcon;
        this.securityBadge = securityBadge;
        this.paidProfile = paidProfile;
    }

    PassTabs show(boolean showExplore, PassTab selected) {
        return new PassTabs(showExplore ? WITH_EXPLORE : WITHOUT_EXPLORE, (selected != null) ? selected : this.selected,
                this.securityIcon, this.securityBadge, this.paidProfile);
    }

    PassTabs select(PassTab tab) {
        return new PassTabs(this.tabs, tab, this.securityIcon, this.securityBadge, this.paidProfile);
    }

    PassTabs withSecurityIcon(int icon, boolean badge) {
        return new PassTabs(this.tabs, this.selected, icon, badge, this.paidProfile);
    }

    PassTabs withPaidProfile(boolean paid) {
        return new PassTabs(this.tabs, this.selected, this.securityIcon, this.securityBadge, paid);
    }

    List<PassTab> tabs() {
        return this.tabs;
    }

    @Override
    public int count() {
        return this.tabs.size();
    }

    @Override
    public int selectedIndex() {
        return (this.selected != null) ? this.tabs.indexOf(this.selected) : -1;
    }

    @Override
    public boolean hasSameTabs(BarTabs other) {
        return other instanceof PassTabs that && this.tabs.equals(that.tabs) && this.securityIcon == that.securityIcon
                && this.securityBadge == that.securityBadge && this.paidProfile == that.paidProfile;
    }

    @Override
    public Drawable icon(Context context, int index, boolean selected, int color) {
        return PassTabIcons.icon(context, this, this.tabs.get(index), color);
    }

    @Override
    public String label(Context context, int index) {
        return PassTabIcons.label(context, this.tabs.get(index));
    }

    @Override
    public boolean hasDot(int index) {
        return false;
    }

    @Override
    public boolean opensPage(int index) {
        return this.tabs.get(index) != PassTab.ITEM_CREATE;
    }

    @Override
    public PassTabs select(int index) {
        return select(this.tabs.get(index));
    }

    @Override
    public void open(int index) {
        PassNavigationBar.select(this.tabs.get(index));
    }

    boolean isSelected(PassTab tab) {
        return tab == this.selected;
    }

    int securityIcon() {
        return this.securityIcon;
    }

    boolean hasSecurityBadge() {
        return this.securityBadge;
    }

    boolean hasPaidProfile() {
        return this.paidProfile;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof PassTabs that && hasSameTabs(that) && this.selected == that.selected;
    }

    @Override
    public int hashCode() {
        int hash = this.tabs.hashCode();
        hash = 31 * hash + ((this.selected != null) ? this.selected.hashCode() : 0);
        hash = 31 * hash + this.securityIcon;
        hash = 31 * hash + Boolean.hashCode(this.securityBadge);
        return 31 * hash + Boolean.hashCode(this.paidProfile);
    }

}
