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
package app.hxreborn.extension.botim.navigation;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import app.hxreborn.extension.botim.PatchSettings;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
public final class MainTabsTest {

    private static final Object HOME = "home";

    private static final Object CALLS = "calls";

    private static final Object ALL = 4;

    @Before
    public void attachSettings() {
        PatchSettings.attach(RuntimeEnvironment.getApplication());
    }

    @After
    public void clearSettings() {
        PatchSettings.resetToDefaults(RuntimeEnvironment.getApplication());
    }

    @Test
    public void keepsTheHomeTabUntilItsSwitchIsOn() {
        assertEquals(Arrays.asList(HOME, CALLS, ALL),
                Arrays.asList(MainTabs.withoutHomeTab(tabs(), HOME).values().toArray()));
    }

    @Test
    public void removesTheHomeTabWhenItsSwitchIsOn() {
        hide(PatchSettings.HIDE_HOME_TAB);

        assertEquals(Arrays.asList(CALLS, ALL),
                Arrays.asList(MainTabs.withoutHomeTab(tabs(), HOME).values().toArray()));
    }

    @Test
    public void keepsTheAllTabUntilItsSwitchIsOn() {
        assertEquals(Arrays.asList(HOME, CALLS, ALL), Arrays.asList(MainTabs.withoutAllTab(tabs()).values().toArray()));
    }

    @Test
    public void removesTheTabAndKeepsTheOrderOfTheRest() {
        Map<Object, Object> tabs = new LinkedHashMap<>();
        tabs.put(0, HOME);
        tabs.put(1, CALLS);
        tabs.put(2, "chats");

        Map<Object, Object> visible = MainTabs.withoutTab(tabs, HOME);

        assertEquals(Arrays.asList(CALLS, "chats"), Arrays.asList(visible.values().toArray()));
    }

    @Test
    public void keepsTabsWhenTheTabIsMissing() {
        Map<Object, Object> tabs = new LinkedHashMap<>();
        tabs.put(1, CALLS);

        assertEquals(1, MainTabs.withoutTab(tabs, HOME).size());
    }

    @Test
    public void removesEveryTabOfTheTypeAndKeepsTheOrderOfTheRest() {
        Map<Object, Object> tabs = new LinkedHashMap<>();
        tabs.put("home", HOME);
        tabs.put("calls", CALLS);
        tabs.put("all", ALL);

        Map<Object, Object> visible = MainTabs.withoutTabsOfType(tabs, Integer.class);

        assertEquals(Arrays.asList(HOME, CALLS), Arrays.asList(visible.values().toArray()));
    }

    @Test
    public void keepsEveryTabWhenNoneHasTheType() {
        Map<Object, Object> tabs = new LinkedHashMap<>();
        tabs.put("home", HOME);
        tabs.put("calls", CALLS);

        assertEquals(2, MainTabs.withoutTabsOfType(tabs, Integer.class).size());
    }

    private static void hide(String key) {
        PatchSettings.setEnabled(RuntimeEnvironment.getApplication(), key, true);
    }

    private static Map<Object, Object> tabs() {
        Map<Object, Object> tabs = new LinkedHashMap<>();
        tabs.put("home", HOME);
        tabs.put("calls", CALLS);
        tabs.put("all", ALL);
        return tabs;
    }

}
