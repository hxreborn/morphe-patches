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
package hx.dash;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import android.os.SystemClock;
import android.util.Log;
import hx.util.Logs;

public final class ConnectionLimit {

    private static final long LOWERED_MS = 5 * 60 * 1000L;

    private static final int MAX_READS_ACROSS_PARTS = 128;

    private static final long IDLE_THREAD_SECONDS = 30L;

    private final ThreadPoolExecutor sharedReads = new ThreadPoolExecutor(MAX_READS_ACROSS_PARTS,
            MAX_READS_ACROSS_PARTS, IDLE_THREAD_SECONDS, TimeUnit.SECONDS, new LinkedBlockingQueue<>());

    private final RequestedConnections requested;

    private volatile long loweredUntilMs;

    public ConnectionLimit(RequestedConnections requested) {
        this.requested = requested;
        this.sharedReads.allowCoreThreadTimeOut(true);
    }

    ExecutorService sharedReads() {
        return this.sharedReads;
    }

    int current() {
        int connections = this.requested.read();
        return (SystemClock.elapsedRealtime() < this.loweredUntilMs)
                ? Math.min(connections, CdnFile.WEBSITE_PARALLEL_READS) : connections;
    }

    void lower(int connections, IOException cause) {
        this.loweredUntilMs = SystemClock.elapsedRealtime() + LOWERED_MS;
        Log.w(Logs.TAG,
                "download read failed with " + connections + " connections, using " + CdnFile.WEBSITE_PARALLEL_READS,
                cause);
    }

}
