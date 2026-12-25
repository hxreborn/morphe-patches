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

public final class PullTrackerTest {

    private static final int VIEWPORT_PX = 2100;

    private static final int SHORT_VIEWPORT_PX = 900;

    private static final float DENSITY = 3f;

    private static final int TOUCH_SLOP_PX = 24;

    private static final long LONG_PRESS_MS = 400L;

    private static final float X = 500f;

    private static final float START_Y = 1800f;

    private static final float LONG_PULL_Y = 700f;

    private static final long SLOW_MS = 500L;

    private static PullTracker pulling(int viewportPx) {
        PullTracker tracker = new PullTracker(viewportPx, DENSITY, TOUCH_SLOP_PX, LONG_PRESS_MS);
        tracker.down(X, START_Y, 0L);
        tracker.move(X, START_Y - 30f, 20L, true);
        tracker.listDragged();
        return tracker;
    }

    private static boolean isReady(PullTracker tracker, long timeMs) {
        tracker.updateReady(timeMs);
        return tracker.isReady();
    }

    @Test
    public void becomeReadyAfterLongPullAtTheListEnd() {
        PullTracker tracker = pulling(VIEWPORT_PX);
        tracker.move(X, LONG_PULL_Y, SLOW_MS, true);

        Assert.assertTrue(isReady(tracker, SLOW_MS));
    }

    @Test
    public void keepShortPullUnready() {
        PullTracker tracker = pulling(VIEWPORT_PX);
        tracker.move(X, START_Y - 500f, SLOW_MS, true);

        Assert.assertTrue(tracker.progress() > 0f);
        Assert.assertFalse(isReady(tracker, SLOW_MS));
    }

    @Test
    public void loseReadinessWhenPulledBack() {
        PullTracker tracker = pulling(VIEWPORT_PX);
        tracker.move(X, LONG_PULL_Y, SLOW_MS, true);
        tracker.move(X, START_Y - 200f, SLOW_MS + 100L, true);

        Assert.assertFalse(isReady(tracker, SLOW_MS + 100L));
    }

    @Test
    public void ignoreFlingUntilTheFingerSettles() {
        PullTracker tracker = pulling(VIEWPORT_PX);
        tracker.move(X, START_Y - 600f, 170L, true);
        tracker.move(X, LONG_PULL_Y, 300L, true);

        Assert.assertTrue(tracker.progress() >= 1f);
        Assert.assertFalse(isReady(tracker, 300L));
        Assert.assertTrue(isReady(tracker, 300L + PullTracker.SETTLE_MS));
    }

    @Test
    public void keepReadinessWhenReleasedWithAnUpwardFlick() {
        PullTracker tracker = pulling(VIEWPORT_PX);
        tracker.move(X, LONG_PULL_Y, SLOW_MS, true);
        Assert.assertTrue(isReady(tracker, SLOW_MS));

        tracker.move(X, LONG_PULL_Y - 200f, SLOW_MS + 16L, true);
        Assert.assertTrue(isReady(tracker, SLOW_MS + 16L));
    }

    @Test
    public void countOnlyTravelPastTheListEnd() {
        PullTracker tracker = pulling(VIEWPORT_PX);
        tracker.move(X, LONG_PULL_Y, SLOW_MS, false);
        Assert.assertEquals(0f, tracker.progress(), 0f);

        tracker.move(X, LONG_PULL_Y - 100f, SLOW_MS + 300L, true);
        Assert.assertFalse(isReady(tracker, SLOW_MS + 300L));
    }

    @Test
    public void keepPullWhileNewTextMovesTheListEnd() {
        PullTracker tracker = pulling(VIEWPORT_PX);
        tracker.move(X, LONG_PULL_Y, SLOW_MS, true);
        tracker.move(X, LONG_PULL_Y - 50f, SLOW_MS + 100L, false);
        tracker.move(X, LONG_PULL_Y - 60f, SLOW_MS + 200L, true);

        Assert.assertTrue(isReady(tracker, SLOW_MS + 200L));
    }

    @Test
    public void keepHeldPullReadyWhenNewTextArrives() {
        PullTracker tracker = pulling(VIEWPORT_PX);
        tracker.move(X, LONG_PULL_Y, SLOW_MS, true);
        tracker.move(X, LONG_PULL_Y + 1f, SLOW_MS + 100L, false);

        Assert.assertTrue(isReady(tracker, SLOW_MS + 100L));
    }

    @Test
    public void restartPullAfterScrollingBackPastItsOrigin() {
        PullTracker tracker = pulling(VIEWPORT_PX);
        tracker.move(X, LONG_PULL_Y, SLOW_MS, true);
        tracker.move(X, START_Y, SLOW_MS + 500L, false);
        tracker.move(X, LONG_PULL_Y, SLOW_MS + 1000L, false);
        Assert.assertEquals(0f, tracker.progress(), 0f);

        tracker.move(X, LONG_PULL_Y - 100f, SLOW_MS + 1100L, true);
        Assert.assertTrue(tracker.progress() > 0f);
    }

    @Test
    public void ignoreDragOutsideTheMessageList() {
        PullTracker tracker = new PullTracker(VIEWPORT_PX, DENSITY, TOUCH_SLOP_PX, LONG_PRESS_MS);
        tracker.down(X, START_Y, 0L);
        tracker.move(X, START_Y - 30f, 20L, true);
        tracker.move(X, LONG_PULL_Y, SLOW_MS, true);

        Assert.assertEquals(0f, tracker.progress(), 0f);
        Assert.assertFalse(isReady(tracker, SLOW_MS));
    }

    @Test
    public void cancelSidewaysAndDownwardDrags() {
        PullTracker sideways = new PullTracker(VIEWPORT_PX, DENSITY, TOUCH_SLOP_PX, LONG_PRESS_MS);
        sideways.down(X, START_Y, 0L);
        boolean sidewaysFollowed = sideways.move(X - 60f, START_Y - 40f, 20L, true);
        PullTracker downward = new PullTracker(VIEWPORT_PX, DENSITY, TOUCH_SLOP_PX, LONG_PRESS_MS);
        downward.down(X, START_Y, 0L);
        boolean downwardFollowed = downward.move(X, START_Y + 30f, 20L, true);

        Assert.assertFalse(sidewaysFollowed);
        Assert.assertFalse(downwardFollowed);
    }

    @Test
    public void cancelDragThatFollowsLongPress() {
        PullTracker tracker = new PullTracker(VIEWPORT_PX, DENSITY, TOUCH_SLOP_PX, LONG_PRESS_MS);
        tracker.down(X, START_Y, 0L);
        tracker.move(X, START_Y - 2f, 100L, true);

        Assert.assertFalse(tracker.move(X, START_Y - 60f, LONG_PRESS_MS, true));
    }

    @Test
    public void becomeReadyWithinShortLandscapeList() {
        PullTracker tracker = pulling(SHORT_VIEWPORT_PX);
        tracker.move(X, START_Y - 30f - SHORT_VIEWPORT_PX * 0.42f, SLOW_MS, true);

        Assert.assertTrue(isReady(tracker, SLOW_MS));
    }

}
