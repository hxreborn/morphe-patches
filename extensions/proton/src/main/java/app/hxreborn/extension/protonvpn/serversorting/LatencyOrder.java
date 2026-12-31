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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.os.SystemClock;

final class LatencyOrder {

    private static final long FIRST_GROUP_MS = 1_000L;

    private final LatencyMeasurements measurements;

    private Map<String, Integer> latencies;

    private long openedAt;

    private boolean firstGroupShown;

    private boolean outdated;

    LatencyOrder(LatencyMeasurements measurements) {
        this.measurements = measurements;
    }

    void reset() {
        this.latencies = null;
        this.firstGroupShown = false;
        this.outdated = false;
    }

    List<Object> sorted(List<?> rows) {
        if (this.latencies == null) {
            this.openedAt = SystemClock.elapsedRealtime();
            this.latencies = currentLatencies(rows);
        }
        final List<MeasuredRow> measured = new ArrayList<>(rows.size());
        for (Object row : rows) {
            final Integer latencyMs = this.latencies.get(HostServers.listedAddress(row));
            measured.add(new MeasuredRow(row, (latencyMs != null) ? latencyMs : LatencyProbe.UNKNOWN));
        }
        Collections.sort(measured);
        final List<Object> sorted = new ArrayList<>(rows.size());
        for (MeasuredRow row : measured) {
            sorted.add(row.item);
        }
        return sorted;
    }

    void onResults() {
        this.outdated = this.latencies != null;
    }

    boolean isUpdateDue() {
        return this.outdated && (this.measurements.isFinished()
                || (!this.firstGroupShown && SystemClock.elapsedRealtime() - this.openedAt >= FIRST_GROUP_MS));
    }

    void update(List<?> rows) {
        this.latencies = currentLatencies(rows);
        this.firstGroupShown = true;
        this.outdated = false;
    }

    private Map<String, Integer> currentLatencies(List<?> rows) {
        final Map<String, Integer> current = new HashMap<>();
        for (Object row : rows) {
            final String address = HostServers.listedAddress(row);
            if (address != null) {
                current.put(address, this.measurements.latencyMs(address));
            }
        }
        return current;
    }

}
