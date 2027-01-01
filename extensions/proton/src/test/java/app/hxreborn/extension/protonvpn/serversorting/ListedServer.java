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

final class ListedServer {

    final String name;

    final String address;

    final float load;

    final boolean isServerRow;

    int features;

    double score = 1;

    boolean isAvailable = true;

    private ListedServer(String name, String address, float load, boolean isServerRow) {
        this.name = name;
        this.address = address;
        this.load = load;
        this.isServerRow = isServerRow;
    }

    static ListedServer server(String name, String address, float load) {
        return new ListedServer(name, address, load, true);
    }

    static ListedServer country(String name, String address, float load) {
        return new ListedServer(name, address, load, false);
    }

    ListedServer with(int features, double score, boolean isAvailable) {
        this.features = features;
        this.score = score;
        this.isAvailable = isAvailable;
        return this;
    }

    @Override
    public String toString() {
        return this.name;
    }

}
