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

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Process;

public final class VpnNetworks {

    private VpnNetworks() {

    }

    public static boolean isAnyPresent(Context context) {
        return isPresent(context, false);
    }

    public static boolean isOwnPresent(Context context) {
        return isPresent(context, true);
    }

    @SuppressLint("MissingPermission")
    private static boolean isPresent(Context context, boolean ownOnly) {
        final ConnectivityManager connectivity = (ConnectivityManager) context
            .getSystemService(Context.CONNECTIVITY_SERVICE);
        for (Network network : connectivity.getAllNetworks()) {
            final NetworkCapabilities capabilities = connectivity.getNetworkCapabilities(network);
            if (capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
                    && (!ownOnly || isOwn(capabilities))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isOwn(NetworkCapabilities capabilities) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.R || capabilities.getOwnerUid() == Process.myUid();
    }

}
