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

import java.util.Objects;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.provider.Settings;

import app.hxreborn.extension.protonvpn.connection.VpnNetworks;

@SuppressLint("MissingPermission")
final class NetworkPath extends ConnectivityManager.NetworkCallback {

    static final String LOCKDOWN_SETTING = "always_on_vpn_lockdown";

    private final Context context;

    private final Runnable onChange;

    private Network direct;

    private NetworkPath(Context context, Runnable onChange) {
        this.context = context;
        this.onChange = onChange;
        this.direct = directNetwork(context);
    }

    static void watch(Context context, Runnable onChange) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            connectivity(context).registerDefaultNetworkCallback(new NetworkPath(context, onChange));
        }
    }

    static Network directNetwork(Context context) {
        if (Settings.Secure.getInt(context.getContentResolver(), LOCKDOWN_SETTING, 0) != 0
                || VpnNetworks.isAnyPresent(context)) {
            return null;
        }
        final Network active = connectivity(context).getActiveNetwork();
        final NetworkCapabilities capabilities = connectivity(context).getNetworkCapabilities(active);
        return (capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
                ? active : null;
    }

    @Override
    public void onCapabilitiesChanged(Network network, NetworkCapabilities capabilities) {
        reportChange();
    }

    @Override
    public void onLost(Network network) {
        reportChange();
    }

    private void reportChange() {
        final Network current = directNetwork(this.context);
        if (!Objects.equals(current, this.direct)) {
            this.direct = current;
            this.onChange.run();
        }
    }

    private static ConnectivityManager connectivity(Context context) {
        return (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

}
