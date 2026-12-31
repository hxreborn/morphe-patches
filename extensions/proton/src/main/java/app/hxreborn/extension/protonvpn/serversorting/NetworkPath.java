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

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

@SuppressLint("MissingPermission")
final class NetworkPath extends ConnectivityManager.NetworkCallback {

    static final String LOCKDOWN_SETTING = "always_on_vpn_lockdown";

    private final Handler mainThread = new Handler(Looper.getMainLooper());

    private final Map<Network, NetworkCapabilities> networks = new ConcurrentHashMap<>();

    private final Runnable onNetworkReplaced;

    private final Runnable onPathChanged;

    private boolean registered;

    private Network directNetwork;

    private Network measuredNetwork;

    private boolean vpnActive;

    NetworkPath(Runnable onNetworkReplaced, Runnable onPathChanged) {
        this.onNetworkReplaced = onNetworkReplaced;
        this.onPathChanged = onPathChanged;
    }

    void observe(Context context) {
        if (this.registered) {
            return;
        }
        this.registered = true;
        final ConnectivityManager connectivity = connectivity(context);
        final Network active = connectivity.getActiveNetwork();
        final NetworkCapabilities capabilities = connectivity.getNetworkCapabilities(active);
        this.directNetwork = isDirect(capabilities) ? active : null;
        this.measuredNetwork = this.directNetwork;
        this.vpnActive = capabilities != null
                && !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN);
        connectivity.registerNetworkCallback(
                new NetworkRequest.Builder().removeCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN).build(),
                this);
    }

    boolean isDirect(Context context) {
        return this.directNetwork != null && !this.vpnActive && !isLockdownEnabled(context);
    }

    boolean isDirectAfterDisconnecting(Context context) {
        return this.directNetwork != null && this.vpnActive && !isLockdownEnabled(context);
    }

    static boolean isDirectNow(Context context) {
        if (context == null || isLockdownEnabled(context)) {
            return false;
        }
        final ConnectivityManager connectivity = connectivity(context);
        return isDirect(connectivity.getNetworkCapabilities(connectivity.getActiveNetwork()));
    }

    @Override
    public void onCapabilitiesChanged(Network network, NetworkCapabilities capabilities) {
        this.networks.put(network, capabilities);
        this.mainThread.post(this::update);
    }

    @Override
    public void onLost(Network network) {
        this.networks.remove(network);
        this.mainThread.post(this::update);
    }

    private void update() {
        Network direct = null;
        boolean vpn = false;
        for (Map.Entry<Network, NetworkCapabilities> entry : this.networks.entrySet()) {
            final NetworkCapabilities capabilities = entry.getValue();
            vpn |= !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN);
            if (isDirect(capabilities)
                    && (direct == null || !capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))) {
                direct = entry.getKey();
            }
        }
        final boolean pathChanged = vpn != this.vpnActive || !Objects.equals(direct, this.directNetwork);
        this.vpnActive = vpn;
        this.directNetwork = direct;
        if (direct != null && !direct.equals(this.measuredNetwork)) {
            this.measuredNetwork = direct;
            this.onNetworkReplaced.run();
        } else if (pathChanged) {
            this.onPathChanged.run();
        }
    }

    private static boolean isDirect(NetworkCapabilities capabilities) {
        return capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    private static boolean isLockdownEnabled(Context context) {
        return Settings.Secure.getInt(context.getContentResolver(), LOCKDOWN_SETTING, 0) != 0;
    }

    private static ConnectivityManager connectivity(Context context) {
        return (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

}
