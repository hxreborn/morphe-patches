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

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.RouteInfo;
import android.provider.Settings;

import app.hxreborn.extension.protonvpn.connection.VpnNetworks;

@SuppressLint("MissingPermission")
final class NetworkPath {

    static final String LOCKDOWN_SETTING = "always_on_vpn_lockdown";

    private final Network network;

    private final List<RouteInfo> vpnRoutes;

    private NetworkPath(Network network, List<RouteInfo> vpnRoutes) {
        this.network = network;
        this.vpnRoutes = vpnRoutes;
    }

    static NetworkPath current(Context context) {
        if (Settings.Secure.getInt(context.getContentResolver(), LOCKDOWN_SETTING, 0) != 0
                || VpnNetworks.isOwnPresent(context)) {
            return null;
        }
        final ConnectivityManager connectivity = (ConnectivityManager) context
            .getSystemService(Context.CONNECTIVITY_SERVICE);
        final Network active = connectivity.getActiveNetwork();
        final NetworkCapabilities capabilities = connectivity.getNetworkCapabilities(active);
        if (capabilities == null) {
            return null;
        }
        if (!capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
            return isValidated(capabilities) ? new NetworkPath(active, Collections.emptyList()) : null;
        }
        final Network underlying = networkBelow(capabilities, connectivity);
        final LinkProperties vpn = connectivity.getLinkProperties(active);
        return (underlying != null && vpn != null) ? new NetworkPath(underlying, vpn.getRoutes()) : null;
    }

    boolean isSameNetwork(NetworkPath other) {
        return other != null && this.network.equals(other.network);
    }

    boolean isDirect(String address) {
        try {
            final InetAddress destination = InetAddress.getByName(address);
            for (RouteInfo route : this.vpnRoutes) {
                if (route.matches(destination)) {
                    return false;
                }
            }
            return true;
        } catch (UnknownHostException ex) {
            return false;
        }
    }

    private static Network networkBelow(NetworkCapabilities vpn, ConnectivityManager connectivity) {
        final boolean onWifi = vpn.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
        for (Network network : connectivity.getAllNetworks()) {
            final NetworkCapabilities capabilities = connectivity.getNetworkCapabilities(network);
            if (capabilities != null && !capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
                    && isValidated(capabilities)
                    && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == onWifi) {
                return network;
            }
        }
        return null;
    }

    private static boolean isValidated(NetworkCapabilities capabilities) {
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof NetworkPath path && isSameNetwork(path) && this.vpnRoutes.equals(path.vpnRoutes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.network, this.vpnRoutes);
    }

}
