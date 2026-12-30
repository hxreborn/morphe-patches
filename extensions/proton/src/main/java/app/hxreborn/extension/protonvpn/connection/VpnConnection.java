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
package app.hxreborn.extension.protonvpn.connection;

import java.io.Serializable;

@SuppressWarnings("unused")
public final class VpnConnection {

    private static volatile boolean startingReconnect;

    private VpnConnection() {

    }

    public static Class<?> receiverClass() {
        return null;
    }

    public static boolean isGuestHole(Object connectIntent) {
        return false;
    }

    public static Object lastConnectIntent(Object manager) {
        return null;
    }

    public static Serializable connectIntentData(Object connectIntent) {
        return null;
    }

    public static Serializable restorableConnection(Object manager) {
        final Object connectIntent = lastConnectIntent(manager);
        return (connectIntent != null && !isGuestHole(connectIntent)) ? connectIntentData(connectIntent) : null;
    }

    public static void connect(Object manager, Object connectIntentData, String reason) {

    }

    public static void reconnect(Object manager, Object connectIntentData, String reason) {
        startingReconnect = true;
        try {
            connectAutomatically(manager, connectIntentData, reason);
        } finally {
            startingReconnect = false;
        }
    }

    public static boolean isStartingReconnect() {
        return startingReconnect;
    }

    static void connectAutomatically(Object manager, Object connectIntentData, String reason) {

    }

    public static Object receiverConnectionManager(Object receiver) {
        return null;
    }

}
