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

import app.hxreborn.extension.proton.PatchSettings;

final class ServerSortingSettings {

    static final String KEY = "vpn_sort_servers";

    static final String COUNTRIES_ORDER_KEY = "vpn_countries_order";

    static final String CITIES_ORDER_KEY = "vpn_cities_order";

    static final String SERVERS_ORDER_KEY = "vpn_servers_order";

    private ServerSortingSettings() {

    }

    static boolean isEnabled() {
        return PatchSettings.isEnabled(KEY, true);
    }

    static void setEnabled(boolean enabled) {
        PatchSettings.setEnabled(KEY, enabled);
        ServerSorting.restart();
    }

    static SortOrder order(String orderKey) {
        return new SortOrder(direction(latencyKey(orderKey)), direction(loadKey(orderKey)));
    }

    static String latencyKey(String orderKey) {
        return orderKey + "_latency";
    }

    static String loadKey(String orderKey) {
        return orderKey + "_load";
    }

    static void setDirection(String key, SortDirection direction) {
        PatchSettings.setString(key, direction.name());
        ServerSorting.restart();
    }

    private static SortDirection direction(String key) {
        return SortDirection.valueOf(PatchSettings.getString(key, SortDirection.LOWEST_FIRST.name()));
    }

}
