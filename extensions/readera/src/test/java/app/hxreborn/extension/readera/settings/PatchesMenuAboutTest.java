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
package app.hxreborn.extension.readera.settings;

import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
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

import org.junit.After;
import app.hxreborn.extension.readera.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = { AboutInfoShadow.class, PatchesMenuAboutTest.FootnotesThemeAndNagsApplied.class,
        PatchesMenuAboutTest.OwnedIcons.class })
public final class PatchesMenuAboutTest {

    private static final String FOOTNOTES_TITLE = "Read footnotes aloud";

    private static final String APP_THEME_TITLE = "App theme";

    private static final String NAGS_TITLE = "Remove nags";

    private static final String APPLIED_PATCHES = FOOTNOTES_TITLE + "\tReads each footnote.\n" + APP_THEME_TITLE
            + "\tTurns menus black.\n" + NAGS_TITLE + "\tRemoves pop-ups.";

    @Test
    @Config(shadows = AboutRowsShadow.class)
    public void filledStubReplacesTheOldSectionsWithOneAboutRow() {
        AboutAssertions.assertAboutRowReplacesOldSections(ViewTexts.texts(activity()));
    }

    @After
    public void resetSettings() {
        PatchSettings.resetToDefaults();
    }

    @Test
    public void appliedNamesIncludePatchesWithoutARow() {
        PatchesSettingsActivity activity = activity();

        Assert.assertTrue(activity.appliedPatchNames().contains(FOOTNOTES_TITLE));
        Assert.assertTrue(activity.appliedPatchNames().contains(NAGS_TITLE));
    }

    @Test
    public void switchStateFollowsThePatchSwitch() {
        PatchesSettingsActivity activity = activity();

        PatchSettings.setNativeEnabled(PatchSettings.FOOTNOTES, false);
        Assert.assertEquals(SwitchState.OFF, AboutAssertions.switchState(activity, FOOTNOTES_TITLE));

        PatchSettings.setNativeEnabled(PatchSettings.FOOTNOTES, true);
        Assert.assertEquals(SwitchState.ON, AboutAssertions.switchState(activity, FOOTNOTES_TITLE));
        Assert.assertEquals(SwitchState.NONE, AboutAssertions.switchState(activity, NAGS_TITLE));
    }

    @Test
    public void switchStateShowsTheStockThemeAsOff() {
        Assert.assertEquals(SwitchState.OFF, AboutAssertions.switchState(activity(), APP_THEME_TITLE));
    }

    @SuppressWarnings("resource")
    private static PatchesSettingsActivity activity() {
        return Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
    }

    @Implements(value = PatchSettings.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class FootnotesThemeAndNagsApplied {

        @Implementation
        protected static String appliedPatches() {
            return APPLIED_PATCHES;
        }

    }

    @Implements(value = SettingsStyle.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class OwnedIcons {

        @Implementation
        protected Drawable ownedDrawable(String name) {
            return new ColorDrawable();
        }

        @Implementation
        protected Drawable hostIcon(String name, int tint) {
            return new ColorDrawable(tint);
        }

    }

}
