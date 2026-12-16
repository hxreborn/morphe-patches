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
package app.hxreborn.extension.deepseek.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.SystemClock;
import android.view.MotionEvent;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class ConfirmationTouchGuardTest {

    private static final long EVENT_TIME_MS = 1_000L;

    @Test
    public void gestureWithoutDialogReachesTheScreen() {
        ConfirmationTouchGuard guard = new ConfirmationTouchGuard();

        Assert.assertFalse(guard.consumes(event(MotionEvent.ACTION_DOWN, SystemClock.uptimeMillis())));
        Assert.assertFalse(guard.consumes(event(MotionEvent.ACTION_UP, SystemClock.uptimeMillis())));
    }

    @Test
    public void tapWhileDialogShowsIsConsumedAndClosesIt() {
        ConfirmationTouchGuard guard = new ConfirmationTouchGuard();
        AlertDialog dialog = showDialog(guard);

        Assert.assertTrue(guard.consumes(event(MotionEvent.ACTION_DOWN, EVENT_TIME_MS)));
        Assert.assertTrue(dialog.isShowing());
        Assert.assertTrue(guard.consumes(event(MotionEvent.ACTION_UP, EVENT_TIME_MS)));
        Assert.assertFalse(dialog.isShowing());
    }

    @Test
    public void tapThatClosedTheDialogDoesNotReachTheScreen() {
        ConfirmationTouchGuard guard = new ConfirmationTouchGuard();
        AlertDialog dialog = showDialog(guard);
        long downTime = SystemClock.uptimeMillis();
        dialog.dismiss();
        guard.closed(dialog);

        Assert.assertTrue(guard.consumes(event(MotionEvent.ACTION_DOWN, downTime)));
        Assert.assertTrue(guard.consumes(event(MotionEvent.ACTION_UP, downTime)));
    }

    @Test
    public void nextTapAfterTheDialogClosedReachesTheScreen() {
        ConfirmationTouchGuard guard = new ConfirmationTouchGuard();
        AlertDialog dialog = showDialog(guard);
        dialog.dismiss();
        guard.closed(dialog);
        long later = SystemClock.uptimeMillis() + EVENT_TIME_MS;

        Assert.assertFalse(guard.consumes(event(MotionEvent.ACTION_DOWN, later)));
        Assert.assertFalse(guard.consumes(event(MotionEvent.ACTION_UP, later)));
    }

    private static AlertDialog showDialog(ConfirmationTouchGuard guard) {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        AlertDialog dialog = new AlertDialog.Builder(activity).setMessage("Restart").show();
        guard.track(dialog);
        return dialog;
    }

    private static MotionEvent event(int action, long time) {
        return MotionEvent.obtain(time, time, action, 0f, 0f, 0);
    }

}
