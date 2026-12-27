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
package app.hxreborn.extension.ultimea.settings;

import java.util.List;

import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;
import app.hxreborn.extension.ultimea.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = { AboutInfoShadow.class, PatchesMenuAboutTest.PopupsAndTrackingApplied.class })
public final class PatchesMenuAboutTest {

    private static final String POPUPS_TITLE = "Remove popups";

    private static final String TRACKING_TITLE = "Disable tracking";

    private static final String TRACKING_KEY = "disableTracking";

    @Test
    @Config(shadows = AboutRowsShadow.class)
    public void filledStubReplacesTheOldSectionsWithOneAboutRow() {
        AboutAssertions.assertAboutRowReplacesOldSections(ViewTexts.texts(activity()));
    }

    @Test
    public void listsOnlyTheAppliedSwitchUnderItsSection() {
        List<String> texts = ViewTexts.texts(activity());

        Assert.assertTrue(texts.indexOf("App") >= 0 && texts.indexOf("App") < texts.indexOf(POPUPS_TITLE));
        Assert.assertFalse(texts.contains(TRACKING_TITLE));
    }

    @Test
    public void appliedNamesIncludePatchesWithoutASwitch() {
        PatchesSettingsActivity activity = activity();

        Assert.assertTrue(activity.appliedPatchNames().contains(POPUPS_TITLE));
        Assert.assertTrue(activity.appliedPatchNames().contains(TRACKING_TITLE));
    }

    @Test
    public void switchStateFollowsThePatchSwitch() {
        PatchesSettingsActivity activity = activity();

        PatchSettings.setEnabled(PatchSettings.REMOVE_POPUPS, false);
        Assert.assertEquals(SwitchState.OFF, AboutAssertions.switchState(activity, POPUPS_TITLE));

        PatchSettings.setEnabled(PatchSettings.REMOVE_POPUPS, true);
        Assert.assertEquals(SwitchState.ON, AboutAssertions.switchState(activity, POPUPS_TITLE));
        Assert.assertEquals(SwitchState.NONE, AboutAssertions.switchState(activity, TRACKING_TITLE));
    }

    @SuppressWarnings("resource")
    private static PatchesSettingsActivity activity() {
        return Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class PopupsAndTrackingApplied {

        @Implementation
        protected static String metadata(String key, boolean description) {
            if (AppliedPatches.REMOVE_POPUPS.equals(key)) {
                return POPUPS_TITLE;
            }
            return TRACKING_KEY.equals(key) ? TRACKING_TITLE : null;
        }

    }

}
