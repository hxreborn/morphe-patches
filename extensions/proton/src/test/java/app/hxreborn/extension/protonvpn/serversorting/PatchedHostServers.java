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

import java.util.concurrent.atomic.AtomicBoolean;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@Implements(HostServers.class)
@SuppressWarnings("unused")
public final class PatchedHostServers {

    @Implementation
    protected static String entryAddress(Object server) {
        return ((ListedServer) server).address;
    }

    @Implementation
    protected static boolean isOnline(Object server) {
        return ((ListedServer) server).address != null;
    }

    @Implementation
    protected static float load(Object server) {
        return ((ListedServer) server).load;
    }

    @Implementation
    protected static int features(Object server) {
        return ((ListedServer) server).features;
    }

    @Implementation
    protected static double score(Object server) {
        return ((ListedServer) server).score;
    }

    @Implementation
    protected static boolean isAvailable(Object listItem) {
        return listItem instanceof ListedServer && ((ListedServer) listItem).isAvailable;
    }

    @Implementation
    protected static boolean isServerRow(Object rowItem) {
        return rowItem instanceof ListedServer && ((ListedServer) rowItem).isServerRow;
    }

    @Implementation
    protected static boolean isScrolling(Object scrollState) {
        return ((AtomicBoolean) scrollState).get();
    }

    @Implementation
    protected static Object rowItem(Object listItem) {
        return (listItem instanceof ListedServer) ? listItem : null;
    }

    @Implementation
    protected static Object server(Object rowItem) {
        return (rowItem instanceof ListedServer) ? rowItem : null;
    }

}
