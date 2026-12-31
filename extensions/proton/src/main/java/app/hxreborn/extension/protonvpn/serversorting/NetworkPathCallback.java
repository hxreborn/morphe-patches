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
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;

@SuppressLint("MissingPermission")
final class NetworkPathCallback extends ConnectivityManager.NetworkCallback {

    private final Context context;

    private final Runnable onChange;

    private NetworkPath path;

    private NetworkPathCallback(Context context, Runnable onChange) {
        this.context = context;
        this.onChange = onChange;
        this.path = NetworkPath.current(context);
    }

    static void register(Context context, Runnable onChange) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            ((ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE))
                .registerDefaultNetworkCallback(new NetworkPathCallback(context, onChange));
        }
    }

    @Override
    public void onCapabilitiesChanged(Network network, NetworkCapabilities capabilities) {
        reportChange();
    }

    @Override
    public void onLinkPropertiesChanged(Network network, LinkProperties properties) {
        reportChange();
    }

    @Override
    public void onLost(Network network) {
        reportChange();
    }

    private void reportChange() {
        final NetworkPath current = NetworkPath.current(this.context);
        if (!Objects.equals(current, this.path)) {
            this.path = current;
            this.onChange.run();
        }
    }

}
