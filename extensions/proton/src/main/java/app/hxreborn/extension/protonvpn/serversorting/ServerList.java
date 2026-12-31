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
import java.util.List;

final class ServerList {

    static final ServerList CLOSED = new ServerList(null, Collections.emptyList(), 0);

    private final Object scrollState;

    private final List<?> items;

    private final int firstServer;

    private final Object bestScored;

    private final List<String> addresses;

    private ServerList(Object scrollState, List<?> items, int firstServer) {
        this.scrollState = scrollState;
        this.items = items;
        this.firstServer = firstServer;
        this.bestScored = HostServers.bestScored(availableServers());
        this.addresses = listedAddresses();
    }

    static ServerList of(List<?> items, Object scrollState) {
        for (int index = 1; index < items.size(); index++) {
            if (HostServers.listedServer(items.get(index)) != null) {
                return HostServers.isSearchResult(HostServers.rowItem(items.get(index))) ? CLOSED
                        : new ServerList(scrollState, items, index);
            }
        }
        return CLOSED;
    }

    boolean isBelow(Object header) {
        return this.items.subList(0, this.firstServer).contains(header);
    }

    boolean hasServerRows() {
        return HostServers.isServerRow(HostServers.rowItem(this.items.get(this.firstServer)));
    }

    boolean isBestScored(Object server) {
        return server == this.bestScored;
    }

    boolean isScrolling() {
        return this.scrollState != null && HostServers.isScrolling(this.scrollState);
    }

    private List<Object> availableServers() {
        final List<Object> servers = new ArrayList<>();
        for (Object row : this.items.subList(this.firstServer, this.items.size())) {
            final Object server = HostServers.listedServer(row);
            if (server != null && HostServers.isAvailable(row)) {
                servers.add(server);
            }
        }
        return servers;
    }

    List<String> addresses() {
        return this.addresses;
    }

    private List<String> listedAddresses() {
        final List<String> addresses = new ArrayList<>();
        for (Object row : this.items.subList(this.firstServer, this.items.size())) {
            final String address = HostServers.listedAddress(row);
            if (address != null) {
                addresses.add(address);
            }
        }
        return addresses;
    }

    List<Object> sorted(RowOrder order) {
        final List<Object> sorted = new ArrayList<>(this.items);
        final List<Object> rows = sorted.subList(this.firstServer, sorted.size());
        order.groupSimilar(rows);
        Collections.sort(rows, order);
        return sorted;
    }

}
