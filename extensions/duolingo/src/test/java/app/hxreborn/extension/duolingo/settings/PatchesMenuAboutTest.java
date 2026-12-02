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
package app.hxreborn.extension.duolingo.settings;

import java.util.List;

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
import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = { FakeHostResources.class, EveryPatchApplied.class })
@SuppressWarnings({ "resource", "DataFlowIssue" })
public final class PatchesMenuAboutTest {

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
        PatchSettings.setEnabled(AppliedPatches.AMOLED_DARK_THEME, false);

        // then
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(dialog, AppliedPatches.amoledDarkThemeName()));
    }

    @Test
    public void appliedPatchNamesListEveryPatchSwitch() {
        assertEquals(5, showDialog().appliedPatchNames().size());
    }

    private static PatchesSettingsDialog showDialog() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        Utils.setContext(activity.getApplication());
        PatchesSettingsDialog dialog = new PatchesSettingsDialog(activity);
        dialog.show();
        return dialog;
    }

}
