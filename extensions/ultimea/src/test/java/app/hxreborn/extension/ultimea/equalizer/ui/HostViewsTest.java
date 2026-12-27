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
package app.hxreborn.extension.ultimea.equalizer.ui;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import android.app.Activity;
import android.os.Looper;
import android.view.MotionEvent;
import android.widget.Button;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 31)
public class HostViewsTest {

    @Test
    public void cancelledPressChangesNothing() {
        AtomicInteger steps = new AtomicInteger();
        Button button = repeating(steps);

        touch(button, MotionEvent.ACTION_DOWN);
        touch(button, MotionEvent.ACTION_CANCEL);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1));

        Assert.assertEquals(0, steps.get());
    }

    @Test
    public void tapStepsOnceOnRelease() {
        AtomicInteger steps = new AtomicInteger();
        Button button = repeating(steps);

        touch(button, MotionEvent.ACTION_DOWN);
        Assert.assertEquals(0, steps.get());
        touch(button, MotionEvent.ACTION_UP);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1));

        Assert.assertEquals(1, steps.get());
    }

    @Test
    public void holdRepeatsAndReleaseAddsNoStep() {
        AtomicInteger steps = new AtomicInteger();
        Button button = repeating(steps);

        touch(button, MotionEvent.ACTION_DOWN);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500));
        touch(button, MotionEvent.ACTION_UP);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1));

        Assert.assertEquals(2, steps.get());
    }

    private static Button repeating(AtomicInteger steps) {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        HostViews views = new HostViews(activity);
        Button button = views.button("+");
        views.repeat(button, steps::incrementAndGet);
        activity.setContentView(button);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        return button;
    }

    private static void touch(Button button, int action) {
        MotionEvent event = MotionEvent.obtain(0, 0, action, 0, 0, 0);
        button.dispatchTouchEvent(event);
        event.recycle();
    }

}
