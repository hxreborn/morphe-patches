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
package app.hxreborn.extension.deepseek.localapi.host;

import java.util.concurrent.Callable;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

final class RequestTimer {

    private static final long DEFAULT_TOTAL_MS = 600_000L;

    private static final long DEFAULT_SILENCE_MS = 120_000L;

    private static final long DEFAULT_STEP_MS = 30_000L;

    private static final long DEFAULT_CLEANUP_STEP_MS = 15_000L;

    private static final long IDLE_THREAD_MS = 10_000L;

    final long totalMs;

    final long silenceMs;

    final long stepMs;

    final long cleanupStepMs;

    private final ScheduledThreadPoolExecutor timer;

    RequestTimer(long totalMs, long silenceMs, long stepMs, long cleanupStepMs) {
        this.totalMs = totalMs;
        this.silenceMs = silenceMs;
        this.stepMs = stepMs;
        this.cleanupStepMs = cleanupStepMs;
        this.timer = new ScheduledThreadPoolExecutor(1, (task) -> BackgroundThreads.create("hx-local-api-timer", task));
        this.timer.setRemoveOnCancelPolicy(true);
        this.timer.setKeepAliveTime(IDLE_THREAD_MS, TimeUnit.MILLISECONDS);
        this.timer.allowCoreThreadTimeOut(true);
    }

    static RequestTimer withDefaultLimits() {
        return new RequestTimer(DEFAULT_TOTAL_MS, DEFAULT_SILENCE_MS, DEFAULT_STEP_MS, DEFAULT_CLEANUP_STEP_MS);
    }

    WorkLimit newLimit() {
        return new WorkLimit(this.timer);
    }

    <T> T runWithin(long limitMs, Callable<T> work) throws Exception {
        WorkLimit limit = newLimit();
        try {
            return limit.within(limitMs, work);
        } catch (Exception ex) {
            throw (limit.end() == FailureKind.TIMEOUT) ? timeout() : ex;
        } finally {
            limit.end();
        }
    }

    static ChatFailure timeout() {
        return new ChatFailure(FailureKind.TIMEOUT, "DeepSeek did not answer in time");
    }

}
