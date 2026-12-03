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
package app.hxreborn.extension.protonpass.settings;

import java.time.Duration;
import java.util.List;

import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.proton.settings.MenuViews;
import app.hxreborn.extension.proton.settings.PatchesSettingsActivity;
import app.hxreborn.extension.protonpass.navigationbar.NavigationBarAutoHide;
import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;

import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public final class PassPatchesMenuAboutTest {

    private static final long PAGE_TRANSITION_SETTLE_MS = 400L;

    private static final String ABOUT_ROW_DESCRIPTION_PREFIX = "About, ";

    private static final String BACK_DESCRIPTION = "Back";

    private static final String HIDE_NAVIGATION_BAR_ON_SCROLL = "Hide navigation bar on scroll";

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    @Config(shadows = { PatchedBuild.PassBinding.class, PatchedBuild.Pass.class, AboutInfoShadow.class,
            AboutRowsShadow.class })
    public void filledStubShowsOneAboutRowInsteadOfTheOldSections() {
        // when
        final List<String> texts = ViewTexts.texts(MenuViews.activity());

        // then
        AboutAssertions.assertAboutRowReplacesOldSections(texts);
    }

    @Test
    @Config(shadows = { PatchedBuild.PassBinding.class, PatchedBuild.Pass.class, AutoHidePatched.class })
    public void appliedNamesListThePassPatchesWithoutASwitch() {
        // when
        final PatchesSettingsActivity activity = MenuViews.activity();

        // then
        assertTrue(activity.appliedPatchNames().contains("Hide promotional messages"));
        assertTrue(activity.appliedPatchNames().contains("Remove free accounts limit"));
        assertTrue(activity.appliedPatchNames().contains(HIDE_NAVIGATION_BAR_ON_SCROLL));
    }

    @Test
    @Config(shadows = { PatchedBuild.PassBinding.class, PatchedBuild.Pass.class, AutoHidePatched.class })
    public void hideNavigationBarOnScrollSwitchGivesThePatchState() {
        // given
        final PatchesSettingsActivity activity = MenuViews.activity();

        // when
        NavigationBarAutoHide.setEnabled(true);

        // then
        assertEquals(SwitchState.ON, AboutAssertions.switchState(activity, HIDE_NAVIGATION_BAR_ON_SCROLL));
        NavigationBarAutoHide.setEnabled(false);
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(activity, HIDE_NAVIGATION_BAR_ON_SCROLL));
    }

    @Test
    @Config(shadows = { PatchedBuild.PassBinding.class, PatchedBuild.Pass.class, AboutInfoShadow.class,
            AboutRowsShadow.class })
    @SuppressWarnings("deprecation")
    public void systemBackFromTheAboutPageReturnsToTheMenu() {
        // given
        final PatchesSettingsActivity activity = MenuViews.activity();
        final View menu = shownPage(activity);
        openAboutPage(activity, menu);

        // when
        activity.onBackPressed();
        settlePageTransition();

        // then
        assertSame(menu, shownPage(activity));
        assertFalse(activity.isFinishing());
        activity.onBackPressed();
        assertTrue(activity.isFinishing());
    }

    @Test
    @Config(shadows = { PatchedBuild.PassBinding.class, PatchedBuild.Pass.class, AboutInfoShadow.class,
            AboutRowsShadow.class })
    public void backArrowOnTheAboutPageReturnsToTheMenu() {
        // given
        final PatchesSettingsActivity activity = MenuViews.activity();
        final View menu = shownPage(activity);
        final View aboutPage = openAboutPage(activity, menu);
        final View backArrow = withDescriptionPrefix(aboutPage, BACK_DESCRIPTION);
        assertNotNull(backArrow);

        // when
        backArrow.performClick();
        settlePageTransition();

        // then
        assertSame(menu, shownPage(activity));
        assertFalse(activity.isFinishing());
    }

    private static View openAboutPage(PatchesSettingsActivity activity, View menu) {
        final View aboutRow = withDescriptionPrefix(menu, ABOUT_ROW_DESCRIPTION_PREFIX);
        assertNotNull(aboutRow);
        aboutRow.performClick();
        settlePageTransition();
        final View aboutPage = shownPage(activity);
        assertNotSame(menu, aboutPage);
        return aboutPage;
    }

    private static View shownPage(PatchesSettingsActivity activity) {
        final ViewGroup content = activity.findViewById(android.R.id.content);
        return content.getChildAt(0);
    }

    private static View withDescriptionPrefix(View view, String prefix) {
        final CharSequence description = view.getContentDescription();
        if (description != null && description.toString().startsWith(prefix)) {
            return view;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                final View found = withDescriptionPrefix(group.getChildAt(index), prefix);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static void settlePageTransition() {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(PAGE_TRANSITION_SETTLE_MS));
    }

    @Implements(NavigationBarAutoHide.class)
    @SuppressWarnings("unused")
    public static final class AutoHidePatched {

        @Implementation
        public static boolean isPatched() {
            return true;
        }

    }

}
