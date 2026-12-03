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
package app.hxreborn.extension.liftoff.settings;

import java.util.List;
import java.util.Set;

import android.app.Activity;
import android.content.Context;
import android.widget.TextView;
import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.liftoff.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = EveryPatchApplied.class)
@SuppressWarnings({ "resource", "DataFlowIssue" })
public final class PatchesMenuAboutTest {

    @Before
    public void attachContext() {
        PatchContext.attach(RuntimeEnvironment.getApplication());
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
        PatchSettings.setEnabled(AppliedPatches.UNLOCK_CUSTOMIZATIONS, false);

        // then
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(dialog, AppliedPatches.unlockCustomizationsName()));
    }

    @Test
    public void appliedPatchNamesListEveryPatchSwitch() {
        assertEquals(Set.of(AppliedPatches.UNLOCK_PREMIUM, AppliedPatches.UNLOCK_CUSTOMIZATIONS),
                showDialog().appliedPatchNames());
    }

    private static PatchesSettingsDialog showDialog() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        PatchesSettingsDialog dialog = new PatchesSettingsDialog(activity, new TextView(activity));
        dialog.show();
        return dialog;
    }

}
