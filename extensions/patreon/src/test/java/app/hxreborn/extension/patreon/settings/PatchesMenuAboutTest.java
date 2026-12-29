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
package app.hxreborn.extension.patreon.settings;

import java.util.List;
import java.util.Set;

import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.patreon.PatchSettings;
import app.hxreborn.extension.patreon.feed.HomeFeedFilter;
import app.hxreborn.extension.patreon.navigation.NavigationButtons;
import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30,
        shadows = { PatchesMenuAboutTest.SwitchDrawables.class, PatchesMenuAboutTest.RecommendedCreators.class })
public final class PatchesMenuAboutTest {

    private static final String RECOMMENDED_CREATORS_PATCH = "Hide recommended creators";

    private static final String NAVIGATION_BUTTONS_PATCH = "Hide navigation buttons";

    @After
    public void restoreDefaults() {
        PatchSettings.resetToDefaults();
    }

    @Test
    @Config(shadows = { AboutRowsShadow.class, AboutInfoShadow.class })
    public void filledStubReplacesTheOldSectionsWithTheAboutRow() {
        AboutAssertions.assertAboutRowReplacesOldSections(ViewTexts.texts(activity()));
    }

    @Test
    public void switchStateFollowsAPatchSwitchByItsPatchName() {
        // given
        PatchesSettingsActivity activity = activity();

        // when
        PatchSettings.setEnabled(HomeFeedFilter.HIDE_RECOMMENDED_CREATORS, false);

        // then
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(activity, RECOMMENDED_CREATORS_PATCH));
    }

    @Test
    @Config(shadows = { NavigationButtonsApplied.class })
    public void navigationButtonsStateIsOffWhileEveryTabIsShown() {
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(activity(), NAVIGATION_BUTTONS_PATCH));
    }

    @Test
    @Config(shadows = { NavigationButtonsApplied.class })
    public void navigationButtonsStateIsOnWhileAnyTabIsHidden() {
        // given
        NavigationButtons.setHiddenByUser(NavigationButtons.LIBRARY, true);

        // when
        PatchesSettingsActivity activity = activity();

        // then
        assertEquals(SwitchState.ON, AboutAssertions.switchState(activity, NAVIGATION_BUTTONS_PATCH));
    }

    @Test
    @Config(shadows = { NavigationButtonsApplied.class })
    public void appliedPatchNamesIncludeAPatchWithoutASingleSwitch() {
        assertEquals(Set.of(RECOMMENDED_CREATORS_PATCH, NAVIGATION_BUTTONS_PATCH), activity().appliedPatchNames());
    }

    @Test
    @Config(shadows = { NavigationButtonsApplied.class })
    public void rowsAreListedUnderTheirAppliedSectionsOnly() {
        // when
        List<String> texts = ViewTexts.texts(activity());

        // then
        assertTrue(texts.indexOf("Feed") < texts.indexOf("Navigation bar"));
        assertFalse(texts.contains("Search"));
        assertFalse(texts.contains("App"));
    }

    @Test
    @Config(shadows = { NavigationButtonsApplied.class })
    public void tabMissingFromTheAppHasNoRow() {
        // when
        List<String> texts = ViewTexts.texts(activity());

        // then
        assertTrue(texts.contains("Hide Library"));
        assertFalse(texts.contains("Hide Quip"));
    }

    @SuppressWarnings("resource")
    private static PatchesSettingsActivity activity() {
        return Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
    }

    @Implements(HomeFeedFilter.class)
    @SuppressWarnings("unused")
    public static final class RecommendedCreators {

        @Implementation
        protected static boolean isPatched() {
            return true;
        }

        @Implementation
        protected static String patchName() {
            return RECOMMENDED_CREATORS_PATCH;
        }

        @Implementation
        protected static String patchDescription() {
            return "Injected description.";
        }

    }

    @Implements(NavigationButtons.class)
    @SuppressWarnings("unused")
    public static final class NavigationButtonsApplied {

        @Implementation
        protected static boolean isPatched() {
            return true;
        }

        @Implementation
        protected static String patchName() {
            return NAVIGATION_BUTTONS_PATCH;
        }

        @Implementation
        protected static String libraryDescription() {
            return "Removes Library from the bottom bar.";
        }

    }

    @Implements(SettingsStyle.class)
    @SuppressWarnings("unused")
    public static final class SwitchDrawables {

        @Implementation
        protected int switchResource(String name) {
            return android.R.drawable.ic_menu_add;
        }

    }

}
