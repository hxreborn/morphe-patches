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

final class CheckPolicy {

    static final long MILLIS_PER_SECOND = 1000L;

    static final long MINUTE_MS = 60L * MILLIS_PER_SECOND;

    static final long HOUR_MS = 60L * MINUTE_MS;

    static final long DAY_MS = 24L * HOUR_MS;

    static final long AUTOMATIC_INTERVAL_MS = DAY_MS;

    static final long CHANGELOG_INTERVAL_MS = 5L * MINUTE_MS;

    static final long MANUAL_INTERVAL_MS = 30L * MILLIS_PER_SECOND;

    static final long BURST_FLOOR_MS = MANUAL_INTERVAL_MS;

    static final long BASE_BACKOFF_MS = 15L * MINUTE_MS;

    static final long MAX_BACKOFF_MS = DAY_MS;

    private static final int MAX_BACKOFF_SHIFT = 7;

    private CheckPolicy() {
    }

    static CheckDecision decide(PublishedFile file, CheckTrigger trigger, CheckAttempts record,
            long serverBlockedUntilWallMs, long nowWallMs, long nowElapsedMs) {
        long untilBlocked = blockedFor(trigger, record, serverBlockedUntilWallMs, nowWallMs);
        if (untilBlocked > 0 && untilBlocked <= MAX_BACKOFF_MS) {
            return CheckDecision.BACKED_OFF;
        }
        long sinceAttempt = nowElapsedMs - record.attemptElapsedMs;
        if (record.attemptElapsedMs >= 0 && sinceAttempt >= 0 && sinceAttempt < BURST_FLOOR_MS) {
            return CheckDecision.THROTTLED;
        }
        long sinceCheck = nowWallMs - record.checkedWallMs;
        if (record.checkedWallMs < 0 || sinceCheck < 0) {
            return CheckDecision.ALLOW;
        }
        long interval = intervalMs(file, trigger);
        return (sinceCheck >= interval) ? CheckDecision.ALLOW : CheckDecision.THROTTLED;
    }

    static long remainingMs(PublishedFile file, CheckTrigger trigger, CheckAttempts record,
            long serverBlockedUntilWallMs, long nowWallMs, long nowElapsedMs) {
        long untilBlocked = blockedFor(trigger, record, serverBlockedUntilWallMs, nowWallMs);
        if (untilBlocked > 0 && untilBlocked <= MAX_BACKOFF_MS) {
            return untilBlocked;
        }
        long remaining = 0;
        long sinceAttempt = nowElapsedMs - record.attemptElapsedMs;
        if (record.attemptElapsedMs >= 0 && sinceAttempt >= 0) {
            remaining = Math.max(remaining, BURST_FLOOR_MS - sinceAttempt);
        }
        long sinceCheck = nowWallMs - record.checkedWallMs;
        if (record.checkedWallMs >= 0 && sinceCheck >= 0) {
            long interval = intervalMs(file, trigger);
            remaining = Math.max(remaining, interval - sinceCheck);
        }
        return remaining;
    }

    private static long intervalMs(PublishedFile file, CheckTrigger trigger) {
        return (trigger == CheckTrigger.MANUAL) ? MANUAL_INTERVAL_MS : file.automaticIntervalMs;
    }

    private static long blockedFor(CheckTrigger trigger, CheckAttempts record, long serverBlockedUntilWallMs,
            long nowWallMs) {
        long blockedUntilWallMs = (trigger == CheckTrigger.MANUAL) ? serverBlockedUntilWallMs
                : record.blockedUntilWallMs;
        return blockedUntilWallMs - nowWallMs;
    }

    static long blockedUntil(long nowWallMs, int failures, long retryAfterSeconds) {
        int shift = Math.min(Math.max(failures - 1, 0), MAX_BACKOFF_SHIFT);
        long delay = Math.min(BASE_BACKOFF_MS << shift, MAX_BACKOFF_MS);
        if (retryAfterSeconds > 0) {
            delay = Math.max(delay, retryAfterMs(retryAfterSeconds));
        }
        return nowWallMs + delay;
    }

    static long retryAfterUntil(long nowWallMs, long retryAfterSeconds) {
        return (retryAfterSeconds > 0) ? nowWallMs + retryAfterMs(retryAfterSeconds) : CheckAttempts.NEVER_MS;
    }

    private static long retryAfterMs(long retryAfterSeconds) {
        return Math.min(retryAfterSeconds, MAX_BACKOFF_MS / MILLIS_PER_SECOND) * MILLIS_PER_SECOND;
    }

}
