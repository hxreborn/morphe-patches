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
package app.hxreborn.extension.outlook.settings;

import java.util.List;
import java.util.Set;

import android.app.Activity;
import android.content.Context;
import android.provider.Settings;
import android.view.View;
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
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = PatchesMenuAboutTest.UnreadAndNavigationApplied.class)
@SuppressWarnings({ "resource", "DataFlowIssue" })
public final class PatchesMenuAboutTest {

    private static final String KEEP_MESSAGES_UNREAD_PATCH = "Keep messages unread";

    private static final String NAVIGATION_BUTTONS_PATCH = "Hide navigation buttons";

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
        PatchSettings.setEnabled(PatchSettings.KEEP_MESSAGES_UNREAD, false);

        // then
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(dialog, KEEP_MESSAGES_UNREAD_PATCH));
    }

    @Test
    public void switchStateIsNoneForAPatchWithSeveralSwitches() {
        assertEquals(SwitchState.NONE, AboutAssertions.switchState(showDialog(), NAVIGATION_BUTTONS_PATCH));
    }

    @Test
    public void appliedPatchNamesIncludeAPatchWithoutASingleSwitch() {
        assertEquals(Set.of(KEEP_MESSAGES_UNREAD_PATCH, NAVIGATION_BUTTONS_PATCH), showDialog().appliedPatchNames());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void firstScreenListsSectionsInOrder() {
        assertListsInOrder(List.of("Mail", "selectMultipleSearchResults", "App", "Bottom bar"),
                showDialog().createContent());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void mailSectionListsItsRowsInOrder() {
        // given
        disableAnimations();
        showDialog();
        View root = ShadowDialog.getLatestDialog().getWindow().getDecorView();

        // when
        clickRow(root, "Mail");

        // then
        assertListsInOrder(List.of("keepMessagesUnread", "keepNotificationsDismissed", "moveActionButtonsToTop",
                "removeInboxAds", "openEmailTemplates", "improveEmailPrinting"), root);
    }

    private static void assertListsInOrder(List<String> expected, View root) {
        List<String> texts = ViewTexts.texts(root);
        texts.retainAll(expected);

        assertEquals(expected, texts);
    }

    private static void disableAnimations() {
        Settings.Global.putFloat(RuntimeEnvironment.getApplication().getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 0f);
    }

    private static void clickRow(View root, String title) {
        View row = ViewTexts.find(root, title);
        while (!row.isClickable()) {
            row = (View) row.getParent();
        }
        row.performClick();
        ShadowLooper.idleMainLooper();
    }

    private static PatchesSettingsDialog showDialog() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        PatchesSettingsDialog dialog = new PatchesSettingsDialog(activity);
        dialog.show();
        return dialog;
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class EveryPatchApplied {

        @Implementation
        protected static boolean isApplied(String key) {
            return true;
        }

        @Implementation
        protected static String name(String key) {
            return key;
        }

    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class UnreadAndNavigationApplied {

        @Implementation
        protected static boolean isApplied(String key) {
            return name(key) != null;
        }

        @Implementation
        protected static String name(String key) {
            if (AppliedPatches.KEEP_MESSAGES_UNREAD.equals(key)) {
                return KEEP_MESSAGES_UNREAD_PATCH;
            }
            if (AppliedPatches.HIDE_NAVIGATION_BUTTONS.equals(key)) {
                return NAVIGATION_BUTTONS_PATCH;
            }
            return null;
        }

    }

}
