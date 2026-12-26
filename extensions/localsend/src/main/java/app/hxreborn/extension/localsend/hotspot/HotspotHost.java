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
package app.hxreborn.extension.localsend.hotspot;

import java.lang.ref.WeakReference;

import android.annotation.TargetApi;
import android.content.Context;
import android.net.wifi.SoftApConfiguration;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.util.Log;

import app.hxreborn.extension.localsend.PatchSettings;

@TargetApi(Build.VERSION_CODES.O)
final class HotspotHost {

    static final int FAILED_NOT_ALLOWED = -1;

    private static WifiManager.LocalOnlyHotspotReservation reservation;

    private static HotspotCredentials credentials;

    private static boolean pending;

    private static WeakReference<HotspotListener> listener = new WeakReference<>(null);

    private HotspotHost() {
    }

    static synchronized HotspotCredentials running() {
        return credentials;
    }

    static synchronized boolean pending() {
        return pending;
    }

    static synchronized void attach(HotspotListener target) {
        listener = new WeakReference<>(target);
    }

    static synchronized void detach(HotspotListener target) {
        if (listener.get() == target) {
            listener = new WeakReference<>(null);
        }
    }

    static synchronized void start(Context context) {
        if (reservation != null || pending) {
            return;
        }
        WifiManager wifi = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        pending = true;
        try {
            wifi.startLocalOnlyHotspot(new HotspotCallback(), null);
        } catch (SecurityException ex) {
            pending = false;
            Log.w(PatchSettings.LOG_TAG, "Local-only hotspot start was not allowed", ex);
            notifyFailed(FAILED_NOT_ALLOWED);
        }
    }

    static synchronized void stop() {
        WifiManager.LocalOnlyHotspotReservation current = reservation;
        reservation = null;
        credentials = null;
        if (current != null) {
            current.close();
        }
        HotspotListener target = listener.get();
        if (target != null) {
            target.stopped();
        }
    }

    static synchronized void onStarted(WifiManager.LocalOnlyHotspotReservation started) {
        pending = false;
        HotspotCredentials read = read(started);
        if (read == null) {
            started.close();
            notifyFailed(FAILED_NOT_ALLOWED);
            return;
        }
        reservation = started;
        credentials = read;
        HotspotListener target = listener.get();
        if (target != null) {
            target.started(read);
        }
    }

    static synchronized void onStopped() {
        pending = false;
        reservation = null;
        credentials = null;
        HotspotListener target = listener.get();
        if (target != null) {
            target.stopped();
        }
    }

    static synchronized void onFailed(int reason) {
        pending = false;
        notifyFailed(reason);
    }

    private static void notifyFailed(int reason) {
        HotspotListener target = listener.get();
        if (target != null) {
            target.failed(reason);
        }
    }

    @SuppressWarnings("deprecation")
    private static HotspotCredentials read(WifiManager.LocalOnlyHotspotReservation started) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            SoftApConfiguration config = started.getSoftApConfiguration();
            String ssid = config.getSsid();
            String password = config.getPassphrase();
            if (ssid == null || password == null) {
                return null;
            }
            return new HotspotCredentials(ssid, password,
                    config.getSecurityType() == SoftApConfiguration.SECURITY_TYPE_WPA3_SAE);
        }
        WifiConfiguration config = started.getWifiConfiguration();
        if (config == null || config.SSID == null || config.preSharedKey == null) {
            return null;
        }
        return new HotspotCredentials(unquote(config.SSID), unquote(config.preSharedKey), false);
    }

    private static String unquote(String value) {
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }

}
