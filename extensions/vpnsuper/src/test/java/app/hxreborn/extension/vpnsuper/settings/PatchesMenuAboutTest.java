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
package app.hxreborn.extension.vpnsuper.settings;

import java.util.List;
import java.util.Map;
import java.util.Set;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import hx.testing.AboutAssertions;
import hx.testing.AboutInfoShadow;
import hx.testing.AboutRowsShadow;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowDialog;

import app.hxreborn.extension.shared.patchesmenu.PatchesMenuText;
import app.hxreborn.extension.shared.patchesmenu.about.SwitchState;
import app.hxreborn.extension.vpnsuper.PatchSettings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 23, shadows = { PatchesMenuAboutTest.HostStyle.class, PatchesMenuAboutTest.EveryPatchApplied.class })
@SuppressWarnings({ "resource", "DataFlowIssue" })
public final class PatchesMenuAboutTest {

    private static final String DISCONNECT_PATCH = "Disconnect from notification";

    private static final String GMS_CORE_PATCH = "GmsCore support";

    private static final String HIDE_SETUP_BANNER_PATCH = "Hide setup banner";

    private static final String UNLOCK_PREMIUM_PATCH = "Unlock premium";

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
    public void aboutRowReplacesTheOldSectionsAndKeepsReset() {
        // given
        showDialog();

        // when
        List<String> texts = ViewTexts.latestDialogTexts();

        // then
        AboutAssertions.assertAboutRowReplacesOldSections(texts);
        assertTrue(texts.contains(PatchesMenuText.RESET_TITLE));
    }

    @Test
    public void listsTheNotificationSectionAboveTheResetButton() {
        // given
        showDialog();

        // when
        List<String> texts = ViewTexts.latestDialogTexts();

        // then
        int section = texts.indexOf("Notification");
        int row = texts.indexOf(DISCONNECT_PATCH);
        assertTrue(section >= 0 && section < row && row < texts.indexOf(PatchesMenuText.RESET_TITLE));
    }

    @Test
    public void switchStateFollowsAPatchSwitchByItsPatchName() {
        // given
        Activity activity = activity();
        PatchesSettingsDialog dialog = showDialog(activity);

        // when
        PatchSettings.setEnabled(activity, PatchSettings.DISCONNECT_FROM_NOTIFICATION, false);

        // then
        assertEquals(SwitchState.OFF, AboutAssertions.switchState(dialog, DISCONNECT_PATCH));
    }

    @Test
    public void appliedPatchNamesIncludeAPatchWithoutASwitch() {
        assertEquals(Set.of(DISCONNECT_PATCH, GMS_CORE_PATCH, HIDE_SETUP_BANNER_PATCH, UNLOCK_PREMIUM_PATCH),
                showDialog().appliedPatchNames());
    }

    @Test
    public void resetSkipsTheRestartPromptForALiveSwitch() {
        // given
        Activity activity = activity();
        PatchSettings.setEnabled(activity, PatchSettings.DISCONNECT_FROM_NOTIFICATION, false);
        showDialog(activity);
        View menu = ShadowDialog.getLatestDialog().getWindow().getDecorView();
        ((View) findText(menu, PatchesMenuText.RESET_TITLE).getParent()).performClick();
        AlertDialog confirmation = ShadowAlertDialog.getLatestAlertDialog();

        // when
        confirmation.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        // then
        assertTrue(PatchSettings.isEnabled(activity, PatchSettings.DISCONNECT_FROM_NOTIFICATION));
        assertSame(confirmation, ShadowAlertDialog.getLatestAlertDialog());
    }

    private static TextView findText(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return (TextView) view;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                TextView found = findText(group.getChildAt(index), text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static Activity activity() {
        return Robolectric.buildActivity(Activity.class).setup().get();
    }

    private static PatchesSettingsDialog showDialog() {
        return showDialog(activity());
    }

    private static PatchesSettingsDialog showDialog(Activity activity) {
        PatchesSettingsDialog dialog = new PatchesSettingsDialog(activity);
        dialog.show();
        return dialog;
    }

    @Implements(value = SettingsStyle.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class HostStyle {

        @Implementation
        protected static int screenBackgroundColor() {
            return android.R.color.black;
        }

        @Implementation
        protected static int cardBackgroundColor() {
            return android.R.color.darker_gray;
        }

        @Implementation
        protected static int primaryTextColor() {
            return android.R.color.white;
        }

        @Implementation
        protected static int secondaryTextColor() {
            return android.R.color.secondary_text_dark;
        }

        @Implementation
        protected static int switchOnColor() {
            return android.R.color.holo_blue_light;
        }

        @Implementation
        protected static int switchOffColor() {
            return android.R.color.darker_gray;
        }

        @Implementation
        protected static int backIconDrawable() {
            return android.R.drawable.ic_menu_revert;
        }

    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class EveryPatchApplied {

        private static final Map<String, String> PATCH_NAMES = Map.of("disconnectFromNotification", DISCONNECT_PATCH,
                "gmsCoreSupport", GMS_CORE_PATCH, "hideSetupBanner", HIDE_SETUP_BANNER_PATCH, "unlockPremium",
                UNLOCK_PREMIUM_PATCH);

        @Implementation
        protected static String metadata(String key, boolean description) {
            return PATCH_NAMES.get(key);
        }

    }

}
