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
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;

import app.hxreborn.extension.protonvpn.connection.PendingIntents;
import app.hxreborn.extension.protonvpn.connection.VpnConnection;
import app.hxreborn.extension.protonvpn.settings.VpnSettings;

final class WifiSignals {

    static final long FIRST_CHECK_MS = 60_000L;

    static final long CHECK_INTERVAL_MS = AlarmManager.INTERVAL_FIFTEEN_MINUTES;

    private static final int REQUEST_CODE = 0x5746;

    private static final String REGISTRATION_KEY_PREFIX = "registration_";

    private static final String REGISTRATION_SCHEME = "registration";

    private final Context context;

    private final SharedPreferences preferences;

    WifiSignals(Context context) {
        this.context = context;
        this.preferences = context.getSharedPreferences(WifiVisit.PREFERENCES, Context.MODE_PRIVATE);
    }

    void awaitJoining() {
        register(WifiSignal.JOINED, validatedWifiRequest());
    }

    void awaitMobileData() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            register(WifiSignal.MOBILE_DATA,
                    internetRequest(NetworkCapabilities.TRANSPORT_CELLULAR)
                        .addCapability(NetworkCapabilities.NET_CAPABILITY_FOREGROUND)
                        .build());
        }
    }

    void checkAfter(long delayMs) {
        alarmManager().set(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + delayMs,
                PendingIntent.getBroadcast(this.context, REQUEST_CODE, intent(WifiSignal.CHECK),
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
    }

    void stop() {
        unregister(WifiSignal.JOINED);
        unregister(WifiSignal.MOBILE_DATA);
        cancelCheck();
    }

    void cancelCheck() {
        PendingIntents.cancelAlarm(this.context, REQUEST_CODE, intent(WifiSignal.CHECK));
    }

    @SuppressLint("MissingPermission")
    private void register(WifiSignal signal, NetworkRequest request) {
        unregister(signal);
        final int registration = registration(signal) + 1;
        this.preferences.edit().putInt(REGISTRATION_KEY_PREFIX + signal.name(), registration).apply();
        try {
            connectivityManager().registerNetworkCallback(request, PendingIntent.getBroadcast(this.context,
                    REQUEST_CODE, intent(signal, registration), PendingIntent.FLAG_IMMUTABLE));
        } catch (SecurityException ex) {
            Log.w(VpnSettings.LOG_TAG, "Network signal registration failed", ex);
        }
    }

    private void unregister(WifiSignal signal) {
        final PendingIntent pending = existing(intent(signal, registration(signal)));
        if (pending != null) {
            connectivityManager().unregisterNetworkCallback(pending);
            pending.cancel();
        }
    }

    private int registration(WifiSignal signal) {
        return this.preferences.getInt(REGISTRATION_KEY_PREFIX + signal.name(), 0);
    }

    private PendingIntent existing(Intent intent) {
        return PendingIntent.getBroadcast(this.context, REQUEST_CODE, intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
    }

    private Intent intent(WifiSignal signal, int registration) {
        return intent(signal).setData(Uri.fromParts(REGISTRATION_SCHEME, String.valueOf(registration), null));
    }

    private Intent intent(WifiSignal signal) {
        return new Intent(this.context, VpnConnection.receiverClass()).setAction(signal.action());
    }

    static NetworkRequest validatedWifiRequest() {
        return internetRequest(NetworkCapabilities.TRANSPORT_WIFI)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            .build();
    }

    private static NetworkRequest.Builder internetRequest(int transport) {
        return new NetworkRequest.Builder().addTransportType(transport)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    private AlarmManager alarmManager() {
        return (AlarmManager) this.context.getSystemService(Context.ALARM_SERVICE);
    }

    private ConnectivityManager connectivityManager() {
        return (ConnectivityManager) this.context.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

}
