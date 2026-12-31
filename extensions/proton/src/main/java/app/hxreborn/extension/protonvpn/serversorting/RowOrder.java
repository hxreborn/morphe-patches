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
package app.hxreborn.extension.protonvpn.serversorting;

import java.util.Comparator;
import java.util.Map;

import android.os.SystemClock;

final class RowOrder implements Comparator<Object> {

    private static final long FIRST_UPDATE_MS = 1_000L;

    private SortOrder order;

    private Map<String, Integer> latencies;

    private long firstUpdateAt;

    boolean isStarted() {
        return this.order != null;
    }

    boolean isByLatency() {
        return this.order == SortOrder.LATENCY;
    }

    void start(SortOrder order, Map<String, Integer> latencies) {
        this.order = order;
        this.latencies = latencies;
        this.firstUpdateAt = SystemClock.elapsedRealtime() + FIRST_UPDATE_MS;
    }

    boolean isFirstUpdateDue() {
        return SystemClock.elapsedRealtime() >= this.firstUpdateAt;
    }

    void update(Map<String, Integer> latencies) {
        this.latencies = latencies;
        this.firstUpdateAt = Long.MAX_VALUE;
    }

    void reset() {
        this.order = null;
    }

    @Override
    public int compare(Object first, Object second) {
        return Integer.compare(rank(first), rank(second));
    }

    private int rank(Object row) {
        final Object server = HostServers.listedServer(row);
        if (server == null || !HostServers.isOnline(server)) {
            return Integer.MAX_VALUE;
        }
        if (this.order == SortOrder.LOAD) {
            return Math.round(HostServers.load(server));
        }
        final Integer latencyMs = this.latencies.get(HostServers.entryAddress(server));
        return (latencyMs != null && latencyMs > 0) ? latencyMs : Integer.MAX_VALUE - 1;
    }

}
