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

import android.app.ActivityManager;
import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.protonvpn.connection.VpnConnection;

@SuppressWarnings("unused")
public final class WifiConnect {

    static final String MODE_KEY = "vpn_wifi_connect";

    static final String DISCONNECT_KEY = "vpn_wifi_disconnect";

    private static volatile Object vpnState;

    private static WifiWatch watch;

    private WifiConnect() {

    }

    static WifiConnectMode mode() {
        return WifiConnectMode.fromName(PatchSettings.getString(MODE_KEY, WifiConnectMode.OFF.name()));
    }

    static void setMode(WifiConnectMode mode) {
        PatchSettings.setString(MODE_KEY, mode.name());
        final Context context = Utils.getContext();
        if (context == null) {
            return;
        }
        if (mode == WifiConnectMode.OFF) {
            watch(context).stop();
        } else {
            watch(context).startNewVisit();
        }
    }

    static boolean isDisconnectOnLeavingEnabled() {
        return PatchSettings.isEnabled(DISCONNECT_KEY, false);
    }

    static void setDisconnectOnLeavingEnabled(boolean enabled) {
        PatchSettings.setEnabled(DISCONNECT_KEY, enabled);
    }

    public static void onApplicationStart(Application application) {
        new Handler(Looper.getMainLooper()).post(() -> {
            if (mode() != WifiConnectMode.OFF && isMainProcess(application)) {
                watch(application).start();
            }
        });
    }

    public static void onState(Object newState) {
        vpnState = newState;
    }

    public static void onConnect(Object connectIntent) {
        final WifiWatch active = activeWatch();
        if (active != null && !VpnConnection.isStartingReconnect() && !VpnConnection.isGuestHole(connectIntent)) {
            active.onConnect();
        }
    }

    public static void onConnectionRestore() {
        final WifiWatch active = activeWatch();
        if (active != null) {
            active.onConnectionRestore();
        }
    }

    public static void onUserDisconnect() {
        final WifiWatch active = activeWatch();
        if (active != null) {
            active.onUserDisconnect();
        }
    }

    public static void onReceive(BroadcastReceiver receiver, Context context, Intent intent) {
        final WifiSignal signal = (intent != null) ? WifiSignal.fromAction(intent.getAction()) : null;
        if (signal != null) {
            watch(context).refresh(signal);
        }
    }

    static boolean isVpnIdle() {
        final Object current = vpnState;
        return current == null || isIdleState(current);
    }

    private static boolean isMainProcess(Context context) {
        final ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningAppProcessInfo process : activityManager.getRunningAppProcesses()) {
            if (process.pid == Process.myPid()) {
                return process.processName.equals(context.getPackageName());
            }
        }
        return false;
    }

    private static WifiWatch activeWatch() {
        final Context context = Utils.getContext();
        return (context != null && mode() != WifiConnectMode.OFF) ? watch(context) : null;
    }

    private static synchronized WifiWatch watch(Context context) {
        if (watch == null) {
            watch = new WifiWatch(context.getApplicationContext());
        }
        return watch;
    }

    static boolean isIdleState(Object state) {
        return false;
    }

}
