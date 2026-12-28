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
import static org.junit.Assert.assertFalse;

import app.morphe.extension.shared.Utils;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.duolingo.PatchSettings;
import app.hxreborn.extension.duolingo.settings.EveryPatchApplied;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@RunWith(RobolectricTestRunner.class)
public final class NavigationTabTest {

    @Before
    public void useApplicationContext() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    private static void saveEveryTab(boolean hidden) {
        for (NavigationTab tab : NavigationTab.values()) {
            tab.save(null, hidden);
        }
    }

    private static void assertEveryTabShown() {
        for (NavigationTab tab : NavigationTab.values()) {
            assertFalse(tab.name(), tab.isHidden());
            assertFalse(tab.name(), tab.isEnabled(null));
        }
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showsEveryTabWithoutStoredPreferences() {
        assertEveryTabShown();
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showsEveryTabWithoutContext() {
        // given
        saveEveryTab(true);

        // when
        Utils.setContext(null);

        // then
        assertEveryTabShown();
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showsEveryTabAfterReset() {
        // given
        saveEveryTab(true);

        // when
        PatchSettings.resetToDefaults();

        // then
        assertEveryTabShown();
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void hidesOnlyTheTabWhoseSwitchIsOn() {
        for (NavigationTab chosen : NavigationTab.values()) {
            saveEveryTab(false);

            chosen.save(null, true);

            for (NavigationTab tab : NavigationTab.values()) {
                assertEquals(chosen + " " + tab, tab == chosen, tab.isHidden());
            }
        }
    }

    @Test
    public void showsEveryTabWhenPatchIsNotApplied() {
        saveEveryTab(true);

        for (NavigationTab tab : NavigationTab.values()) {
            assertFalse(tab.name(), tab.isApplied());
            assertFalse(tab.name(), tab.isHidden());
        }
    }

    @Test
    public void appliesEverySwitchWithoutRestart() {
        for (NavigationTab tab : NavigationTab.values()) {
            assertEquals(tab.name(), RestartPolicy.LIVE, tab.restartPolicy());
        }
    }

}
