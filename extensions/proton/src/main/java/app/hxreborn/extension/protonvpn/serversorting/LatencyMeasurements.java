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

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

import android.os.SystemClock;

final class LatencyMeasurements {

    private static final int ATTEMPTS = 2;

    private final Map<String, LatencyResult> results = new ConcurrentHashMap<>();

    private final Set<String> pending = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private final AtomicInteger generation = new AtomicInteger();

    private final LatencyProbe probe;

    private final Executor executor;

    private final Runnable onResult;

    LatencyMeasurements(LatencyProbe probe, Executor executor, Runnable onResult) {
        this.probe = probe;
        this.executor = executor;
        this.onResult = onResult;
    }

    void request(String address) {
        final LatencyResult result = this.results.get(address);
        if (result != null && result.isFresh(SystemClock.elapsedRealtime())) {
            return;
        }
        if (this.pending.add(address)) {
            final int requestGeneration = this.generation.get();
            this.executor.execute(() -> measure(address, requestGeneration));
        }
    }

    int latencyMs(String address) {
        final LatencyResult result = this.results.get(address);
        return (result != null) ? result.latencyMs : LatencyProbe.UNKNOWN;
    }

    boolean isFinished() {
        return this.pending.isEmpty();
    }

    void stop() {
        this.generation.incrementAndGet();
        this.pending.clear();
    }

    void forgetResults() {
        stop();
        this.results.clear();
    }

    private void measure(String address, int requestGeneration) {
        int fastest = LatencyProbe.UNKNOWN;
        for (int attempt = 0; attempt < ATTEMPTS && requestGeneration == this.generation.get(); attempt++) {
            final int latencyMs = this.probe.connectMs(address);
            if (latencyMs <= 0) {
                fastest = (fastest > 0) ? fastest : latencyMs;
                break;
            }
            fastest = (fastest > 0) ? Math.min(fastest, latencyMs) : latencyMs;
        }
        if (requestGeneration != this.generation.get()) {
            return;
        }
        if (fastest != LatencyProbe.UNKNOWN) {
            this.results.put(address, new LatencyResult(fastest, SystemClock.elapsedRealtime()));
        }
        this.pending.remove(address);
        this.onResult.run();
    }

}
