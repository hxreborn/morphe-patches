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

package app.hxreborn.extension.shared.patchesmenu.update;

import org.junit.Assert;
import org.junit.Test;

public class CheckPolicyTest {

    private static final long NOW_WALL_MS = 1_700_000_000_000L;

    private static final long NOW_ELAPSED_MS = 500_000_000L;

    @Test
    public void neverCheckedAllowsBothTriggers() {
        Assert.assertEquals(CheckDecision.ALLOW, decide(CheckTrigger.AUTOMATIC, CheckAttempts.never(), 0, 0));
        Assert.assertEquals(CheckDecision.ALLOW, decide(CheckTrigger.MANUAL, CheckAttempts.never(), 0, 0));
    }

    @Test
    public void automaticCheckWaitsOneDay() {
        CheckAttempts record = checkedAgo(CheckPolicy.AUTOMATIC_INTERVAL_MS - 1, CheckPolicy.AUTOMATIC_INTERVAL_MS - 1);
        Assert.assertEquals(CheckDecision.THROTTLED, decide(CheckTrigger.AUTOMATIC, record, 0, 0));
        record = checkedAgo(CheckPolicy.AUTOMATIC_INTERVAL_MS, CheckPolicy.AUTOMATIC_INTERVAL_MS);
        Assert.assertEquals(CheckDecision.ALLOW, decide(CheckTrigger.AUTOMATIC, record, 0, 0));
    }

    @Test
    public void automaticChangelogCheckWaitsFiveMinutes() {
        CheckAttempts record = new CheckAttempts(NOW_WALL_MS - CheckPolicy.CHANGELOG_INTERVAL_MS + 1,
                CheckAttempts.NEVER_MS, 0, CheckAttempts.NEVER_MS);
        Assert.assertEquals(CheckDecision.THROTTLED, CheckPolicy.decide(PublishedFile.CHANGELOG, CheckTrigger.AUTOMATIC,
                record, CheckAttempts.NEVER_MS, NOW_WALL_MS, NOW_ELAPSED_MS));
        record = new CheckAttempts(NOW_WALL_MS - CheckPolicy.CHANGELOG_INTERVAL_MS, CheckAttempts.NEVER_MS, 0,
                CheckAttempts.NEVER_MS);
        Assert.assertEquals(CheckDecision.ALLOW, CheckPolicy.decide(PublishedFile.CHANGELOG, CheckTrigger.AUTOMATIC,
                record, CheckAttempts.NEVER_MS, NOW_WALL_MS, NOW_ELAPSED_MS));
    }

    @Test
    public void manualCheckWaitsFiveMinutes() {
        CheckAttempts record = checkedAgo(CheckPolicy.MANUAL_INTERVAL_MS - 1, CheckPolicy.MANUAL_INTERVAL_MS - 1);
        Assert.assertEquals(CheckDecision.THROTTLED, decide(CheckTrigger.MANUAL, record, 0, 0));
        record = checkedAgo(CheckPolicy.MANUAL_INTERVAL_MS, CheckPolicy.MANUAL_INTERVAL_MS);
        Assert.assertEquals(CheckDecision.ALLOW, decide(CheckTrigger.MANUAL, record, 0, 0));
    }

    @Test
    public void checkTimeInTheFutureCountsAsStale() {
        CheckAttempts record = new CheckAttempts(NOW_WALL_MS + CheckPolicy.DAY_MS, NOW_ELAPSED_MS - CheckPolicy.HOUR_MS,
                0, CheckAttempts.NEVER_MS);
        Assert.assertEquals(CheckDecision.ALLOW, decide(CheckTrigger.AUTOMATIC, record, 0, 0));
    }

    @Test
    public void elapsedFloorStopsBurstsWhenTheWallClockMovedBack() {
        CheckAttempts record = new CheckAttempts(NOW_WALL_MS + CheckPolicy.DAY_MS,
                NOW_ELAPSED_MS - CheckPolicy.BURST_FLOOR_MS + 1, 0, CheckAttempts.NEVER_MS);
        Assert.assertEquals(CheckDecision.THROTTLED, decide(CheckTrigger.MANUAL, record, 0, 0));
    }

    @Test
    public void elapsedTimeFromAnEarlierBootIsIgnored() {
        CheckAttempts record = new CheckAttempts(NOW_WALL_MS - CheckPolicy.DAY_MS, NOW_ELAPSED_MS + CheckPolicy.HOUR_MS,
                0, CheckAttempts.NEVER_MS);
        Assert.assertEquals(CheckDecision.ALLOW, decide(CheckTrigger.AUTOMATIC, record, 0, 0));
    }

    @Test
    public void backoffBlocksAutomaticChecksOnly() {
        CheckAttempts record = new CheckAttempts(CheckAttempts.NEVER_MS, CheckAttempts.NEVER_MS, 1,
                NOW_WALL_MS + CheckPolicy.MINUTE_MS);
        Assert.assertEquals(CheckDecision.BACKED_OFF, decide(CheckTrigger.AUTOMATIC, record, 0, 0));
        Assert.assertEquals(CheckDecision.ALLOW, decide(CheckTrigger.MANUAL, record, 0, 0));
    }

    @Test
    public void manualCheckAfterAFailureIsAllowedOnceTheFloorPassed() {
        CheckAttempts record = failedAgo(CheckPolicy.BURST_FLOOR_MS + 1_000L);
        Assert.assertEquals(CheckDecision.ALLOW, decide(CheckTrigger.MANUAL, record, 0, 0));
    }

    @Test
    public void manualCheckInsideTheFloorAfterAFailureIsThrottled() {
        CheckAttempts record = failedAgo(CheckPolicy.BURST_FLOOR_MS - 1);
        Assert.assertEquals(CheckDecision.THROTTLED, decide(CheckTrigger.MANUAL, record, 0, 0));
    }

    @Test
    public void serverBlockRefusesManualChecks() {
        CheckAttempts record = failedAgo(CheckPolicy.BURST_FLOOR_MS + 1_000L);
        long serverBlockedUntil = NOW_WALL_MS + CheckPolicy.HOUR_MS;
        Assert.assertEquals(CheckDecision.BACKED_OFF, CheckPolicy.decide(PublishedFile.BUNDLE, CheckTrigger.MANUAL,
                record, serverBlockedUntil, NOW_WALL_MS, NOW_ELAPSED_MS));
        Assert.assertEquals(CheckPolicy.HOUR_MS, CheckPolicy.remainingMs(PublishedFile.BUNDLE, CheckTrigger.MANUAL,
                record, serverBlockedUntil, NOW_WALL_MS, NOW_ELAPSED_MS));
    }

    @Test
    public void manualRemainingTimeIgnoresTheBackoff() {
        CheckAttempts record = failedAgo(CheckPolicy.BURST_FLOOR_MS - 1_000L);
        Assert.assertEquals(1_000L, CheckPolicy.remainingMs(PublishedFile.BUNDLE, CheckTrigger.MANUAL, record,
                CheckAttempts.NEVER_MS, NOW_WALL_MS, NOW_ELAPSED_MS));
    }

    @Test
    public void backoffMoreThanADayAwayCountsAsStale() {
        CheckAttempts record = new CheckAttempts(CheckAttempts.NEVER_MS, CheckAttempts.NEVER_MS, 1,
                NOW_WALL_MS + CheckPolicy.DAY_MS + 1);
        Assert.assertEquals(CheckDecision.ALLOW, decide(CheckTrigger.AUTOMATIC, record, 0, 0));
    }

    @Test
    public void automaticCheckAfterAFailureIsBackedOff() {
        CheckAttempts record = failedAgo(CheckPolicy.BURST_FLOOR_MS + 1_000L);
        Assert.assertEquals(CheckDecision.BACKED_OFF, decide(CheckTrigger.AUTOMATIC, record, 0, 0));
    }

    @Test
    public void backoffStartsAtFifteenMinutesAndDoubles() {
        Assert.assertEquals(NOW_WALL_MS + 15 * CheckPolicy.MINUTE_MS, CheckPolicy.blockedUntil(NOW_WALL_MS, 1, -1));
        Assert.assertEquals(NOW_WALL_MS + 30 * CheckPolicy.MINUTE_MS, CheckPolicy.blockedUntil(NOW_WALL_MS, 2, -1));
        Assert.assertEquals(NOW_WALL_MS + 60 * CheckPolicy.MINUTE_MS, CheckPolicy.blockedUntil(NOW_WALL_MS, 3, -1));
    }

    @Test
    public void backoffStopsAtOneDay() {
        Assert.assertEquals(NOW_WALL_MS + CheckPolicy.DAY_MS, CheckPolicy.blockedUntil(NOW_WALL_MS, 9, -1));
        Assert.assertEquals(NOW_WALL_MS + CheckPolicy.DAY_MS,
                CheckPolicy.blockedUntil(NOW_WALL_MS, Integer.MAX_VALUE, -1));
    }

    @Test
    public void retryAfterLongerThanBackoffWins() {
        Assert.assertEquals(NOW_WALL_MS + 2 * CheckPolicy.HOUR_MS,
                CheckPolicy.blockedUntil(NOW_WALL_MS, 1, 2 * 60 * 60));
    }

    @Test
    public void retryAfterIsCappedAtOneDay() {
        Assert.assertEquals(NOW_WALL_MS + CheckPolicy.DAY_MS, CheckPolicy.blockedUntil(NOW_WALL_MS, 1, Long.MAX_VALUE));
    }

    private static CheckAttempts failedAgo(long elapsedAgoMs) {
        return new CheckAttempts(CheckAttempts.NEVER_MS, NOW_ELAPSED_MS - elapsedAgoMs, 1,
                NOW_WALL_MS + CheckPolicy.BASE_BACKOFF_MS - elapsedAgoMs);
    }

    private static CheckAttempts checkedAgo(long wallAgoMs, long elapsedAgoMs) {
        return new CheckAttempts(NOW_WALL_MS - wallAgoMs, NOW_ELAPSED_MS - elapsedAgoMs, 0, CheckAttempts.NEVER_MS);
    }

    private static CheckDecision decide(CheckTrigger trigger, CheckAttempts record, long wallOffsetMs,
            long elapsedOffsetMs) {
        return CheckPolicy.decide(PublishedFile.BUNDLE, trigger, record, CheckAttempts.NEVER_MS,
                NOW_WALL_MS + wallOffsetMs, NOW_ELAPSED_MS + elapsedOffsetMs);
    }

}
