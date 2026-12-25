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
package hx.util;

import android.os.SystemClock;

public final class PlayBudget {

    public static final long TOTAL_MS = 12000L;

    public static final long LIMITS_AND_FILES_RESERVE_MS = 7000L;

    public static final long FILES_RESERVE_MS = 5000L;

    public static final long TV_RESERVE_MS = 2500L;

    private static final ThreadLocal<Long> DEADLINE_MS = new ThreadLocal<>();

    private PlayBudget() {
    }

    public static void start() {
        DEADLINE_MS.set(SystemClock.elapsedRealtime() + TOTAL_MS);
    }

    public static void startIfAbsent() {
        if (DEADLINE_MS.get() == null) {
            start();
        }
    }

    public static void end() {
        DEADLINE_MS.remove();
    }

    public static long remainingMs(long routeLimitMs, long reservedMs) {
        Long deadlineMs = DEADLINE_MS.get();
        if (deadlineMs == null) {
            return routeLimitMs;
        }
        long unreservedMs = deadlineMs - SystemClock.elapsedRealtime() - reservedMs;
        return Math.max(0, Math.min(routeLimitMs, unreservedMs));
    }

}
