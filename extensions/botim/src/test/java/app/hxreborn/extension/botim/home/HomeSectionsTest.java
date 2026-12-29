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
package app.hxreborn.extension.botim.home;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import app.hxreborn.extension.botim.PatchSettings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public final class HomeSectionsTest {

    @Before
    public void attachSettings() {
        PatchSettings.attach(RuntimeEnvironment.getApplication());
    }

    @After
    public void clearSettings() {
        PatchSettings.resetToDefaults(RuntimeEnvironment.getApplication());
    }

    @Test
    public void keepsServicesAndDiscoverWhenTheSwitchIsOff() {
        turnOff();
        List<Object> items = Arrays.asList(item("services.root"), item("discover.root"));

        assertSame(items, HomeSections.withoutServicesAndDiscover(items));
    }

    @Test
    public void hidesTheSearchBarByDefault() {
        assertFalse(HomeSections.showsSearchBar(true));
    }

    @Test
    public void leavesTheSearchBarToTheHostWhenTheSwitchIsOff() {
        turnOff();

        assertTrue(HomeSections.showsSearchBar(true));
        assertFalse(HomeSections.showsSearchBar(false));
    }

    @Test
    public void removesServicesAndDiscoverItems() {
        Map<String, Object> topBar = item("host.home.top_bar");
        Map<String, Object> todo = item("host.todo.list");
        List<Object> items = Arrays.asList(topBar, item("services.root"), todo, item("discover.root"));

        assertEquals(Arrays.asList(topBar, todo), HomeSections.withoutServicesAndDiscover(items));
    }

    @Test
    public void removesServicesAndDiscoverSlots() {
        Map<String, Object> topBar = item("slot.botim.home.top_bar");
        Map<String, Object> todo = item("slot.botim.home.todo");
        List<Object> items = Arrays.asList(topBar, item("slot.botim.home.services"), todo,
                item("slot.botim.home.discover"));

        assertEquals(Arrays.asList(topBar, todo), HomeSections.withoutServicesAndDiscover(items));
    }

    @Test
    public void keepsItemsThatAreNotMaps() {
        List<Object> items = Arrays.asList("services.root", 1);

        assertEquals(items, HomeSections.withoutServicesAndDiscover(items));
    }

    @Test
    public void keepsItemsWithoutId() {
        List<Object> items = Collections.singletonList(new HashMap<String, Object>());

        assertEquals(items, HomeSections.withoutServicesAndDiscover(items));
    }

    private static void turnOff() {
        PatchSettings.setEnabled(RuntimeEnvironment.getApplication(), PatchSettings.REMOVE_HOME_SECTIONS, false);
    }

    private static Map<String, Object> item(String id) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", id);
        return item;
    }

}
