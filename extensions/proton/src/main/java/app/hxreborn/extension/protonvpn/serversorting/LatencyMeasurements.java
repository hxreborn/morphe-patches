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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

import android.content.Context;
import android.os.SystemClock;

final class LatencyMeasurements {

    private static final long FRESH_NS = 5 * 60_000_000_000L;

    private final Map<String, Long> requests = new ConcurrentHashMap<>();

    private final Map<String, Integer> latencies = new ConcurrentHashMap<>();

    private final LatencyProbe probe;

    private final Executor executor;

    private final Runnable onResult;

    private NetworkPath path;

    private NetworkPath measuredPath;

    LatencyMeasurements(LatencyProbe probe, Executor executor, Runnable onResult) {
        this.probe = probe;
        this.executor = executor;
        this.onResult = onResult;
    }

    void useCurrentNetwork(Context context) {
        this.path = NetworkPath.current(context);
        if (this.path != null && !this.path.isSameNetwork(this.measuredPath)) {
            this.measuredPath = this.path;
            this.requests.clear();
            this.latencies.clear();
        }
    }

    private boolean isMeasurable(String address) {
        return this.path != null && this.path.isDirect(address);
    }

    boolean canSort(List<String> addresses) {
        for (String address : addresses) {
            if (isMeasurable(address)) {
                return true;
            }
        }
        return !addresses.isEmpty() && this.latencies.keySet().containsAll(addresses);
    }

    boolean isDue(String address) {
        final Long requestedAt = this.requests.get(address);
        return requestedAt == null || SystemClock.elapsedRealtimeNanos() - requestedAt >= FRESH_NS;
    }

    void request(List<String> addresses, int limit) {
        for (String address : addresses) {
            if (pending() >= limit) {
                return;
            }
            request(address);
        }
    }

    boolean hasRequestsLeft(List<String> addresses) {
        for (String address : addresses) {
            if (isRequestable(address)) {
                return true;
            }
        }
        return false;
    }

    void request(String address) {
        if (isRequestable(address)) {
            final Long requestedAt = SystemClock.elapsedRealtimeNanos();
            this.latencies.remove(address);
            this.requests.put(address, requestedAt);
            this.executor.execute(() -> measure(address, requestedAt));
        }
    }

    int latencyMs(String address) {
        final Integer latencyMs = this.latencies.get(address);
        return (latencyMs != null) ? latencyMs : LatencyProbe.UNKNOWN;
    }

    Map<String, Integer> results() {
        return new HashMap<>(this.latencies);
    }

    int pending() {
        return this.requests.size() - this.latencies.size();
    }

    void stop() {
        this.requests.keySet().retainAll(this.latencies.keySet());
    }

    private void measure(String address, Long requestedAt) {
        if (!isCurrent(address, requestedAt)) {
            return;
        }
        int fastest = this.probe.connectMs(address);
        if (fastest > 0 && isCurrent(address, requestedAt)) {
            final int second = this.probe.connectMs(address);
            fastest = (second > 0) ? Math.min(fastest, second) : fastest;
        }
        if (!isCurrent(address, requestedAt)) {
            return;
        }
        if (fastest == LatencyProbe.UNKNOWN) {
            this.requests.remove(address);
        } else {
            this.latencies.put(address, fastest);
        }
        this.onResult.run();
    }

    private boolean isRequestable(String address) {
        return isDue(address) && isMeasurable(address);
    }

    private boolean isCurrent(String address, Long requestedAt) {
        return requestedAt.equals(this.requests.get(address));
    }

}
