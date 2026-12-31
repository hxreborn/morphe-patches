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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import android.os.SystemClock;

final class RowOrder implements Comparator<Object> {

    private static final long FIRST_UPDATE_MS = 1_000L;

    private static final int SIMILAR_LATENCY_MS = 20;

    private static final int SIMILAR_LOAD_PERCENT = 10;

    private static final int UNMEASURED_MS = 1_000_000;

    private static final int AVAILABLE = 0;

    private static final int UNMEASURED = 1;

    private static final int OFFLINE = 2;

    private final Map<Integer, TreeSet<Integer>> loadGroups = new HashMap<>();

    private TreeSet<Integer> latencyGroups;

    private SortOrder order;

    private Map<String, Integer> latencies;

    private long firstUpdateAt;

    boolean isStarted() {
        return this.order != null;
    }

    boolean isByLatency() {
        return this.order != null && this.order.isByLatency();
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
        if (!this.order.isByLatency() && !this.order.isByLoad()) {
            return 0;
        }
        final int byAvailability = Integer.compare(availability(first), availability(second));
        if (byAvailability != 0) {
            return byAvailability;
        }
        final int byLatencyGroup = this.order.latency.compare(latencyGroup(first), latencyGroup(second));
        if (byLatencyGroup != 0) {
            return byLatencyGroup;
        }
        final int byLoadGroup = this.order.load.compare(loadGroup(first), loadGroup(second));
        if (byLoadGroup != 0) {
            return byLoadGroup;
        }
        final int byLatency = this.order.latency.compare(latencyMs(first), latencyMs(second));
        return (byLatency != 0) ? byLatency : this.order.load.compare(load(first), load(second));
    }

    void groupSimilar(List<?> rows) {
        final TreeSet<Integer> latenciesMs = new TreeSet<>();
        for (Object row : rows) {
            latenciesMs.add(latencyMs(row));
        }
        this.latencyGroups = groupStarts(latenciesMs, SIMILAR_LATENCY_MS);
        final Map<Integer, TreeSet<Integer>> loads = new HashMap<>();
        for (Object row : rows) {
            final int latencyGroup = latencyGroup(row);
            if (!loads.containsKey(latencyGroup)) {
                loads.put(latencyGroup, new TreeSet<>());
            }
            loads.get(latencyGroup).add(load(row));
        }
        this.loadGroups.clear();
        for (Map.Entry<Integer, TreeSet<Integer>> group : loads.entrySet()) {
            this.loadGroups.put(group.getKey(), groupStarts(group.getValue(), SIMILAR_LOAD_PERCENT));
        }
    }

    private static TreeSet<Integer> groupStarts(TreeSet<Integer> values, int similar) {
        final TreeSet<Integer> starts = new TreeSet<>();
        for (Integer start = values.first(); start != null; start = values.higher(start + similar)) {
            starts.add(start);
        }
        return starts;
    }

    private int latencyGroup(Object row) {
        return this.latencyGroups.floor(latencyMs(row));
    }

    private int loadGroup(Object row) {
        final int load = load(row);
        return this.order.isLowestFirst() ? this.loadGroups.get(latencyGroup(row)).floor(load) : load;
    }

    private int availability(Object row) {
        final Object server = HostServers.listedServer(row);
        if (server == null || !HostServers.isOnline(server)) {
            return OFFLINE;
        }
        return (this.order.isByLatency() && latencyMs(row) == UNMEASURED_MS) ? UNMEASURED : AVAILABLE;
    }

    private int latencyMs(Object row) {
        final Object server = HostServers.listedServer(row);
        final Integer latencyMs = (server != null) ? this.latencies.get(HostServers.entryAddress(server)) : null;
        return (latencyMs != null && latencyMs > 0) ? latencyMs : UNMEASURED_MS;
    }

    private static int load(Object row) {
        final Object server = HostServers.listedServer(row);
        return (server != null) ? Math.round(HostServers.load(server)) : 0;
    }

}
