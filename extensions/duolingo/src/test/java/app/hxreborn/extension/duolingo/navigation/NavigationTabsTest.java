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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.util.Arrays;
import java.util.List;

import app.morphe.extension.shared.Utils;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.duolingo.settings.EveryPatchApplied;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = { FakeHostTabs.class, EveryPatchApplied.class })
public final class NavigationTabsTest {

    private static final List<String> SIX_TABS = Arrays.asList("LEARN", "GOALS", "LEAGUES", "FEED", "SHOP",
            "SUBSCRIPTION");

    @Before
    public void useApplicationContext() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    private static void hide(NavigationTab... tabs) {
        for (NavigationTab tab : tabs) {
            tab.save(null, true);
        }
    }

    private static void assertArranged(List<String> expected, String selectedTab, List<String> stock) {
        assertEquals(FakeHostTabs.tabsState(selectedTab, expected),
                NavigationTabs.arrange(FakeHostTabs.tabsState(selectedTab, stock)));
    }

    @Test
    public void returnsHostStateWhenEverySwitchIsOff() {
        Object stock = FakeHostTabs.tabsState("LEARN", SIX_TABS);

        assertSame(stock, NavigationTabs.arrange(stock));
    }

    @Test
    public void returnsHostStateWithoutContext() {
        // given
        hide(NavigationTab.values());
        Object stock = FakeHostTabs.tabsState("LEARN", SIX_TABS);

        // when
        Utils.setContext(null);

        // then
        assertSame(stock, NavigationTabs.arrange(stock));
    }

    @Test
    public void hidesOnlyTheChosenTab() {
        hide(NavigationTab.LEAGUES);

        assertArranged(Arrays.asList("LEARN", "GOALS", "LEAGUES/hidden", "FEED", "SHOP", "SUBSCRIPTION"), "LEARN",
                SIX_TABS);
    }

    @Test
    public void keepsLearnWhenEverySwitchIsOn() {
        hide(NavigationTab.values());

        assertArranged(Arrays.asList("LEARN", "GOALS/hidden", "LEAGUES/hidden", "FEED/hidden", "SHOP/hidden",
                "SUBSCRIPTION/hidden"), "LEARN", SIX_TABS);
    }

    @Test
    public void keepsChosenTabVisibleWhileItIsSelected() {
        hide(NavigationTab.LEAGUES, NavigationTab.SHOP);

        assertArranged(Arrays.asList("LEARN", "GOALS", "LEAGUES", "FEED", "SHOP/hidden", "SUBSCRIPTION"), "LEAGUES",
                SIX_TABS);
    }

    @Test
    public void returnsHostStateWhenTheOnlyChosenTabIsSelected() {
        hide(NavigationTab.FEED);
        Object stock = FakeHostTabs.tabsState("FEED", SIX_TABS);

        assertSame(stock, NavigationTabs.arrange(stock));
    }

    @Test
    public void keepsTabsTheHostHides() {
        hide(NavigationTab.FEED);

        assertArranged(Arrays.asList("LEARN", "GOALS", "FEED/hidden", "VIDEO_CALL/hidden"), "LEARN",
                Arrays.asList("LEARN", "GOALS", "FEED", "VIDEO_CALL/hidden"));
    }

    @Test
    public void emptiesOverflowWhenSixTabsAreLeft() {
        hide(NavigationTab.FEED);

        assertArranged(
                Arrays.asList("LEARN", "PRACTICE_HUB", "GOALS", "LEAGUES", "FEED/hidden", "SHOP", "SUBSCRIPTION"),
                "LEARN", Arrays.asList("LEARN", "PRACTICE_HUB", "GOALS", "LEAGUES", "FEED", "SHOP/overflow",
                        "SUBSCRIPTION/overflow"));
    }

    @Test
    public void keepsFiveTabsBesideOverflowWhenSevenAreLeft() {
        hide(NavigationTab.LEAGUES);

        assertArranged(
                Arrays.asList("LEARN", "PRACTICE_HUB", "GOALS", "LEAGUES/hidden", "FEED", "ALPHABETS", "SHOP/overflow",
                        "SUBSCRIPTION/overflow"),
                "LEARN", Arrays.asList("LEARN", "PRACTICE_HUB", "GOALS", "LEAGUES", "FEED", "ALPHABETS/overflow",
                        "SHOP/overflow", "SUBSCRIPTION/overflow"));
    }

}
