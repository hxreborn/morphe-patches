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
package app.hxreborn.extension.deepseek.safemode;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.DialogInterface;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class CrashSafeModeDialogTest {

    @Test
    public void showTheNoticeOnTheFirstResumedActivity() {
        CrashSafeModeDialog.register(RuntimeEnvironment.getApplication());

        Robolectric.buildActivity(Activity.class).setup();

        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        Assert.assertNotNull(dialog);
        Assert.assertTrue(dialog.isShowing());
    }

    @Test
    public void showTheNoticeAgainWhenTheActivityResumesWithoutATap() {
        Application application = RuntimeEnvironment.getApplication();
        CrashSafeModeDialog.register(application);
        ActivityController<Activity> controller = Robolectric
            .buildActivity(Activity.class)
            .setup();
        AlertDialog first = ShadowAlertDialog.getLatestAlertDialog();

        controller.pause();
        Assert.assertFalse(first.isShowing());
        controller.resume();

        AlertDialog second = ShadowAlertDialog.getLatestAlertDialog();
        Assert.assertNotSame(first, second);
        Assert.assertTrue(second.isShowing());
    }

    @Test
    public void stopShowingTheNoticeAfterTheButtonIsTapped() {
        Application application = RuntimeEnvironment.getApplication();
        CrashSafeModeDialog.register(application);
        ActivityController<Activity> controller = Robolectric
            .buildActivity(Activity.class)
            .setup();
        AlertDialog first = ShadowAlertDialog.getLatestAlertDialog();

        first.getButton(DialogInterface.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();
        controller.pause();
        controller.resume();

        Assert.assertSame(first, ShadowAlertDialog.getLatestAlertDialog());
    }

}
