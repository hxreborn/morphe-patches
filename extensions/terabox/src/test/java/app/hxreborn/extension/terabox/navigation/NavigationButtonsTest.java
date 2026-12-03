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
package app.hxreborn.extension.terabox.navigation;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import app.hxreborn.extension.terabox.PatchSettings;
import app.hxreborn.extension.terabox.settings.EveryPatchApplied;
import app.morphe.extension.shared.Utils;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 })
public final class NavigationButtonsTest {

    private static final String HOME_TAB = "TAB_HOME_CARD";

    private static final String FILES_TAB = "TAB_FILE";

    private static final String SHARE_TAB = "TAB_SHARE";

    @Before
    public void setContext() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    @After
    public void clearPreferences() {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Test
    public void showsEveryTabWithoutPatch() {
        NavigationTab.HOME.setHidden(true);

        Assert.assertFalse(NavigationButtons.isHomeTabHidden());
        Assert.assertTrue(NavigationButtons.showTeraAiTab(true));
        Assert.assertTrue(NavigationButtons.showDiscoverTab(true));
        Assert.assertEquals(HOME_TAB, NavigationButtons.availableTab(HOME_TAB));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showsEveryTabWhenNoneChosen() {
        Assert.assertFalse(NavigationButtons.isHomeTabHidden());
        Assert.assertTrue(NavigationButtons.showTeraAiTab(true));
        Assert.assertTrue(NavigationButtons.showDiscoverTab(true));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void hidesChosenTabs() {
        NavigationTab.TERA_AI.setHidden(true);
        NavigationTab.DISCOVER.setHidden(true);

        Assert.assertFalse(NavigationButtons.showTeraAiTab(true));
        Assert.assertFalse(NavigationButtons.showDiscoverTab(true));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsTabsTheHostHides() {
        Assert.assertFalse(NavigationButtons.showTeraAiTab(false));
        Assert.assertFalse(NavigationButtons.showDiscoverTab(false));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void opensFilesInsteadOfHiddenHome() {
        NavigationTab.HOME.setHidden(true);

        Assert.assertEquals(FILES_TAB, NavigationButtons.availableTab(HOME_TAB));
        Assert.assertEquals(SHARE_TAB, NavigationButtons.availableTab(SHARE_TAB));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsHomeWhenShown() {
        Assert.assertEquals(HOME_TAB, NavigationButtons.availableTab(HOME_TAB));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void leavesTabBarAloneWhenHomeIsShown() {
        FrameLayout tabBar = new FrameLayout(RuntimeEnvironment.getApplication());
        View child = new View(RuntimeEnvironment.getApplication());
        tabBar.addView(child);

        NavigationButtons.arrangeTabBar(tabBar);
        NavigationButtons.arrangeTabBar(null);

        Assert.assertEquals(View.VISIBLE, child.getVisibility());
    }

}
