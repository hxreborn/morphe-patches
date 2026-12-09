/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.localsend.network;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

import android.util.Log;

import app.hxreborn.extension.localsend.PatchSettings;

final class InterfaceAddress {

    final String interfaceName;

    final String address;

    private InterfaceAddress(String interfaceName, String address) {
        this.interfaceName = interfaceName;
        this.address = address;
    }

    static String withPort(String address, int port) {
        if (address.indexOf(':') >= 0) {
            return "[" + address + "]:" + port;
        }
        return address + ":" + port;
    }

    static List<InterfaceAddress> current() {
        List<InterfaceAddress> found = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            if (interfaces == null) {
                return found;
            }
            for (NetworkInterface network : Collections.list(interfaces)) {
                if (!network.isUp() || network.isLoopback()) {
                    continue;
                }
                for (InetAddress address : Collections.list(network.getInetAddresses())) {
                    if (isReachable(address)) {
                        found.add(new InterfaceAddress(network.getName(), plain(address)));
                    }
                }
            }
        } catch (SocketException ex) {
            Log.w(PatchSettings.LOG_TAG, "Network interfaces could not be listed", ex);
        }
        return found;
    }

    private static boolean isReachable(InetAddress address) {
        return !address.isLoopbackAddress() && !address.isLinkLocalAddress() && !address.isMulticastAddress();
    }

    private static String plain(InetAddress address) {
        String text = address.getHostAddress();
        if (address instanceof Inet6Address) {
            int scope = text.indexOf('%');
            return (scope >= 0) ? text.substring(0, scope) : text;
        }
        return text;
    }

}
