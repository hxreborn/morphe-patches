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
package app.hxreborn.extension.deepseek.swipe;

import org.junit.Assert;
import org.junit.Test;

public final class EdgeSwipeDetectorTest {

    private static final int SCREEN_WIDTH_PX = 1080;

    private static final float DENSITY = 3f;

    private static final int GESTURE_INSET_PX = 90;

    private static final int TOUCH_SLOP_PX = 24;

    private static final int MIN_FLING_VELOCITY_PX = 300;

    private static final long LONG_PRESS_MS = 400L;

    private static final float EDGE_BAND_START_PX = SCREEN_WIDTH_PX - EdgeSwipeDetector.EDGE_BAND_DP * DENSITY;

    private static final float START_X = 900f;

    private static final float START_Y = 1200f;

    private static final float ACCEPTED_END_X = 500f;

    private static final long ACCEPTED_DURATION_MS = 200L;

    private static EdgeSwipeDetector detector() {
        return new EdgeSwipeDetector(new SwipeMetrics(SCREEN_WIDTH_PX, DENSITY, GESTURE_INSET_PX, TOUCH_SLOP_PX,
                MIN_FLING_VELOCITY_PX, LONG_PRESS_MS));
    }

    private static EdgeSwipeDetector detectorAfterDownAt(float x) {
        EdgeSwipeDetector detector = detector();
        detector.down(x, START_Y, 0L);
        return detector;
    }

    @Test
    public void acceptFastLeftStrokeFromTheEdgeBand() {
        EdgeSwipeDetector detector = detectorAfterDownAt(START_X);
        detector.move(700f, START_Y);

        Assert.assertTrue(detector.up(ACCEPTED_END_X, START_Y, ACCEPTED_DURATION_MS));
    }

    @Test
    public void ignoreStartLeftOfTheEdgeBand() {
        EdgeSwipeDetector detector = detectorAfterDownAt(EDGE_BAND_START_PX - 1f);

        Assert.assertFalse(detector.isTracking());
        Assert.assertFalse(detector.up(100f, START_Y, ACCEPTED_DURATION_MS));
    }

    @Test
    public void acceptStartAtTheEdgeBandBoundary() {
        Assert.assertTrue(detectorAfterDownAt(EDGE_BAND_START_PX).isTracking());
    }

    @Test
    public void ignoreStartInsideTheSystemGestureInset() {
        Assert.assertFalse(detectorAfterDownAt(SCREEN_WIDTH_PX - GESTURE_INSET_PX).isTracking());
        Assert.assertTrue(detectorAfterDownAt(SCREEN_WIDTH_PX - GESTURE_INSET_PX - 1f).isTracking());
    }

    @Test
    public void cancelWhenFingerMovesRight() {
        EdgeSwipeDetector detector = detectorAfterDownAt(START_X);
        detector.move(START_X + TOUCH_SLOP_PX + 1f, START_Y);

        Assert.assertFalse(detector.isTracking());
    }

    @Test
    public void cancelOnVerticalTravelBeyondTheTouchSlop() {
        EdgeSwipeDetector detector = detectorAfterDownAt(START_X);
        detector.move(START_X - 10f, START_Y + TOUCH_SLOP_PX + 1f);

        Assert.assertFalse(detector.isTracking());
    }

    @Test
    public void keepTrackingDiagonalStrokeWithHorizontalDominance() {
        EdgeSwipeDetector detector = detectorAfterDownAt(START_X);
        detector.move(START_X - 200f, START_Y + 60f);

        Assert.assertTrue(detector.isTracking());
        Assert.assertTrue(detector.up(ACCEPTED_END_X, START_Y + 60f, ACCEPTED_DURATION_MS));
    }

    @Test
    public void rejectShortTravel() {
        EdgeSwipeDetector detector = detectorAfterDownAt(START_X);
        float shortEndX = START_X - TOUCH_SLOP_PX * EdgeSwipeDetector.MIN_TRAVEL_SLOP_FACTOR + 1f;

        Assert.assertFalse(detector.up(shortEndX, START_Y, 50L));
    }

    @Test
    public void rejectSlowStrokeBelowTheFlingVelocity() {
        EdgeSwipeDetector detector = detectorAfterDownAt(START_X);

        Assert.assertFalse(detector.up(ACCEPTED_END_X, START_Y, LONG_PRESS_MS - 1L));
    }

    @Test
    public void rejectStrokeHeldPastTheLongPressTimeout() {
        EdgeSwipeDetector detector = detectorAfterDownAt(START_X);

        Assert.assertFalse(detector.up(ACCEPTED_END_X, START_Y, LONG_PRESS_MS));
    }

    @Test
    public void rejectStrokeWithNoElapsedTime() {
        EdgeSwipeDetector detector = detectorAfterDownAt(START_X);

        Assert.assertFalse(detector.up(ACCEPTED_END_X, START_Y, 0L));
    }

    @Test
    public void rejectVerticallyDominantEndPoint() {
        EdgeSwipeDetector detector = detectorAfterDownAt(START_X);

        Assert.assertFalse(detector.up(ACCEPTED_END_X, START_Y + 250f, ACCEPTED_DURATION_MS));
    }

    @Test
    public void acceptOnlyOnceForOneStroke() {
        EdgeSwipeDetector detector = detectorAfterDownAt(START_X);

        Assert.assertTrue(detector.up(ACCEPTED_END_X, START_Y, ACCEPTED_DURATION_MS));
        Assert.assertFalse(detector.up(ACCEPTED_END_X, START_Y, ACCEPTED_DURATION_MS));
    }

}
