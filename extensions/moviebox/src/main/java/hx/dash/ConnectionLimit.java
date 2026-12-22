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

import android.os.SystemClock;
import android.util.Log;
import hx.util.Logs;

public final class ConnectionLimit {

    private static final long LOWERED_MS = 5 * 60 * 1000L;

    private final RequestedConnections requested;

    private volatile long loweredUntilMs;

    public ConnectionLimit(RequestedConnections requested) {
        this.requested = requested;
    }

    int current() {
        return (SystemClock.elapsedRealtime() < this.loweredUntilMs) ? CdnFile.WEBSITE_PARALLEL_READS
                : this.requested.read();
    }

    void lower(int connections, IOException cause) {
        this.loweredUntilMs = SystemClock.elapsedRealtime() + LOWERED_MS;
        Log.w(Logs.TAG,
                "download read failed with " + connections + " connections, using " + CdnFile.WEBSITE_PARALLEL_READS,
                cause);
    }

}
