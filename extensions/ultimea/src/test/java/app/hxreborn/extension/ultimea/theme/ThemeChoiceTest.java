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
package app.hxreborn.extension.ultimea.theme;

import android.app.AlertDialog;
import android.os.Looper;
import android.widget.LinearLayout;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

import app.hxreborn.extension.ultimea.PatchSettings;
import app.hxreborn.extension.ultimea.settings.PatchesSettingsActivity;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 28, 30 })
public class ThemeChoiceTest {

    @Test
    public void injectedThemeChoiceRemindsImmediatelyAndWhenLeaving() {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, 0)
            .edit()
            .clear()
            .commit();
        try (org.robolectric.android.controller.ActivityController<PatchesSettingsActivity> controller = Robolectric
            .buildActivity(PatchesSettingsActivity.class)
            .setup()) {
            PatchesSettingsActivity activity = controller.get();
            LinearLayout card = new LinearLayout(activity);
            ThemeSettings.addMenuRow(activity, card);
            card.getChildAt(0).performClick();
            AlertDialog chooser = (AlertDialog) ShadowAlertDialog.getLatestAlertDialog();

            chooser.getListView().performItemClick(null, 1, 1);
            AlertDialog changed = (AlertDialog) ShadowAlertDialog.getLatestAlertDialog();
            Assert.assertNotSame(chooser, changed);
            Assert.assertEquals(2, ThemeSettings.getMode(activity));
            changed.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            Assert.assertFalse(activity.isFinishing());

            activity.onBackPressed();
            AlertDialog leaving = (AlertDialog) ShadowAlertDialog.getLatestAlertDialog();
            Assert.assertNotSame(changed, leaving);
            leaving.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            Assert.assertTrue(activity.isFinishing());
        }
    }

}
