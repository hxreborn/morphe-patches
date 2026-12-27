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
package app.hxreborn.extension.duolingo.settings;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.app.Activity;
import app.morphe.extension.shared.Utils;
import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.duolingo.PatchSettings;
import app.hxreborn.extension.duolingo.navigation.NavigationTab;
import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = { FakeHostResources.class, EveryPatchApplied.class })
@SuppressWarnings({ "resource", "DataFlowIssue" })
public final class PatchesMenuAboutTest {

    private static final String NAVIGATION_BUTTONS_PATCH = "Hide navigation buttons";

    private static final String AMOLED_PATCH = "AMOLED dark theme";

    @After
    public void restoreDefaults() {
        PatchSettings.resetToDefaults();
    }

    @Test
    @Config(shadows = { AboutRowsShadow.class, AboutInfoShadow.class })
    public void aboutRowReplacesTheOldSections() {
        // given
        showDialog();

        // when
        List<String> texts = ViewTexts.latestDialogTexts();

        // then
        AboutAssertions.assertAboutRowReplacesOldSections(texts);
    }

    @Test
    public void switchStateFollowsAPatchSwitchByItsPatchName() {
        // given
        PatchesSettingsDialog dialog = showDialog();

        // when
        PatchSettings.setEnabled(AppliedPatches.UNLOCK_PREMIUM, false);

        // then
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(dialog, AppliedPatches.name("unlockPremium")));
    }

    @Test
    public void trackingPatchReportsItsSwitchState() {
        // given
        PatchesSettingsDialog dialog = showDialog();
        String trackingPatch = AppliedPatches.name("disableTracking");
        assertEquals(SwitchState.ON, AboutAssertions.switchState(dialog, trackingPatch));

        // when
        PatchSettings.setEnabled(AppliedPatches.DISABLE_TRACKING, false);

        // then
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(dialog, trackingPatch));
    }

    @Test
    public void alwaysOnPatchReportsOn() {
        PatchesSettingsDialog dialog = showDialog();

        assertEquals(SwitchState.ON, AboutAssertions.switchState(dialog, AMOLED_PATCH));
    }

    @Test
    public void appliedPatchNamesListEveryPatchAndNavigationSwitch() {
        // given
        Set<String> expected = new HashSet<>();
        expected.add(NAVIGATION_BUTTONS_PATCH);
        expected.add(AMOLED_PATCH);
        for (PatchSetting setting : PatchSetting.values()) {
            expected.add(setting.patchName());
        }
        for (NavigationTab tab : NavigationTab.values()) {
            expected.add(tab.patchName());
        }

        // when
        Set<String> names = showDialog().appliedPatchNames();

        // then
        assertEquals(expected, names);
    }

    private static PatchesSettingsDialog showDialog() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        Utils.setContext(activity.getApplication());
        PatchesSettingsDialog dialog = new PatchesSettingsDialog(activity);
        dialog.show();
        return dialog;
    }

}
