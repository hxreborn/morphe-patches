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
package app.hxreborn.extension.protonvpn.pause;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import java.time.Duration;

import android.app.Activity;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.Window;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowLog;

import app.hxreborn.extension.protonvpn.settings.VpnSettings;

@RunWith(RobolectricTestRunner.class)
public final class PauseButtonPressTest {

    private static final float TOUCH_X = 10f;

    private static final float TOUCH_Y = 20f;

    private static final float FAR_AWAY_PX = 200f;

    private static final long SHORT_PRESS_MS = 50L;

    private static final long LONG_AFTER_RELEASE_MS = 5_000L;

    private static final long FRAME_MS = 16L;

    private static final float WITHIN_SLOP_PX = 1f;

    private Activity activity;

    private Window window;

    private long downTime;

    @Before
    public void attachToActivity() {
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
        PauseButtonPress.attach(this.activity);
        this.window = this.activity.getWindow();
        PauseButtonPress.consumeClickAfterOptions();
        ShadowLog.clear();
    }

    @Test
    public void opensOptionsWhileAHoldOnTheButtonContinues() {
        touchDown();
        PauseButtonPress.onButtonTouched();
        waitFor(ViewConfiguration.getLongPressTimeout() + SHORT_PRESS_MS);
        touch(MotionEvent.ACTION_UP, TOUCH_X);

        assertTrue(PauseButtonPress.consumeClickAfterOptions());
    }

    @Test
    public void opensOptionsOnceWhileTheButtonReportsEveryMove() {
        touchDown();
        PauseButtonPress.onButtonTouched();
        for (long held = 0; held < ViewConfiguration.getLongPressTimeout() * 2L; held += FRAME_MS) {
            touch(MotionEvent.ACTION_MOVE, TOUCH_X + WITHIN_SLOP_PX);
            PauseButtonPress.onButtonTouched();
            waitFor(FRAME_MS);
        }
        touch(MotionEvent.ACTION_UP, TOUCH_X);

        assertEquals(1, optionsOpenAttempts());
    }

    @Test
    public void treatsAShortTapOnTheButtonAsAClick() {
        touchDown();
        PauseButtonPress.onButtonTouched();
        waitFor(SHORT_PRESS_MS);
        touch(MotionEvent.ACTION_UP, TOUCH_X);
        waitFor(ViewConfiguration.getLongPressTimeout());

        assertFalse(PauseButtonPress.consumeClickAfterOptions());
    }

    @Test
    public void ignoresAHoldThatStartedOutsideTheButton() {
        touchDown();
        waitFor(ViewConfiguration.getLongPressTimeout() + SHORT_PRESS_MS);
        touch(MotionEvent.ACTION_UP, TOUCH_X);

        assertFalse(PauseButtonPress.consumeClickAfterOptions());
    }

    @Test
    public void cancelsTheHoldWhenTheFingerMovesAway() {
        touchDown();
        PauseButtonPress.onButtonTouched();
        touch(MotionEvent.ACTION_MOVE, TOUCH_X + FAR_AWAY_PX);
        PauseButtonPress.onButtonTouched();
        waitFor(ViewConfiguration.getLongPressTimeout() + SHORT_PRESS_MS);
        touch(MotionEvent.ACTION_UP, TOUCH_X + FAR_AWAY_PX);

        assertFalse(PauseButtonPress.consumeClickAfterOptions());
    }

    @Test
    public void treatsALaterClickAfterTheHoldAsAClick() {
        touchDown();
        PauseButtonPress.onButtonTouched();
        waitFor(ViewConfiguration.getLongPressTimeout() + SHORT_PRESS_MS);
        touch(MotionEvent.ACTION_UP, TOUCH_X);
        waitFor(LONG_AFTER_RELEASE_MS);

        assertFalse(PauseButtonPress.consumeClickAfterOptions());
    }

    @Test
    public void wrapsTheWindowCallbackOnce() {
        final Window.Callback first = this.window.getCallback();

        PauseButtonPress.attach(this.activity);

        assertSame(first, this.window.getCallback());
    }

    private void touchDown() {
        this.downTime = SystemClock.uptimeMillis();
        touch(MotionEvent.ACTION_DOWN, TOUCH_X);
    }

    private void touch(int action, float x) {
        this.window.getCallback()
            .dispatchTouchEvent(MotionEvent.obtain(this.downTime, SystemClock.uptimeMillis(), action, x, TOUCH_Y, 0));
    }

    private static int optionsOpenAttempts() {
        int count = 0;
        for (ShadowLog.LogItem item : ShadowLog.getLogsForTag(VpnSettings.LOG_TAG)) {
            if (PauseVpn.NO_OPTIONS_HOST.equals(item.msg)) {
                count++;
            }
        }
        return count;
    }

    private static void waitFor(long millis) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(millis));
    }

}
