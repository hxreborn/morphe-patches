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
package app.hxreborn.extension.protonvpn.wifi;

import java.net.Inet4Address;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.RouteInfo;
import android.net.wifi.WifiInfo;
import android.os.Build;

final class WifiNetwork {

    private final long handle;

    private final int traitsHash;

    private final boolean noPassword;

    private final boolean validated;

    private WifiNetwork(long handle, int traitsHash, boolean noPassword, boolean validated) {
        this.handle = handle;
        this.traitsHash = traitsHash;
        this.noPassword = noPassword;
        this.validated = validated;
    }

    @SuppressLint("MissingPermission")
    static WifiNetwork current(Context context, long preferredHandle) {
        final ConnectivityManager connectivity = connectivity(context);
        WifiNetwork best = null;
        for (Network network : connectivity.getAllNetworks()) {
            final NetworkCapabilities capabilities = connectivity.getNetworkCapabilities(network);
            if (capabilities == null || !isInternetWifi(capabilities)) {
                continue;
            }
            final WifiNetwork wifi = read(network, capabilities, connectivity.getLinkProperties(network));
            if (wifi.handle == preferredHandle) {
                return wifi;
            }
            if (best == null || (wifi.validated && !best.validated)) {
                best = wifi;
            }
        }
        return best;
    }

    @SuppressLint("MissingPermission")
    static boolean isVpnPresent(Context context) {
        final ConnectivityManager connectivity = connectivity(context);
        for (Network network : connectivity.getAllNetworks()) {
            final NetworkCapabilities capabilities = connectivity.getNetworkCapabilities(network);
            if (capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                return true;
            }
        }
        return false;
    }

    long getHandle() {
        return this.handle;
    }

    int getTraitsHash() {
        return this.traitsHash;
    }

    boolean hasNoPassword() {
        return this.noPassword;
    }

    boolean isValidated() {
        return this.validated;
    }

    private static boolean isInternetWifi(NetworkCapabilities capabilities) {
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN);
    }

    private static WifiNetwork read(Network network, NetworkCapabilities capabilities, LinkProperties link) {
        final boolean noPassword = isWithoutPassword(capabilities);
        return new WifiNetwork(network.getNetworkHandle(), traitsHash(link, noPassword), noPassword,
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED));
    }

    private static boolean isWithoutPassword(NetworkCapabilities capabilities) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !(capabilities.getTransportInfo() instanceof WifiInfo)) {
            return false;
        }
        final int securityType = ((WifiInfo) capabilities.getTransportInfo()).getCurrentSecurityType();
        return securityType == WifiInfo.SECURITY_TYPE_OPEN || securityType == WifiInfo.SECURITY_TYPE_OWE;
    }

    private static int traitsHash(LinkProperties link, boolean noPassword) {
        final List<String> traits = new ArrayList<>();
        traits.add("password " + !noPassword);
        if (link != null) {
            for (LinkAddress address : link.getLinkAddresses()) {
                if (address.getAddress() instanceof Inet4Address) {
                    traits.add("address " + address);
                }
            }
            for (RouteInfo route : link.getRoutes()) {
                if (route.isDefaultRoute() && route.getGateway() instanceof Inet4Address) {
                    traits.add("gateway " + route.getGateway().getHostAddress());
                }
            }
            traits.add("domains " + link.getDomains());
        }
        Collections.sort(traits);
        return traits.hashCode();
    }

    private static ConnectivityManager connectivity(Context context) {
        return (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

}
