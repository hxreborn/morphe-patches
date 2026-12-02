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
package app.hxreborn.extension.aliexpress.settings;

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
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE,
        shadows = { FakeHostStyle.class, PatchesMenuAboutTest.SponsoredItemsAndDarkTheme.class })
@SuppressWarnings({ "deprecation", "resource" })
public final class PatchesMenuAboutTest {

    private static final String SPONSORED_ITEMS_PATCH = "Remove sponsored items";

    private static final String DARK_THEME_PATCH = "Dark theme";

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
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
        PatchSettings.setEnabled(AppliedPatches.REMOVE_SPONSORED_ITEMS, false);

        // then
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(dialog, SPONSORED_ITEMS_PATCH));
    }

    @Test
    public void appliedPatchNamesIncludeAPatchWithoutASwitch() {
        assertEquals(Set.of(SPONSORED_ITEMS_PATCH, DARK_THEME_PATCH), showDialog().appliedPatchNames());
    }

    private static PatchesSettingsDialog showDialog() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        PatchesSettingsDialog dialog = new PatchesSettingsDialog(activity, new TextView(activity));
        dialog.show();
        return dialog;
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class SponsoredItemsAndDarkTheme {

        @Implementation
        protected static boolean removeSponsoredItems() {
            return true;
        }

        @Implementation
        protected static String removeSponsoredItemsName() {
            return SPONSORED_ITEMS_PATCH;
        }

        @Implementation
        protected static String removeSponsoredItemsDescription() {
            return "Injected description.";
        }

        @Implementation
        protected static boolean darkTheme() {
            return true;
        }

        @Implementation
        protected static String darkThemeName() {
            return DARK_THEME_PATCH;
        }

    }

}
