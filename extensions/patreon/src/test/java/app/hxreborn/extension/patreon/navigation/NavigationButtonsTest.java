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
package app.hxreborn.extension.patreon.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import app.hxreborn.extension.patreon.PatchSettings;

@RunWith(RobolectricTestRunner.class)
public final class NavigationButtonsTest {

    @Before
    public void clearPreferences() {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Test
    public void preferencesFileNameIsHxPatreonPatches() {
        assertEquals("hx_patreon_patches", PatchSettings.PREFERENCES_NAME);
    }

    @Test
    public void tabsAreShownByDefault() {
        for (String tab : NavigationButtons.TABS) {
            assertFalse(tab, NavigationButtons.isHidden(tab));
        }
    }

    @Test
    public void hiddenTabIsRemovedFromList() {
        NavigationButtons.setHiddenByUser(NavigationButtons.LIBRARY, true);
        Object library = new Tab(NavigationButtons.LIBRARY);
        Object community = new Tab(NavigationButtons.COMMUNITY);

        Object[] visible = NavigationButtons.visibleTabs(new Object[] { library, null, community });

        assertEquals(1, visible.length);
        assertSame(community, visible[0]);
    }

    @Test
    public void hiddenTabWithoutMemberModePrefixIsRemovedFromList() {
        NavigationButtons.setHiddenByUser(NavigationButtons.LIBRARY, true);
        Object library = new Tab("LibraryTab");
        Object creatorHome = new Tab("CreatorModeHomeTab");

        Object[] visible = NavigationButtons.visibleTabs(new Object[] { library, creatorHome });

        assertEquals(1, visible.length);
        assertSame(creatorHome, visible[0]);
    }

    @Test
    public void hiddenFeedStartsOnLibrary() {
        NavigationButtons.setHiddenByUser(NavigationButtons.FEED, true);

        assertTrue(NavigationButtons.startsOnLibrary());
        assertFalse(NavigationButtons.startsOnCommunity());
    }

    @Test
    public void hiddenFeedAndLibraryStartOnCommunity() {
        NavigationButtons.setHiddenByUser(NavigationButtons.FEED, true);
        NavigationButtons.setHiddenByUser(NavigationButtons.LIBRARY, true);

        assertFalse(NavigationButtons.startsOnLibrary());
        assertTrue(NavigationButtons.startsOnCommunity());
    }

    @Test
    public void feedStaysWhenLibraryAndCommunityAreHidden() {
        NavigationButtons.setHiddenByUser(NavigationButtons.FEED, true);
        NavigationButtons.setHiddenByUser(NavigationButtons.LIBRARY, true);
        NavigationButtons.setHiddenByUser(NavigationButtons.COMMUNITY, true);

        assertFalse(NavigationButtons.isHidden(NavigationButtons.FEED));
        assertFalse(NavigationButtons.startsOnLibrary());
        assertFalse(NavigationButtons.startsOnCommunity());
    }

    @Test
    public void feedDescriptionSaysWhenFeedStays() {
        assertEquals("Removes Feed from the bottom bar unless Library and Community are hidden",
                NavigationButtons.withFeedException("Removes Feed from the bottom bar."));
    }

    private static final class Tab {

        private final String name;

        Tab(String name) {
            this.name = name;
        }

        @Override
        @SuppressWarnings("NullableProblems")
        public String toString() {
            return this.name;
        }

    }

}
