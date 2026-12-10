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

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.time.Duration;

import android.app.Activity;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.Window;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowSystemClock;

@RunWith(RobolectricTestRunner.class)
public final class PauseButtonPressTest {

    private static final float TOUCH_X = 10f;

    private static final float TOUCH_Y = 20f;

    private static final long SHORT_PRESS_MS = 50L;

    private Activity activity;

    private Window window;

    @Before
    public void attachToActivity() {
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
        PauseButtonPress.attach(this.activity);
        this.window = this.activity.getWindow();
        PauseButtonPress.isLongPress();
    }

    @Test
    public void reportsAPressHeldPastTheLongPressTimeout() {
        press(ViewConfiguration.getLongPressTimeout() + SHORT_PRESS_MS);

        assertTrue(PauseButtonPress.isLongPress());
    }

    @Test
    public void reportsAShortTapAsATap() {
        press(SHORT_PRESS_MS);

        assertFalse(PauseButtonPress.isLongPress());
    }

    @Test
    public void reportsAClickWithoutARecentReleaseAsATap() {
        press(ViewConfiguration.getLongPressTimeout() + SHORT_PRESS_MS);
        ShadowSystemClock.advanceBy(Duration.ofSeconds(5));

        assertFalse(PauseButtonPress.isLongPress());
    }

    @Test
    public void wrapsTheWindowCallbackOnce() {
        final Window.Callback first = this.window.getCallback();

        PauseButtonPress.attach(this.activity);

        assertSame(first, this.window.getCallback());
    }

    private void press(long durationMs) {
        final long downTime = SystemClock.uptimeMillis();
        this.window.getCallback()
            .dispatchTouchEvent(MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, TOUCH_X, TOUCH_Y, 0));
        ShadowSystemClock.advanceBy(Duration.ofMillis(durationMs));
        final long upTime = SystemClock.uptimeMillis();
        this.window.getCallback()
            .dispatchTouchEvent(MotionEvent.obtain(downTime, upTime, MotionEvent.ACTION_UP, TOUCH_X, TOUCH_Y, 0));
    }

}
