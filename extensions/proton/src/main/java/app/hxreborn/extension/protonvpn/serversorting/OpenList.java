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

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.morphe.extension.shared.Utils;

final class OpenList {

    private final RedrawSignal redraw = new RedrawSignal();

    private final RowOrder rowOrder = new RowOrder();

    private final int requestLimit;

    private ServerList rows = ServerList.CLOSED;

    OpenList(int requestLimit) {
        this.requestLimit = requestLimit;
    }

    List<?> sorted(List<?> items, Object scrollState, LatencyMeasurements measurements) {
        this.redraw.observe();
        final Set<String> previousAddresses = new HashSet<>(this.rows.addresses());
        this.rows = ServerSortingSettings.isEnabled() ? ServerList.of(items, scrollState) : ServerList.CLOSED;
        if (!previousAddresses.equals(new HashSet<>(this.rows.addresses()))) {
            this.rowOrder.reset();
        }
        if (this.rows == ServerList.CLOSED) {
            return items;
        }
        measurements.useCurrentNetwork(Utils.getContext());
        final SortOrder order = order(measurements);
        if (order == SortOrder.HOST) {
            return items;
        }
        if (order == SortOrder.LATENCY) {
            measurements.request(this.rows.addresses(), this.requestLimit);
        }
        if (!this.rowOrder.isStarted()) {
            this.rowOrder.start(order, measurements.results());
        }
        return this.rows.sorted(this.rowOrder);
    }

    boolean addSortButtons(Object header, Object composer, LatencyMeasurements measurements) {
        this.redraw.observe();
        if (!this.rows.isBelow(header)) {
            return false;
        }
        measurements.useCurrentNetwork(Utils.getContext());
        SortButtons.show(Utils.getContext(), order(measurements), measurements.isAnyAvailable(this.rows.addresses()),
                !this.rows.startsWith(header), composer);
        return true;
    }

    boolean showResults(LatencyMeasurements measurements) {
        if (!this.rowOrder.isByLatency()) {
            return true;
        }
        final boolean requestsLeft = measurements.hasRequestsLeft(this.rows.addresses());
        final boolean updateDue = this.rowOrder.isFirstUpdateDue() || (!requestsLeft && measurements.pending() == 0);
        final boolean scrolling = this.rows.isScrolling();
        if (updateDue && !scrolling) {
            this.rowOrder.update(measurements.results());
        }
        if (requestsLeft || (updateDue && !scrolling)) {
            redraw();
        }
        return !(updateDue && scrolling);
    }

    void redraw() {
        this.redraw.redraw();
    }

    void reset() {
        this.rows = ServerList.CLOSED;
        this.rowOrder.reset();
    }

    private SortOrder order(LatencyMeasurements measurements) {
        final SortOrder chosen = ServerSortingSettings.order();
        if (chosen == SortOrder.LATENCY && measurements.isAnyAvailable(this.rows.addresses())) {
            return SortOrder.LATENCY;
        }
        return (chosen == SortOrder.HOST && !this.rows.hasServerRows()) ? SortOrder.HOST : SortOrder.LOAD;
    }

}
