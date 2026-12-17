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
package app.hxreborn.extension.protonvpn.splittunneling;

import java.lang.ref.WeakReference;

import android.util.Log;

import app.hxreborn.extension.protonvpn.settings.VpnSettings;

@SuppressWarnings("unused")
public final class SplitTunnelingReconnect {

    static final String RECONNECT_REQUESTED = "Asked the app to reconnect for the changed rules";

    private static volatile WeakReference<Object> resultHandler = new WeakReference<>(null);

    private SplitTunnelingReconnect() {

    }

    public static void captureResultHandler(Object handler) {
        resultHandler = new WeakReference<>(handler);
    }

    static boolean requestReconnect() {
        final Object handler = resultHandler.get();
        if (handler == null) {
            Log.w(VpnSettings.LOG_TAG, "No split tunneling screen result handler yet, the rules apply on reconnect");
            return false;
        }

        invokeResultHandler(handler, Boolean.TRUE);
        Log.i(VpnSettings.LOG_TAG, RECONNECT_REQUESTED);
        return true;
    }

    static void invokeResultHandler(Object handler, Object changed) {

    }

}
