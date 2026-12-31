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

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class ServerList {

    static final ServerList CLOSED = new ServerList(null, Collections.emptyList(), 0);

    final List<?> servers;

    private final WeakReference<Object> scrollState;

    private final List<?> items;

    private final int firstServer;

    private ServerList(Object scrollState, List<?> items, int firstServer) {
        this.scrollState = new WeakReference<>(scrollState);
        this.items = items;
        this.firstServer = firstServer;
        this.servers = items.subList(firstServer, items.size());
    }

    static ServerList of(List<?> items, Object scrollState) {
        for (int index = 1; index < items.size(); index++) {
            if (HostServers.listedServer(items.get(index)) != null) {
                return new ServerList(scrollState, items, index);
            }
        }
        return null;
    }

    boolean isBelow(Object header) {
        return this.firstServer > 0 && this.items.get(this.firstServer - 1) == header;
    }

    boolean startsWithHeader() {
        return this.firstServer == 1;
    }

    boolean isScrolling() {
        final Object state = this.scrollState.get();
        return state != null && HostServers.isScrolling(state);
    }

    List<Object> onlineFirst() {
        final List<Object> online = new ArrayList<>(this.servers.size());
        final List<Object> offline = new ArrayList<>();
        for (Object row : this.servers) {
            (HostServers.isOnline(HostServers.listedServer(row)) ? online : offline).add(row);
        }
        online.addAll(offline);
        return online;
    }

    List<Object> withServers(List<?> sortedServers) {
        final List<Object> reordered = new ArrayList<>(this.items.subList(0, this.firstServer));
        reordered.addAll(sortedServers);
        return reordered;
    }

}
