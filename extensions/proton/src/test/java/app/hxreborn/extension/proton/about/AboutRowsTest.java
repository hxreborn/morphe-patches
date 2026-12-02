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
package app.hxreborn.extension.proton.about;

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
import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.PatchesMenu;
import app.hxreborn.extension.proton.settings.PatchesSettingsActivity;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public final class AboutRowsTest {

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
        final List<String> texts = texts(settings());

        // then
        assertTrue(texts.contains(ABOUT_SECTION_TITLE));
        assertTrue(texts.contains(APP_VERSION_TITLE));
        assertTrue(texts.contains(APPLIED_PATCHES_TITLE));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class, PatchedBuild.Amoled.class, FilledAboutStub.class })
    public void filledStubReplacesTheOldSectionsWithTheAboutRow() {
        // when
        final List<String> texts = texts(settings());

        // then
        assertTrue(containsPrefix(texts, ABOUT_ROW_VERSION_PREFIX));
        assertFalse(texts.contains(APP_VERSION_TITLE));
        assertFalse(texts.contains(APPLIED_PATCHES_TITLE));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class, PatchedBuild.Amoled.class, FilledAboutStub.class })
    public void filledStubGivesTheMainMenuTheLargeTopAppBar() {
        // when
        final List<String> texts = texts(settings());

        // then
        assertEquals(2, Collections.frequency(texts, MENU_TITLE));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class, PatchedBuild.Amoled.class })
    public void unfilledStubKeepsTheSmallTopAppBar() {
        // when
        final List<String> texts = texts(settings());

        // then
        assertEquals(1, Collections.frequency(texts, MENU_TITLE));
    }

    @Test
    @SuppressWarnings("resource")
    @Config(shadows = { PatchedBuild.Applied.class })
    public void addPutsExactlyOneRow() {
        // given
        final PatchesSettingsActivity activity = Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
        final List<View> rows = new ArrayList<>();

        // when
        AboutRows.add(activity, rows);

        // then
        assertEquals(1, rows.size());
    }

    @Test
    @SuppressWarnings("resource")
    @Config(shadows = { PatchedBuild.Applied.class, PatchedBuild.Amoled.class, PatchedBuild.Switches.class })
    public void switchStateFollowsTheSingleSwitchOfEachPatch() {
        // given
        final AboutRows host = host();

        // when
        PatchedBuild.setAmoledEnabled(true);
        PatchedBuild.setMaterialSwitchesEnabled(false);

        // then
        assertEquals(SwitchState.ON, host.switchState("AMOLED dark theme"));
        assertEquals(SwitchState.OFF, host.switchState("Material 3 switches"));
        assertEquals(SwitchState.NONE, host.switchState("M3E loading indicator"));
        assertEquals(SwitchState.NONE, host.switchState("Floating navigation bar"));
    }

    @Test
    @Config(shadows = { PatchedBuild.Applied.class })
    public void switchStateIsNoneWithoutASingleSwitch() {
        // given
        final AboutRows host = host();

        // then
        assertEquals(SwitchState.NONE, host.switchState("Hide upgrade promotions"));
        assertEquals(SwitchState.NONE, host.switchState(UNLISTED_PATCH));
        assertEquals(SwitchState.NONE, host.switchState(null));
    }

    @Test
    @SuppressWarnings("resource")
    @Config(shadows = { PatchedBuild.Applied.class })
    public void switchStateIgnoresAccountAndLayoutRows() {
        // given
        final PatchesSettingsActivity activity = Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
        final AboutRows host = new AboutRows(activity);

        // when
        activity.switchRow(PatchesIcons.account(0), ACCOUNT_EMAIL, "Notifies about new mail.", true,
                activity.setting("account_key", RestartPolicy.LIVE, () -> true), (checked) -> {
                });
        activity.layoutSwitchRow(PatchesIcons.SHARE, UNLISTED_PATCH, "Hides an entry.", "layout_key",
                RestartPolicy.LIVE);

        // then
        assertEquals(SwitchState.NONE, host.switchState(ACCOUNT_EMAIL));
        assertEquals(SwitchState.NONE, host.switchState(UNLISTED_PATCH));
    }

    @Test
    @SuppressWarnings("resource")
    @Config(shadows = { PatchedBuild.Applied.class })
    public void switchStateFollowsAPatchSwitchRowByItsPatchName() {
        // given
        final PatchesSettingsActivity activity = Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
        final AboutRows host = new AboutRows(activity);

        // when
        activity.patchSwitchRow(PatchesIcons.TOGGLE_ON, UNLISTED_PATCH, "A patch switch.", false,
                activity.setting("patch_key", RestartPolicy.LIVE, () -> false), (checked) -> {
                });

        // then
        assertEquals(SwitchState.OFF, host.switchState(UNLISTED_PATCH));
    }

    @Test
    @SuppressWarnings("resource")
    @Config(shadows = { PatchedBuild.Applied.class })
    public void switchStateShowsTheStateAChoiceRowReports() {
        // given
        final PatchesSettingsActivity activity = Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
        final AboutRows host = new AboutRows(activity);

        // when
        activity.reportPatchState("Scheduled Trash and Spam deletion", true);
        activity.reportPatchState("Swipe to switch accounts", false);

        // then
        assertEquals(SwitchState.ON, host.switchState("Scheduled Trash and Spam deletion"));
        assertEquals(SwitchState.OFF, host.switchState("Swipe to switch accounts"));
    }

    @SuppressWarnings("resource")
    private static AboutRows host() {
        final PatchesSettingsActivity activity = Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
        return new AboutRows(activity);
    }

    @SuppressWarnings("resource")
    private static Activity settings() {
        return Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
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

    @Implements(PatchesSettingsActivity.class)
    @SuppressWarnings("unused")
    public static final class FilledAboutStub extends ShadowActivity {

        @Implementation
        public static void addAboutRows(PatchesSettingsActivity activity, List<View> rows) {
            AboutRows.add(activity, rows);
        }

    }

}
