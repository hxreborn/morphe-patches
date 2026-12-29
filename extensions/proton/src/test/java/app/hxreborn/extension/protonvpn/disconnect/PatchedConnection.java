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
package app.hxreborn.extension.protonvpn.disconnect;

import java.io.Serializable;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.protonvpn.connection.VpnConnection;

@Implements(VpnConnection.class)
public final class PatchedConnection {

    static final String GUEST_HOLE = "guest hole";

    static Object lastIntent;

    static Object reconnectedTo;

    private PatchedConnection() {

    }

    @Implementation
    public static Class<?> receiverClass() {
        return ForwardingReceiver.class;
    }

    @Implementation
    public static boolean isGuestHole(Object connectIntent) {
        return GUEST_HOLE.equals(connectIntent);
    }

    @Implementation
    public static Object lastConnectIntent(Object manager) {
        return lastIntent;
    }

    @Implementation
    public static Serializable connectIntentData(Object connectIntent) {
        return (Serializable) connectIntent;
    }

    @Implementation
    public static void connect(Object manager, Object connectIntentData, String reason) {
        reconnectedTo = connectIntentData;
    }

    @Implementation
    public static Object receiverConnectionManager(Object receiver) {
        return receiver;
    }

}
