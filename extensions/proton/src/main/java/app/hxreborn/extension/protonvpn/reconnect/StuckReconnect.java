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

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import android.content.Context;
import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.protonvpn.connection.VpnConnection;

@SuppressWarnings("unused")
public final class StuckReconnect {

    static final String KEY = "vpn_reconnect_when_stuck";

    private static final String REASON = "Reconnect when stuck";

    private static final Set<String> RETRYABLE_ERRORS = Collections
        .unmodifiableSet(new HashSet<>(Arrays.asList("UNREACHABLE", "UNREACHABLE_INTERNAL")));

    private static Object connectionManager;

    private static Object state;

    private static StuckWatch watch;

    private StuckReconnect() {

    }

    static boolean isEnabled() {
        return PatchSettings.isEnabled(KEY, true);
    }

    static synchronized void setEnabled(boolean enabled) {
        PatchSettings.setEnabled(KEY, enabled);
        updateWatch();
    }

    public static synchronized void onConnect(Object manager) {
        connectionManager = manager;
        if (!VpnConnection.isStartingReconnect()) {
            stopWatch();
        }
    }

    public static synchronized void onState(Object newState) {
        state = newState;
        updateWatch();
    }

    public static synchronized void onUserDisconnect() {
        connectionManager = null;
        stopWatch();
    }

    public static void onDisconnecting(Object trigger) {
        if (trigger != null) {
            onUserDisconnect();
        }
    }

    static synchronized void reconnect() {
        final Serializable target = (connectionManager != null) ? VpnConnection.restorableConnection(connectionManager)
                : null;
        if (target != null) {
            VpnConnection.reconnect(connectionManager, target, REASON);
        }
    }

    private static void updateWatch() {
        final Context context = Utils.getContext();
        if (context != null && connectionManager != null && isStuck(state) && isEnabled()) {
            watch(context).start();
        } else {
            stopWatch();
        }
    }

    private static void stopWatch() {
        if (watch != null) {
            watch.stop();
        }
    }

    private static StuckWatch watch(Context context) {
        if (watch == null) {
            watch = new StuckWatch(context.getApplicationContext());
        }
        return watch;
    }

    private static boolean isStuck(Object state) {
        return isConnecting(state) || RETRYABLE_ERRORS.contains(errorType(state));
    }

    static boolean isConnecting(Object state) {
        return false;
    }

    static String errorType(Object state) {
        return null;
    }

}
