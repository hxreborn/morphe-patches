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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowActivity;

import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.about.MenuAboutHost;
import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public final class PatchesMenuAboutTest {

    private static final String ABOUT_SECTION_TITLE = "About";

    private static final String APPLIED_PATCHES_TITLE = "Applied patches";

    private static final String APP_VERSION_TITLE = "App version";

    private static final String ABOUT_ROW_VERSION_PREFIX = "hx v";

    private static final String UNLISTED_PATCH = "Unlisted patch";

    private static final String ACCOUNT_EMAIL = "someone@example.com";

    private static final String MENU_TITLE = PatchesMenu.SETTINGS_ROW_TITLE;

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class, PatchedBuild.Amoled.class })
    public void unfilledStubKeepsTheAboutAndAppliedPatchesSections() {
        // when
        final List<String> texts = texts(activity());

        // then
        assertTrue(texts.contains(ABOUT_SECTION_TITLE));
        assertTrue(texts.contains(APP_VERSION_TITLE));
        assertTrue(texts.contains(APPLIED_PATCHES_TITLE));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class, PatchedBuild.Amoled.class, FilledAboutStub.class })
    public void filledStubReplacesTheOldSectionsWithTheAboutRow() {
        // when
        final List<String> texts = texts(activity());

        // then
        assertTrue(containsPrefix(texts, ABOUT_ROW_VERSION_PREFIX));
        assertFalse(texts.contains(APP_VERSION_TITLE));
        assertFalse(texts.contains(APPLIED_PATCHES_TITLE));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class, PatchedBuild.Amoled.class, FilledAboutStub.class })
    public void filledStubGivesTheMainMenuTheLargeTopAppBar() {
        // when
        final List<String> texts = texts(activity());

        // then
        assertEquals(2, Collections.frequency(texts, MENU_TITLE));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class, PatchedBuild.Amoled.class })
    public void unfilledStubKeepsTheSmallTopAppBar() {
        // when
        final List<String> texts = texts(activity());

        // then
        assertEquals(1, Collections.frequency(texts, MENU_TITLE));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class, PatchedBuild.Amoled.class, PatchedBuild.Switches.class })
    public void switchStateFollowsTheSingleSwitchOfEachPatch() {
        // given
        final PatchesSettingsActivity activity = activity();

        // when
        PatchedBuild.setAmoledEnabled(true);
        PatchedBuild.setMaterialSwitchesEnabled(false);

        // then
        assertEquals(SwitchState.ON, switchState(activity, "AMOLED dark theme"));
        assertEquals(SwitchState.OFF, switchState(activity, "Material 3 switches"));
        assertEquals(SwitchState.NONE, switchState(activity, "M3E loading indicator"));
        assertEquals(SwitchState.NONE, switchState(activity, "Floating navigation bar"));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class })
    public void switchStateIsNoneWithoutASingleSwitch() {
        // given
        final PatchesSettingsActivity activity = activity();

        // then
        assertEquals(SwitchState.NONE, switchState(activity, "Hide upgrade promotions"));
        assertEquals(SwitchState.NONE, switchState(activity, UNLISTED_PATCH));
        assertEquals(SwitchState.NONE, switchState(activity, null));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class })
    public void switchStateIgnoresAccountAndLayoutRows() {
        // given
        final PatchesSettingsActivity activity = activity();

        // when
        activity.switchRow(PatchesIcons.account(0), ACCOUNT_EMAIL, "Notifies about new mail.", true,
                activity.setting("account_key", RestartPolicy.LIVE, () -> true), (checked) -> {
                });
        activity.layoutSwitchRow(PatchesIcons.SHARE, UNLISTED_PATCH, "Hides an entry.", "layout_key",
                RestartPolicy.LIVE);

        // then
        assertEquals(SwitchState.NONE, switchState(activity, ACCOUNT_EMAIL));
        assertEquals(SwitchState.NONE, switchState(activity, UNLISTED_PATCH));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class })
    public void switchStateFollowsAPatchSwitchRowByItsPatchName() {
        // given
        final PatchesSettingsActivity activity = activity();

        // when
        activity.patchSwitchRow(PatchesIcons.TOGGLE_ON, UNLISTED_PATCH, "A patch switch.", false,
                activity.setting("patch_key", RestartPolicy.LIVE, () -> false), (checked) -> {
                });

        // then
        assertEquals(SwitchState.OFF, switchState(activity, UNLISTED_PATCH));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class })
    public void switchStateShowsTheStateAChoiceRowReports() {
        // given
        final PatchesSettingsActivity activity = activity();

        // when
        activity.reportPatchState("Scheduled Trash and Spam deletion", true);
        activity.reportPatchState("Swipe to switch accounts", false);

        // then
        assertEquals(SwitchState.ON, switchState(activity, "Scheduled Trash and Spam deletion"));
        assertEquals(SwitchState.OFF, switchState(activity, "Swipe to switch accounts"));
    }

    @SuppressWarnings("resource")
    private static PatchesSettingsActivity activity() {
        return Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
    }

    private static SwitchState switchState(PatchesSettingsActivity activity, String patchName) {
        return SwitchState.of(activity.rows().patchStates().state(patchName));
    }

    private static List<String> texts(Activity activity) {
        final List<String> texts = new ArrayList<>();
        collectTexts(activity.findViewById(android.R.id.content), texts);
        return texts;
    }

    private static boolean containsPrefix(List<String> texts, String prefix) {
        for (String text : texts) {
            if (text.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private static void collectTexts(View view, List<String> texts) {
        if (view instanceof TextView) {
            texts.add(((TextView) view).getText().toString());
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                collectTexts(group.getChildAt(index), texts);
            }
        }
    }

    @Implements(PatchesSettingsActivityBase.class)
    @SuppressWarnings("unused")
    public static final class FilledAboutStub extends ShadowActivity {

        @Implementation
        public static void addAboutRows(PatchesSettingsActivityBase activity, List<View> rows) {
            MenuAboutHost.add(activity, rows);
        }

    }

}
