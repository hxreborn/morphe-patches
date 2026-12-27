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

import java.io.InterruptedIOException;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

final class WorkLimit {

    private final Thread worker = Thread.currentThread();

    private final ScheduledExecutorService timer;

    private FailureKind interruption;

    private boolean ended;

    WorkLimit(ScheduledExecutorService timer) {
        this.timer = timer;
    }

    Future<?> interruptAfter(long limitMs) {
        return this.timer.schedule(() -> interrupt(FailureKind.TIMEOUT), limitMs, TimeUnit.MILLISECONDS);
    }

    <T> T within(long limitMs, Callable<T> work) throws Exception {
        requireRunning();
        Future<?> timeout = interruptAfter(limitMs);
        try {
            return work.call();
        } finally {
            timeout.cancel(false);
        }
    }

    synchronized void requireRunning() throws InterruptedIOException {
        if (this.interruption != null) {
            throw new InterruptedIOException("The work was interrupted");
        }
    }

    synchronized void interrupt(FailureKind reason) {
        if (!this.ended && this.interruption == null) {
            this.interruption = reason;
            this.worker.interrupt();
        }
    }

    synchronized FailureKind end() {
        this.ended = true;
        Thread.interrupted();
        return this.interruption;
    }

}
