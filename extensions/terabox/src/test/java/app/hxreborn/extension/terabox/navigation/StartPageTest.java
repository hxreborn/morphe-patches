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
public final class StartPageTest {

    private static final String HOME_TAB = "TAB_HOME_CARD";

    private static final String FILES_TAB = "TAB_FILE";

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
    public void keepsDefaultTabWithoutPatch() {
        StartPage.save(StartPage.FILES);

        Assert.assertEquals(HOME_TAB, StartPage.startTab(HOME_TAB));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void opensHomeByDefault() {
        Assert.assertEquals(StartPage.HOME, StartPage.saved());
        Assert.assertEquals(HOME_TAB, StartPage.startTab(HOME_TAB));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void opensFilesWhenChosen() {
        StartPage.save(StartPage.FILES);

        Assert.assertEquals(FILES_TAB, StartPage.startTab(HOME_TAB));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void fallsBackToHomeForUnknownSavedValue() {
        PatchSettings.setString(StartPage.KEY, "MINE");

        Assert.assertEquals(StartPage.HOME, StartPage.saved());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void resetRestoresHome() {
        StartPage.save(StartPage.FILES);

        PatchSettings.resetToDefaults();

        Assert.assertEquals(StartPage.HOME, StartPage.saved());
    }

}
