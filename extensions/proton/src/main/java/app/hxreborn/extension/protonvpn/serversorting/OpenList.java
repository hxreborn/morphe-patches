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

import app.morphe.extension.shared.Utils;

final class OpenList {

    private final RedrawSignal redraw = new RedrawSignal();

    private final RowOrder rowOrder = new RowOrder();

    private final String placesOrderKey;

    private final int requestLimit;

    private ServerList rows = ServerList.CLOSED;

    OpenList(String placesOrderKey, int requestLimit) {
        this.placesOrderKey = placesOrderKey;
        this.requestLimit = requestLimit;
    }

    List<?> sorted(List<?> items, Object scrollState, LatencyMeasurements measurements) {
        this.redraw.observe();
        final List<String> previousAddresses = this.rows.addresses();
        final boolean enabled = ServerSortingSettings.isEnabled();
        if (enabled) {
            measurements.useCurrentNetwork(Utils.getContext());
        }
        this.rows = enabled ? ServerList.of(items, scrollState) : ServerList.CLOSED;
        if (!new HashSet<>(previousAddresses).equals(new HashSet<>(this.rows.addresses()))) {
            this.rowOrder.reset();
        }
        if (this.rows == ServerList.CLOSED) {
            return items;
        }
        final SortOrder order = order(measurements.canSort(this.rows.addresses()));
        if (order.isByLatency()) {
            measurements.request(this.rows.addresses(), this.requestLimit);
        }
        if (!this.rowOrder.isStarted()) {
            this.rowOrder.start(order, measurements.results());
        }
        return this.rows.sorted(this.rowOrder);
    }

    boolean showTitles(Object header, Object onOpenInfo, Object composer, LatencyMeasurements measurements) {
        this.redraw.observe();
        if (!this.rows.isBelow(header)) {
            return false;
        }
        final boolean latencyAvailable = measurements.canSort(this.rows.addresses());
        new SortTitles(Utils.getContext(), orderKey(), order(latencyAvailable), latencyAvailable, composer).show(header,
                onOpenInfo);
        return true;
    }

    boolean showResultsUnlessScrolling(LatencyMeasurements measurements) {
        if (!this.rowOrder.isByLatency()) {
            return true;
        }
        final boolean requestsLeft = measurements.hasRequestsLeft(this.rows.addresses());
        final boolean updateDue = this.rowOrder.isFirstUpdateDue() || (!requestsLeft && measurements.pending() == 0);
        final boolean held = updateDue && this.rows.isScrolling();
        final boolean updated = updateDue && !held;
        if (updated) {
            this.rowOrder.update(measurements.results());
        }
        if (requestsLeft || updated) {
            redraw();
        }
        return !held;
    }

    boolean isBestScored(Object server) {
        return this.rows.isBestScored(server);
    }

    void redraw() {
        this.redraw.redraw();
    }

    void reset() {
        this.rows = ServerList.CLOSED;
        this.rowOrder.reset();
    }

    private SortOrder order(boolean latencyAvailable) {
        final SortOrder chosen = ServerSortingSettings.order(orderKey());
        return latencyAvailable ? chosen : chosen.withoutLatency();
    }

    private String orderKey() {
        return this.rows.hasServerRows() ? ServerSortingSettings.SERVERS_ORDER_KEY : this.placesOrderKey;
    }

}
