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
package app.hxreborn.extension.deepseek.swipe;

import org.junit.Assert;
import org.junit.Test;

public final class SwipeConflictTest {

    private static final int SCREEN_WIDTH_PX = 1080;

    private static final int VIEWPORT_PX = 2100;

    private static final float DENSITY = 3f;

    private static final int TOUCH_SLOP_PX = 24;

    private static final int MIN_FLING_VELOCITY_PX = 150;

    private static final long LONG_PRESS_MS = 400L;

    private static final float START_X = 1000f;

    private static final float START_Y = 1900f;

    private static final int STEPS = 30;

    private static final long STEP_MS = 13L;

    private static final long HELD_MS = 5L * PullTracker.SETTLE_MS;

    private static final int LAST_ANGLE = 90;

    private static float x(int angle, float travel) {
        return START_X - (float) Math.cos(Math.toRadians(angle)) * travel;
    }

    private static float y(int angle, float travel) {
        return START_Y - (float) Math.sin(Math.toRadians(angle)) * travel;
    }

    private static boolean opensSettings(int angle, float travel) {
        EdgeSwipeDetector detector = new EdgeSwipeDetector(
                new SwipeMetrics(SCREEN_WIDTH_PX, DENSITY, 0, TOUCH_SLOP_PX, MIN_FLING_VELOCITY_PX, LONG_PRESS_MS));
        detector.down(START_X, START_Y, 0L);
        for (int step = 1; step <= STEPS; step++) {
            detector.move(x(angle, travel * step / STEPS), y(angle, travel * step / STEPS));
        }
        return detector.up(x(angle, travel), y(angle, travel), STEPS * STEP_MS);
    }

    private static boolean startsNewChat(int angle, float travel) {
        PullTracker tracker = new PullTracker(VIEWPORT_PX, DENSITY, TOUCH_SLOP_PX, LONG_PRESS_MS);
        tracker.down(START_X, START_Y, 0L);
        for (int step = 1; step <= STEPS; step++) {
            float moved = travel * step / STEPS;
            if (!tracker.move(x(angle, moved), y(angle, moved), step * STEP_MS, true)) {
                return false;
            }
            tracker.listDragged();
        }
        tracker.updateReady(STEPS * STEP_MS + HELD_MS);
        return tracker.isReady();
    }

    @Test
    public void neverOpenSettingsAndANewChatWithOneSwipe() {
        for (int angle = 0; angle <= LAST_ANGLE; angle++) {
            for (float travel : new float[] { 400f, 700f, 1000f, 1500f }) {
                Assert.assertFalse("Both at " + angle + " degrees",
                        opensSettings(angle, travel) && startsNewChat(angle, travel));
            }
        }
    }

    @Test
    public void openSettingsWithAHorizontalSwipe() {
        Assert.assertTrue(opensSettings(0, 700f));
        Assert.assertFalse(startsNewChat(0, 700f));
    }

    @Test
    public void startANewChatWithAVerticalSwipe() {
        Assert.assertTrue(startsNewChat(LAST_ANGLE, 1500f));
        Assert.assertFalse(opensSettings(LAST_ANGLE, 1500f));
    }

}
