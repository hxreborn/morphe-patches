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
package app.hxreborn.extension.tradingview.settings;

import android.app.Activity;
import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;
import app.hxreborn.extension.tradingview.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, shadows = { AboutInfoShadow.class, PatchesMenuAboutTest.CommunityMenuRowsAndAdsApplied.class,
        PatchesMenuAboutTest.ThemeAttributes.class })
public final class PatchesMenuAboutTest {

    private static final String COMMUNITY_PATCH = "Hide Community tab";

    private static final String MENU_ROWS_PATCH = "Hide menu rows";

    private static final String ADS_PATCH = "Hide ads";

    private final Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

    private final PatchesSettingsDialog menu = new PatchesSettingsDialog(this.activity);

    @After
    public void resetSettings() {
        PatchSettings.resetToDefaults(this.activity);
    }

    @Test
    @Config(shadows = AboutRowsShadow.class)
    public void filledStubReplacesTheOldSectionsWithOneAboutRow() {
        AboutAssertions.assertAboutRowReplacesOldSections(ViewTexts.texts(this.menu.createContent()));
    }

    @Test
    public void appliedNamesIncludePatchesWithoutASwitch() {
        Assert.assertTrue(this.menu.appliedPatchNames().contains(ADS_PATCH));
        Assert.assertTrue(this.menu.appliedPatchNames().contains(COMMUNITY_PATCH));
    }

    @Test
    public void switchStateFollowsThePatchSwitch() {
        this.menu.createContent();

        PatchSettings.setEnabled(this.activity, PatchSettings.HIDE_COMMUNITY_TAB, false);
        Assert.assertEquals(SwitchState.OFF, AboutAssertions.switchState(this.menu, COMMUNITY_PATCH));

        PatchSettings.setEnabled(this.activity, PatchSettings.HIDE_COMMUNITY_TAB, true);
        Assert.assertEquals(SwitchState.ON, AboutAssertions.switchState(this.menu, COMMUNITY_PATCH));
        Assert.assertEquals(SwitchState.NONE, AboutAssertions.switchState(this.menu, ADS_PATCH));
    }

    @Test
    public void menuRowsPatchIsOffOnlyWithBothRowsShown() {
        PatchSettings.setEnabled(this.activity, PatchSettings.HIDE_REFER_FRIEND, false);
        PatchSettings.setEnabled(this.activity, PatchSettings.HIDE_RATE_US, false);
        this.menu.createContent();
        Assert.assertEquals(SwitchState.OFF, AboutAssertions.switchState(this.menu, MENU_ROWS_PATCH));

        PatchSettings.setEnabled(this.activity, PatchSettings.HIDE_RATE_US, true);
        this.menu.createContent();
        Assert.assertEquals(SwitchState.ON, AboutAssertions.switchState(this.menu, MENU_ROWS_PATCH));
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class CommunityMenuRowsAndAdsApplied {

        @Implementation
        protected static String metadata(String key, boolean description) {
            switch (key) {
                case AppliedPatches.HIDE_COMMUNITY_TAB:
                    return description ? "Removes the Community tab." : COMMUNITY_PATCH;
                case AppliedPatches.HIDE_MENU_ROWS:
                    return description ? "Removes menu rows." : MENU_ROWS_PATCH;
                case "hideAds":
                    return description ? "Removes ads." : ADS_PATCH;
                default:
                    return null;
            }
        }

    }

    @Implements(value = SettingsStyle.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class ThemeAttributes {

        @Implementation
        protected static int backgroundAttr() {
            return android.R.attr.colorBackground;
        }

        @Implementation
        protected static int cardAttr() {
            return android.R.attr.colorBackground;
        }

        @Implementation
        protected static int textAttr() {
            return android.R.attr.textColorPrimary;
        }

        @Implementation
        protected static int secondaryTextAttr() {
            return android.R.attr.textColorSecondary;
        }

        @Implementation
        protected static int accentAttr() {
            return android.R.attr.colorAccent;
        }

        @Implementation
        protected static int rippleAttr() {
            return android.R.attr.colorControlHighlight;
        }

    }

}
