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

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.SystemClock;
import android.util.Log;

import app.hxreborn.extension.protonvpn.settings.VpnSettings;

final class WifiWatch {

    private static final long CONNECT_TIMEOUT_MS = 10_000L;

    private static final String BOOT_RECEIVER = "androidx.work.impl.background.systemalarm.RescheduleReceiver";

    private final Context context;

    private final WifiVisit visit;

    private final WifiSignals signals;

    private final DefaultConnection connection;

    private WifiCallback callback;

    private long connectRequestedUntil;

    private boolean restoring;

    private boolean visitChecked;

    WifiWatch(Context context) {
        this.context = context;
        this.visit = new WifiVisit(context);
        this.signals = new WifiSignals(context);
        this.connection = new DefaultConnection(context);
    }

    synchronized void start() {
        this.visit.forgetAfterRestart();
        enableBootReceiver();
        watchWhileRunning();
        refresh(null);
    }

    synchronized void stop() {
        this.signals.stop();
        this.visit.end();
        this.visit.setConnectedByPatch(false);
        if (this.callback != null) {
            connectivityManager().unregisterNetworkCallback(this.callback);
            this.callback = null;
        }
    }

    synchronized void startNewVisit() {
        this.visit.end();
        start();
    }

    synchronized void refresh(WifiSignal signal) {
        final WifiConnectMode mode = WifiConnect.mode();
        if (mode == WifiConnectMode.OFF) {
            return;
        }
        final WifiNetwork wifi = WifiNetwork.current(this.context, this.visit.networkHandle());
        if (wifi != null && this.visit.includes(wifi)) {
            this.visit.begin(wifi);
            awaitLeaving(signal);
        } else if (wifi != null && wifi.isValidated()) {
            join(wifi, mode);
        } else {
            awaitReturn();
        }
    }

    synchronized void onConnect() {
        if (this.restoring) {
            this.restoring = false;
            return;
        }
        this.visit.setConnectedByPatch(SystemClock.elapsedRealtime() < this.connectRequestedUntil);
        this.connectRequestedUntil = 0L;
    }

    synchronized void onConnectionRestore() {
        this.restoring = true;
    }

    synchronized void onUserDisconnect() {
        this.visit.setConnectedByPatch(false);
        this.connectRequestedUntil = 0L;
    }

    private void join(WifiNetwork wifi, WifiConnectMode mode) {
        final boolean matches = mode.matches(wifi);
        if (!matches) {
            endConnection();
        }
        this.visit.begin(wifi);
        this.visitChecked = false;
        awaitLeaving(WifiSignal.JOINED);
        if (matches && WifiConnect.isVpnIdle() && this.connection.canStart()) {
            this.connectRequestedUntil = SystemClock.elapsedRealtime() + CONNECT_TIMEOUT_MS;
            this.connection.start();
            Log.i(VpnSettings.LOG_TAG, "Wi-Fi joined, connecting");
        }
    }

    private void awaitLeaving(WifiSignal signal) {
        if (signal == WifiSignal.CHECK) {
            this.signals.awaitMobileData();
        }
        this.visitChecked |= signal == WifiSignal.CHECK || signal == WifiSignal.MOBILE_DATA;
        this.signals.checkAfter((this.visitChecked) ? WifiSignals.CHECK_INTERVAL_MS : WifiSignals.FIRST_CHECK_MS);
    }

    private void awaitReturn() {
        this.visitChecked = false;
        this.signals.awaitJoining();
        if (this.visit.exists()) {
            this.visit.markAway();
            final long remainingMs = this.visit.remainingMs();
            if (remainingMs > 0L) {
                this.signals.checkAfter(remainingMs);
                return;
            }
            endConnection();
            this.visit.end();
        }
        this.signals.cancelCheck();
    }

    private void endConnection() {
        if (!this.visit.isConnectedByPatch() || !WifiConnect.isDisconnectOnLeavingEnabled()) {
            return;
        }
        this.visit.setConnectedByPatch(false);
        if (!WifiConnect.isVpnIdle()) {
            this.connection.stop();
            Log.i(VpnSettings.LOG_TAG, "Wi-Fi left, disconnecting");
        }
    }

    @SuppressLint("MissingPermission")
    private void watchWhileRunning() {
        if (this.callback != null) {
            return;
        }
        this.callback = new WifiCallback(() -> refresh(null));
        connectivityManager()
            .registerNetworkCallback(new NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                .build(), this.callback);
    }

    private void enableBootReceiver() {
        try {
            this.context.getPackageManager()
                .setComponentEnabledSetting(new ComponentName(this.context, BOOT_RECEIVER),
                        PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
        } catch (IllegalArgumentException ex) {
            Log.w(VpnSettings.LOG_TAG, "Boot receiver unavailable", ex);
        }
    }

    private ConnectivityManager connectivityManager() {
        return (ConnectivityManager) this.context.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

}
