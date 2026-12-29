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

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Process;
import android.util.Log;
import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.protonvpn.connection.VpnConnection;
import app.hxreborn.extension.protonvpn.settings.VpnSettings;

@SuppressWarnings("unused")
public final class DisconnectWarning {

    static final String KEY = "vpn_disconnect_warning";

    static final String EXTRA_CONNECT_INTENT = "app.hxreborn.extension.protonvpn.disconnect.CONNECT_INTENT";

    private static final String RECONNECT_REASON = "Reconnect after VPN disconnected";

    private static volatile Object connectionManager;

    private static volatile Object state;

    private static ConnectionWatch watch;

    private DisconnectWarning() {

    }

    static boolean isEnabled() {
        return PatchSettings.isEnabled(KEY, true);
    }

    static void setEnabled(boolean enabled) {
        PatchSettings.setEnabled(KEY, enabled);
        final Context context = Utils.getContext();
        if (context == null) {
            return;
        }
        if (enabled) {
            startIfConnected(context);
        } else {
            watch(context).stop();
        }
    }

    public static void onConnect(Object manager) {
        connectionManager = manager;
    }

    public static void onState(Object newState) {
        state = newState;
        final Context context = Utils.getContext();
        if (context == null || !isEnabled()) {
            return;
        }
        if (isConnected(newState)) {
            startIfConnected(context);
        } else {
            final boolean ended = isDisabled(newState) || isError(newState);
            watch(context).checkAfter((ended) ? ConnectionWatch.ENDED_DELAY_MS : ConnectionWatch.RECOVERY_DELAY_MS);
        }
    }

    public static void onUserDisconnect() {
        final Context context = Utils.getContext();
        if (context != null && isEnabled()) {
            watch(context).stop();
        }
    }

    public static void onDisconnecting(Object trigger) {
        if (isLogout(trigger)) {
            onUserDisconnect();
        }
    }

    public static void onReceive(BroadcastReceiver receiver, Context context, Intent intent) {
        final String action = (intent != null) ? intent.getAction() : null;
        if (DisconnectNotification.ACTION_RECONNECT.equals(action)) {
            reconnect(receiver, context.getApplicationContext(), connectIntent(intent));
        } else if (ConnectionCheckAlarm.ACTION_CHECK.equals(action) && isEnabled()) {
            watch(context.getApplicationContext()).onAlarm(connectIntent(intent), receiver);
        }
    }

    static boolean isVpnRunning(Context context) {
        final Object current = state;
        if (isConnected(current)) {
            return true;
        }
        return !isDisabled(current) && hasOwnVpnNetwork(context);
    }

    static Serializable lastConnection() {
        final Object manager = connectionManager;
        final Object connectIntent = (manager != null) ? VpnConnection.lastConnectIntent(manager) : null;
        return (connectIntent != null && !VpnConnection.isGuestHole(connectIntent))
                ? VpnConnection.connectIntentData(connectIntent) : null;
    }

    private static void startIfConnected(Context context) {
        final Serializable connectIntent = (isConnected(state)) ? lastConnection() : null;
        if (connectIntent != null) {
            watch(context).start(connectIntent);
        }
    }

    private static void reconnect(BroadcastReceiver receiver, Context context, Serializable connectIntent) {
        new DisconnectNotification(context).cancel();
        final Object manager = VpnConnection.receiverConnectionManager(receiver);
        if (manager == null || connectIntent == null) {
            Log.w(VpnSettings.LOG_TAG, "No connection to restore after the warning");
            return;
        }
        VpnConnection.connect(manager, connectIntent, RECONNECT_REASON);
        Log.i(VpnSettings.LOG_TAG, "Reconnecting after the warning");
    }

    private static Serializable connectIntent(Intent intent) {
        return intent.getSerializableExtra(EXTRA_CONNECT_INTENT);
    }

    @SuppressLint("MissingPermission")
    private static boolean hasOwnVpnNetwork(Context context) {
        final ConnectivityManager connectivity = (ConnectivityManager) context
            .getSystemService(Context.CONNECTIVITY_SERVICE);
        for (Network network : connectivity.getAllNetworks()) {
            final NetworkCapabilities capabilities = connectivity.getNetworkCapabilities(network);
            if (capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
                    && isOwn(capabilities)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isOwn(NetworkCapabilities capabilities) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.R || capabilities.getOwnerUid() == Process.myUid();
    }

    private static synchronized ConnectionWatch watch(Context context) {
        if (watch == null) {
            watch = new ConnectionWatch(context.getApplicationContext());
        }
        return watch;
    }

    static boolean isConnected(Object state) {
        return false;
    }

    static boolean isDisabled(Object state) {
        return false;
    }

    static boolean isError(Object state) {
        return false;
    }

    static boolean isLogout(Object trigger) {
        return false;
    }

}
