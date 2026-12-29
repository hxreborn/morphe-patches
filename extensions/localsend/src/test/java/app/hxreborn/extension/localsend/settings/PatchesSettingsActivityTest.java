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
package app.hxreborn.extension.localsend.settings;

import java.io.File;
import java.util.List;

import android.app.Application;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import hx.testing.ViewTexts;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.localsend.PatchSettings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30, shadows = PatchesSettingsActivityTest.EveryPatchApplied.class)
public final class PatchesSettingsActivityTest {

    private static final String RECEIVE_TIME = "Receive time";

    @After
    public void restoreDefaults() {
        PatchSettings.resetToDefaults(RuntimeEnvironment.getApplication());
    }

    @Test
    public void listsSectionsAndRowsInOrder() {
        List<String> texts = ViewTexts.texts(activity());

        int previous = -1;
        for (String title : List.of("Receiving", "receiveInBackground", RECEIVE_TIME, "receivedFilesNotification",
                "replaceExistingFiles", "keepOpenFilePrompt", "Transfers", "keepScreenOn", "Sending",
                "Selection menu entry", "Clipboard shortcut", "Connecting", "Share over hotspot",
                "Show all network addresses")) {
            int position = texts.indexOf(title);
            assertTrue(title, position > previous);
            previous = position;
        }
    }

    @Test
    public void showsReceiveTimeOnlyWhileReceivingInBackgroundIsOn() {
        // given
        View screen = activity().findViewById(android.R.id.content);
        View time = row(screen, RECEIVE_TIME);
        View receive = row(screen, "receiveInBackground");

        // when
        receive.performClick();

        // then
        assertEquals(View.GONE, time.getVisibility());
        receive.performClick();
        assertEquals(View.VISIBLE, time.getVisibility());
    }

    @Test
    public void nativeSwitchesLeaveTheirStockSettingFileOnlyWhileOff() {
        Application application = RuntimeEnvironment.getApplication();
        for (PatchToggle toggle : List.of(PatchToggle.REPLACE_EXISTING_FILES, PatchToggle.KEEP_OPEN_FILE_PROMPT,
                PatchToggle.KEEP_SCREEN_ON)) {
            File stockSetting = new File(application.getFilesDir(), toggle.key());
            assertTrue(toggle.isEnabled(application));

            assertTrue(toggle.save(application, false));
            assertTrue(stockSetting.exists());
            assertFalse(toggle.isEnabled(application));

            assertTrue(PatchSettings.resetToDefaults(application));
            assertFalse(stockSetting.exists());
            assertTrue(toggle.isEnabled(application));
        }
    }

    private static View row(View view, String title) {
        if (view instanceof TextView && title.contentEquals(((TextView) view).getText())) {
            View row = view;
            while (!row.hasOnClickListeners()) {
                row = (View) row.getParent();
            }
            return row;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                View found = row(group.getChildAt(index), title);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @SuppressWarnings("resource")
    private static PatchesSettingsActivity activity() {
        return Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static final class EveryPatchApplied {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return key;
        }

    }

}
