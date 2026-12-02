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
        PatchesSettingsActivityTest.HostIcons.class, PatchesMenuAboutTest.AdsAndPolishApplied.class })
public final class PatchesMenuAboutTest {

    private static final String ADS_TITLE = "Hide ads";

    private static final String POLISH_TITLE = "Hide Polish message";

    private static final String POLISH_KEY = "hidePolishMessage";

    @Test
    @Config(shadows = AboutRowsShadow.class)
    public void filledStubReplacesTheOldSectionsWithOneAboutRow() {
        AboutAssertions.assertAboutRowReplacesOldSections(ViewTexts.texts(activity()));
    }

    @Test
    public void appliedNamesIncludePatchesWithoutASwitch() {
        PatchesSettingsActivity activity = activity();

        Assert.assertTrue(activity.appliedPatchNames().contains(ADS_TITLE));
        Assert.assertTrue(activity.appliedPatchNames().contains(POLISH_TITLE));
    }

    @Test
    public void switchStateFollowsThePatchSwitch() {
        PatchesSettingsActivity activity = activity();

        PatchSettings.setEnabled(PatchSetting.HIDE_ADS.key, false);
        Assert.assertEquals(SwitchState.OFF, AboutAssertions.switchState(activity, ADS_TITLE));

        PatchSettings.setEnabled(PatchSetting.HIDE_ADS.key, true);
        Assert.assertEquals(SwitchState.ON, AboutAssertions.switchState(activity, ADS_TITLE));
        Assert.assertEquals(SwitchState.NONE, AboutAssertions.switchState(activity, POLISH_TITLE));
    }

    @SuppressWarnings("resource")
    private static PatchesSettingsActivity activity() {
        return Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class AdsAndPolishApplied {

        @Implementation
        protected static boolean hideAds() {
            return true;
        }

        @Implementation
        protected static String hideAdsName() {
            return ADS_TITLE;
        }

        @Implementation
        protected static String hideAdsDescription() {
            return "Removes ads from the feed.";
        }

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (!description && POLISH_KEY.equals(key)) ? POLISH_TITLE : null;
        }

    }

}
