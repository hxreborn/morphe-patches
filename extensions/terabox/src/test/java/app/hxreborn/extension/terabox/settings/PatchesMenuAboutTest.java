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
package app.hxreborn.extension.terabox.settings;

import java.util.List;
import java.util.Set;

import android.app.Activity;
import android.content.Context;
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
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;
import app.hxreborn.extension.terabox.PatchSettings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = { FakeHostResources.class, EveryPatchApplied.class })
@SuppressWarnings({ "resource", "DataFlowIssue" })
public final class PatchesMenuAboutTest {

    private static final String START_PAGE_PATCH = "Start page";

    private static final String NAVIGATION_BUTTONS_PATCH = "Hide navigation buttons";

    private static final String FIX_GOOGLE_LOGIN_PATCH = "Fix Google login";

    private static final String DOWNLOAD_GENERATED_FILES_PATCH = "Download generated files";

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
        PatchSettings.setEnabled(AppliedPatches.HIDE_ADS, false);

        // then
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(dialog, AppliedPatches.HIDE_ADS));
    }

    @Test
    public void startPageChoiceReportsNoSwitchState() {
        assertEquals(SwitchState.NONE, AboutAssertions.switchState(showDialog(), START_PAGE_PATCH));
    }

    @Test
    public void switchStateIsNoneForAPatchWithSeveralSwitches() {
        assertEquals(SwitchState.NONE, AboutAssertions.switchState(showDialog(), NAVIGATION_BUTTONS_PATCH));
    }

    @Test
    public void appliedPatchNamesIncludePatchesWithoutASingleSwitch() {
        Set<String> names = showDialog().appliedPatchNames();

        assertTrue(names.contains(NAVIGATION_BUTTONS_PATCH));
        assertTrue(names.contains(FIX_GOOGLE_LOGIN_PATCH));
        assertTrue(names.contains(DOWNLOAD_GENERATED_FILES_PATCH));
        assertTrue(names.contains(START_PAGE_PATCH));
        assertTrue(names.contains(AppliedPatches.HIDE_ADS));
    }

    private static PatchesSettingsDialog showDialog() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        Utils.setContext(activity.getApplication());
        PatchesSettingsDialog dialog = new PatchesSettingsDialog(activity);
        dialog.show();
        return dialog;
    }

}
