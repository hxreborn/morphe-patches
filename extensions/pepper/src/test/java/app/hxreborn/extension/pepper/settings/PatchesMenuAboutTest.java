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
package app.hxreborn.extension.pepper.settings;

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

import app.hxreborn.extension.pepper.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, shadows = { AboutInfoShadow.class, PatchesMenuAboutTest.AmoledAndAccentApplied.class,
        PatchesMenuAboutTest.HostColors.class })
public final class PatchesMenuAboutTest {

    private static final String AMOLED_PATCH = "AMOLED dark theme";

    private static final String ACCENT_PATCH = "Material You accent";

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
        Assert.assertTrue(this.menu.appliedPatchNames().contains(AMOLED_PATCH));
        Assert.assertTrue(this.menu.appliedPatchNames().contains(ACCENT_PATCH));
    }

    @Test
    public void switchStateFollowsTheAccentSetting() {
        this.menu.createContent();

        PatchSettings.setMaterialYou(this.activity, true);
        Assert.assertEquals(SwitchState.ON, AboutAssertions.switchState(this.menu, ACCENT_PATCH));

        PatchSettings.setMaterialYou(this.activity, false);
        Assert.assertEquals(SwitchState.OFF, AboutAssertions.switchState(this.menu, ACCENT_PATCH));
        Assert.assertEquals(SwitchState.NONE, AboutAssertions.switchState(this.menu, AMOLED_PATCH));
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class AmoledAndAccentApplied {

        @Implementation
        protected static String metadata(String key, boolean description) {
            if ("amoledDarkTheme".equals(key)) {
                return description ? "Turns dark surfaces black." : AMOLED_PATCH;
            }
            if (AppliedPatches.MATERIAL_YOU_ACCENT.equals(key)) {
                return description ? "Uses the system palette." : ACCENT_PATCH;
            }
            return null;
        }

    }

    @Implements(value = PatchesSettingsStyle.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class HostColors {

        @Implementation
        protected static int pageColorId() {
            return android.R.color.white;
        }

        @Implementation
        protected static int cardColorId() {
            return android.R.color.white;
        }

        @Implementation
        protected static int dividerColorId() {
            return android.R.color.darker_gray;
        }

        @Implementation
        protected static int textColorId() {
            return android.R.color.black;
        }

        @Implementation
        protected static int summaryColorId() {
            return android.R.color.darker_gray;
        }

        @Implementation
        protected static int accentColorId() {
            return android.R.color.holo_blue_dark;
        }

    }

}
