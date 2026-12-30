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
package app.hxreborn.extension.protonvpn.reconnect;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.util.Log;

import app.hxreborn.extension.protonvpn.settings.VpnSettings;

final class StuckWatch {

    static final long FIRST_DELAY_MS = 20_000L;

    static final long SECOND_DELAY_MS = 180_000L;

    static final long THIRD_DELAY_MS = 300_000L;

    private static final List<Long> DELAYS_MS = Collections
        .unmodifiableList(Arrays.asList(FIRST_DELAY_MS, SECOND_DELAY_MS, THIRD_DELAY_MS));

    private static final long WAKE_LOCK_MARGIN_MS = 2_000L;

    private static final String WAKE_LOCK_TAG = "hxProtonVpn:reconnect";

    private final Handler mainThread = new Handler(Looper.getMainLooper());

    private final Runnable nextTry = this::reconnect;

    private final Map<Network, Boolean> mobileByNetwork = new LinkedHashMap<>();

    private final Map<Network, Integer> triesByNetwork = new HashMap<>();

    private final ConnectivityManager connectivity;

    private final PowerManager.WakeLock wakeLock;

    private ConfirmedNetworkCallback callback;

    private Network currentNetwork;

    StuckWatch(Context context) {
        this.connectivity = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        final PowerManager power = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        this.wakeLock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKE_LOCK_TAG);
        this.wakeLock.setReferenceCounted(false);
    }

    @SuppressLint("MissingPermission")
    synchronized void start() {
        if (this.callback != null) {
            return;
        }
        this.callback = new ConfirmedNetworkCallback(this);
        this.connectivity.registerNetworkCallback(confirmedInternet(), this.callback);
    }

    synchronized void stop() {
        if (this.callback == null) {
            return;
        }
        cancelNextTry();
        this.connectivity.unregisterNetworkCallback(this.callback);
        this.callback = null;
        this.currentNetwork = null;
        this.mobileByNetwork.clear();
        this.triesByNetwork.clear();
    }

    synchronized void onNetworkConfirmed(ConfirmedNetworkCallback source, Network network, boolean mobile) {
        if (source == this.callback && this.mobileByNetwork.put(network, mobile) == null) {
            updateCurrentNetwork();
        }
    }

    synchronized void onNetworkLost(ConfirmedNetworkCallback source, Network network) {
        if (source == this.callback && this.mobileByNetwork.remove(network) != null) {
            updateCurrentNetwork();
        }
    }

    private void updateCurrentNetwork() {
        final Network preferred = preferredNetwork();
        if (Objects.equals(preferred, this.currentNetwork)) {
            return;
        }
        this.currentNetwork = preferred;
        if (preferred != null) {
            scheduleNextTry();
        } else {
            cancelNextTry();
        }
    }

    private Network preferredNetwork() {
        Network mobileNetwork = null;
        for (Map.Entry<Network, Boolean> entry : this.mobileByNetwork.entrySet()) {
            if (!entry.getValue()) {
                return entry.getKey();
            }
            mobileNetwork = entry.getKey();
        }
        return mobileNetwork;
    }

    private void reconnect() {
        if (beginTry()) {
            StuckReconnect.reconnect();
        }
    }

    private synchronized boolean beginTry() {
        if (this.currentNetwork == null) {
            return false;
        }
        final int tries = currentTries() + 1;
        this.triesByNetwork.put(this.currentNetwork, tries);
        Log.i(VpnSettings.LOG_TAG, "Stuck on connecting, try " + tries + " of " + DELAYS_MS.size());
        scheduleNextTry();
        return true;
    }

    private void scheduleNextTry() {
        cancelNextTry();
        final int tries = currentTries();
        if (tries == DELAYS_MS.size()) {
            return;
        }
        final long delayMs = DELAYS_MS.get(tries);
        if (tries == 0) {
            this.wakeLock.acquire(delayMs + WAKE_LOCK_MARGIN_MS);
        }
        this.mainThread.postDelayed(this.nextTry, delayMs);
    }

    private int currentTries() {
        final Integer tries = this.triesByNetwork.get(this.currentNetwork);
        return (tries != null) ? tries : 0;
    }

    private void cancelNextTry() {
        this.mainThread.removeCallbacks(this.nextTry);
        if (this.wakeLock.isHeld()) {
            this.wakeLock.release();
        }
    }

    private static NetworkRequest confirmedInternet() {
        return new NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
            .build();
    }

}
