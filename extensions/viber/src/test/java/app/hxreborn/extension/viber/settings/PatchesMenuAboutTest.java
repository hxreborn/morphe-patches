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
package app.hxreborn.extension.viber.settings;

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
import app.hxreborn.extension.viber.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = { AboutInfoShadow.class,
        PatchesSettingsActivityTest.HostIcons.class, PatchesMenuAboutTest.AdsAndSignatureApplied.class })
public final class PatchesMenuAboutTest {

    private static final String ADS_TITLE = "Hide ads";

    private static final String SIGNATURE_TITLE = "Spoof signature";

    private static final String SIGNATURE_KEY = "spoofSignature";

    @Test
    @Config(shadows = AboutRowsShadow.class)
    public void filledStubReplacesTheOldSectionsWithOneAboutRow() {
        AboutAssertions.assertAboutRowReplacesOldSections(ViewTexts.texts(activity()));
    }

    @Test
    public void appliedNamesIncludePatchesWithoutASwitch() {
        PatchesSettingsActivity activity = activity();

        Assert.assertTrue(activity.appliedPatchNames().contains(ADS_TITLE));
        Assert.assertTrue(activity.appliedPatchNames().contains(SIGNATURE_TITLE));
    }

    @Test
    public void switchStateFollowsThePatchSwitch() {
        PatchesSettingsActivity activity = activity();

        PatchSettings.setEnabled(PatchSetting.HIDE_ADS.id, false);
        Assert.assertEquals(SwitchState.OFF, AboutAssertions.switchState(activity, ADS_TITLE));

        PatchSettings.setEnabled(PatchSetting.HIDE_ADS.id, true);
        Assert.assertEquals(SwitchState.ON, AboutAssertions.switchState(activity, ADS_TITLE));
        Assert.assertEquals(SwitchState.NONE, AboutAssertions.switchState(activity, SIGNATURE_TITLE));
    }

    @SuppressWarnings("resource")
    private static PatchesSettingsActivity activity() {
        return Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class AdsAndSignatureApplied {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "hideAds".equals(key) ? (description ? "Removes ads from the feed." : ADS_TITLE)
                    : ((!description && SIGNATURE_KEY.equals(key)) ? SIGNATURE_TITLE : null);
        }

    }

}
