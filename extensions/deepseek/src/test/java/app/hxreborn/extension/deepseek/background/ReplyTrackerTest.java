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
package app.hxreborn.extension.deepseek.background;

import org.junit.Assert;
import org.junit.Test;

public final class ReplyTrackerTest {

    private static final Object FIRST_STREAM = new Object();

    private static final Object SECOND_STREAM = new Object();

    @Test
    public void reportLeavingWhenTheLastActivityStops() {
        ReplyTracker tracker = new ReplyTracker();
        tracker.activityStarted();

        Assert.assertTrue(tracker.activityStopped(false));
        Assert.assertTrue(tracker.isInBackground());
    }

    @Test
    public void ignoreAStopForAConfigurationChange() {
        ReplyTracker tracker = new ReplyTracker();
        tracker.activityStarted();

        Assert.assertFalse(tracker.activityStopped(true));
    }

    @Test
    public void stayInForegroundWhileAnotherActivityIsStarted() {
        ReplyTracker tracker = new ReplyTracker();
        tracker.activityStarted();
        tracker.activityStarted();

        Assert.assertFalse(tracker.activityStopped(false));
        Assert.assertFalse(tracker.isInBackground());
    }

    @Test
    public void reportReturningOnlyForTheFirstStartedActivity() {
        ReplyTracker tracker = new ReplyTracker();

        Assert.assertTrue(tracker.activityStarted());
        Assert.assertFalse(tracker.activityStarted());
    }

    @Test
    public void keepStreamsUntilEveryOneEnds() {
        ReplyTracker tracker = new ReplyTracker();
        tracker.streamStarted(FIRST_STREAM);
        tracker.streamStarted(SECOND_STREAM);

        Assert.assertFalse(tracker.streamEnded(FIRST_STREAM));
        Assert.assertTrue(tracker.hasStreams());
        Assert.assertTrue(tracker.streamEnded(SECOND_STREAM));
        Assert.assertFalse(tracker.hasStreams());
    }

    @Test
    public void ignoreAnEndForAnUnknownStream() {
        ReplyTracker tracker = new ReplyTracker();

        Assert.assertTrue(tracker.streamEnded(FIRST_STREAM));
    }

    @Test
    public void neverCountBelowZeroActivities() {
        ReplyTracker tracker = new ReplyTracker();
        tracker.activityStopped(false);

        Assert.assertTrue(tracker.activityStarted());
    }

}
