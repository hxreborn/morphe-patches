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
package app.hxreborn.extension.readera.settings;

import static org.robolectric.Shadows.shadowOf;

import java.time.Duration;
import java.util.List;

import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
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
    public void resumingKeepsTheOpenPage() {
        ActivityController<PatchesSettingsActivity> controller = Robolectric
            .buildActivity(PatchesSettingsActivity.class)
            .setup();
        PatchesSettingsActivity activity = controller.get();
        View page = new View(activity);
        activity.openPage(page);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1));

        controller.pause().resume();

        ViewGroup content = activity.findViewById(android.R.id.content);
        Assert.assertSame(page, content.getChildAt(0));
    }

    @Test
    public void rowsSitUnderTheirSectionsInMenuOrder() {
        List<String> texts = ViewTexts.texts(activity());

        int appearance = texts.indexOf("Appearance");
        int readAloud = texts.indexOf("Read aloud");
        Assert.assertTrue(appearance >= 0);
        Assert.assertTrue(appearance < texts.indexOf(APP_THEME_TITLE));
        Assert.assertTrue(texts.indexOf(APP_THEME_TITLE) < readAloud);
        Assert.assertTrue(readAloud < texts.indexOf(FOOTNOTES_TITLE));
        Assert.assertFalse(texts.contains("Library"));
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
