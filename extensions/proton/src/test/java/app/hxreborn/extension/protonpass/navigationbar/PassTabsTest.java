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

import org.junit.Assert;
import org.junit.Test;

public class PassTabsTest {

    private static final int SHIELD_ICON = 0x7f080001;

    private static final int WARNING_ICON = 0x7f080002;

    @Test
    public void hiddenExploreOrdersAddItemBeforeSecurityCenter() {
        PassTabs tabs = PassTabs.DEFAULT.show(false, PassTab.HOME);

        Assert.assertEquals(List.of(PassTab.HOME, PassTab.ITEM_CREATE, PassTab.SECURITY_CENTER, PassTab.PROFILE),
                tabs.tabs());
    }

    @Test
    public void shownExploreOrdersSecurityCenterBeforeAddItem() {
        PassTabs tabs = PassTabs.DEFAULT.show(true, PassTab.HOME);

        Assert.assertEquals(
                List.of(PassTab.HOME, PassTab.SECURITY_CENTER, PassTab.ITEM_CREATE, PassTab.EXPLORE, PassTab.PROFILE),
                tabs.tabs());
    }

    @Test
    public void selectionFindsItsPositionInTheShownOrder() {
        Assert.assertEquals(2, PassTabs.DEFAULT.show(true, PassTab.ITEM_CREATE).selectedIndex());
        Assert.assertEquals(1, PassTabs.DEFAULT.show(false, PassTab.ITEM_CREATE).selectedIndex());
    }

    @Test
    public void unknownSelectionKeepsTheSelectedTab() {
        PassTabs profile = PassTabs.DEFAULT.show(true, PassTab.PROFILE);

        PassTabs tabs = profile.show(true, null);

        Assert.assertTrue(tabs.isSelected(PassTab.PROFILE));
        Assert.assertEquals(profile, tabs);
    }

    @Test
    public void exploreSelectionWithExploreHiddenSelectsNoTab() {
        Assert.assertEquals(-1, PassTabs.DEFAULT.show(false, PassTab.EXPLORE).selectedIndex());
    }

    @Test
    public void newSecurityIconClearsTheBadge() {
        PassTabs badged = PassTabs.DEFAULT.withSecurityIcon(WARNING_ICON, true);

        PassTabs tabs = badged.withSecurityIcon(SHIELD_ICON, false);

        Assert.assertEquals(SHIELD_ICON, tabs.securityIcon());
        Assert.assertFalse(tabs.hasSecurityBadge());
    }

    @Test
    public void showingTabsKeepsRecordedIcons() {
        PassTabs recorded = PassTabs.DEFAULT.withSecurityIcon(WARNING_ICON, true).withPaidProfile(true);

        PassTabs tabs = recorded.show(true, PassTab.PROFILE);

        Assert.assertEquals(WARNING_ICON, tabs.securityIcon());
        Assert.assertTrue(tabs.hasSecurityBadge());
        Assert.assertTrue(tabs.hasPaidProfile());
        Assert.assertTrue(tabs.isSelected(PassTab.PROFILE));
    }

    @Test
    public void equalStateComparesEqual() {
        PassTabs first = PassTabs.DEFAULT.show(true, PassTab.HOME).withSecurityIcon(SHIELD_ICON, false);
        PassTabs second = PassTabs.DEFAULT.show(true, PassTab.HOME).withSecurityIcon(SHIELD_ICON, false);

        Assert.assertEquals(first, second);
        Assert.assertEquals(first.hashCode(), second.hashCode());
        Assert.assertNotEquals(first, second.select(PassTab.PROFILE));
    }

    @Test
    public void itemCreateOpensNoPage() {
        PassTabs tabs = PassTabs.DEFAULT;
        Assert.assertFalse(tabs.opensPage(tabs.tabs().indexOf(PassTab.ITEM_CREATE)));
        Assert.assertTrue(tabs.opensPage(tabs.tabs().indexOf(PassTab.PROFILE)));
    }

}
