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
package app.hxreborn.extension.proton.settings;

import java.util.Collections;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;

import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public final class PatchesMenuAboutTest {

    private static final String UNLISTED_PATCH = "Unlisted patch";

    private static final String ACCOUNT_EMAIL = "someone@example.com";

    private static final String MENU_TITLE = PatchesMenu.SETTINGS_ROW_TITLE;

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class, PatchedBuild.Amoled.class, AboutInfoShadow.class,
            AboutRowsShadow.class })
    public void filledStubReplacesTheOldSectionsWithTheAboutRow() {
        // when
        final List<String> texts = ViewTexts.texts(MenuViews.activity());

        // then
        AboutAssertions.assertAboutRowReplacesOldSections(texts);
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class, PatchedBuild.Amoled.class, AboutInfoShadow.class,
            AboutRowsShadow.class })
    public void filledStubGivesTheMainMenuTheLargeTopAppBar() {
        // when
        final List<String> texts = ViewTexts.texts(MenuViews.activity());

        // then
        assertEquals(2, Collections.frequency(texts, MENU_TITLE));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class, PatchedBuild.Amoled.class, PatchedBuild.Switches.class })
    public void switchStateFollowsTheSingleSwitchOfEachPatch() {
        // given
        final PatchesSettingsActivity activity = MenuViews.activity();

        // when
        PatchedBuild.setAmoledEnabled(true);
        PatchedBuild.setMaterialSwitchesEnabled(false);

        // then
        assertEquals(SwitchState.ON, AboutAssertions.switchState(activity, "AMOLED dark theme"));
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(activity, "Material 3 switches"));
        assertEquals(SwitchState.NONE, AboutAssertions.switchState(activity, "M3E loading indicator"));
        assertEquals(SwitchState.NONE, AboutAssertions.switchState(activity, "Floating navigation bar"));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class })
    public void switchStateIsNoneWithoutASingleSwitch() {
        // given
        final PatchesSettingsActivity activity = MenuViews.activity();

        // then
        assertEquals(SwitchState.NONE, AboutAssertions.switchState(activity, "Hide upgrade promotions"));
        assertEquals(SwitchState.NONE, AboutAssertions.switchState(activity, UNLISTED_PATCH));
        assertEquals(SwitchState.NONE, AboutAssertions.switchState(activity, null));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class })
    public void switchStateIgnoresAccountAndLayoutRows() {
        // given
        final PatchesSettingsActivity activity = MenuViews.activity();

        // when
        activity.switchRow(PatchesIcons.account(0), ACCOUNT_EMAIL, "Notifies about new mail.", true,
                activity.setting("account_key", RestartPolicy.LIVE, () -> true), (checked) -> {
                });
        activity.layoutSwitchRow(PatchesIcons.SHARE, UNLISTED_PATCH, "Hides an entry.", "layout_key",
                RestartPolicy.LIVE);

        // then
        assertEquals(SwitchState.NONE, AboutAssertions.switchState(activity, ACCOUNT_EMAIL));
        assertEquals(SwitchState.NONE, AboutAssertions.switchState(activity, UNLISTED_PATCH));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class })
    public void switchStateFollowsAPatchSwitchRowByItsPatchName() {
        // given
        final PatchesSettingsActivity activity = MenuViews.activity();

        // when
        activity.patchSwitchRow(PatchesIcons.TOGGLE_ON, UNLISTED_PATCH, "A patch switch.", false,
                activity.setting("patch_key", RestartPolicy.LIVE, () -> false), (checked) -> {
                });

        // then
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(activity, UNLISTED_PATCH));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class })
    public void switchStateShowsTheStateAChoiceRowReports() {
        // given
        final PatchesSettingsActivity activity = MenuViews.activity();

        // when
        activity.reportPatchState("Scheduled Trash and Spam deletion", true);
        activity.reportPatchState("Swipe to switch accounts", false);

        // then
        assertEquals(SwitchState.ON, AboutAssertions.switchState(activity, "Scheduled Trash and Spam deletion"));
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(activity, "Swipe to switch accounts"));
    }

}
