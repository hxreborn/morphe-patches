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

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import android.app.AppOpsManager;
import android.content.Context;
import android.content.Intent;
import android.os.Process;
import android.util.Log;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.protonvpn.connection.VpnNetworks;
import app.hxreborn.extension.protonvpn.settings.VpnSettings;
import app.hxreborn.extension.shared.streams.Streams;

final class DefaultConnection {

    static final String ACTION_CONNECT = "ACTION_CONNECT";

    static final String ACTION_DISCONNECT = "ACTION_DISCONNECT";

    static final String TILE_STATE_FILE = "datastore/quick_tile";

    private static final String SIGNED_IN_FIELD = "isLoggedIn";

    private static final String VPN_OPERATION = "android:activate_vpn";

    private final Context context;

    DefaultConnection(Context context) {
        this.context = context;
    }

    boolean canStart() {
        if (!isSignedIn()) {
            Log.i(VpnSettings.LOG_TAG, "Wi-Fi joined, no account signed in");
            return false;
        }
        if (!isVpnAllowed()) {
            Log.i(VpnSettings.LOG_TAG, "Wi-Fi joined, VPN permission missing");
            return false;
        }
        if (VpnNetworks.isAnyPresent(this.context)) {
            Log.i(VpnSettings.LOG_TAG, "Wi-Fi joined, a VPN is already running");
            return false;
        }
        return true;
    }

    void start() {
        send(ACTION_CONNECT);
    }

    void stop() {
        send(ACTION_DISCONNECT);
    }

    private void send(String action) {
        this.context.sendBroadcast(new Intent(this.context, quickTileReceiver()).setAction(action)
            .addFlags(Intent.FLAG_RECEIVER_FOREGROUND));
    }

    private boolean isSignedIn() {
        final File file = new File(this.context.getFilesDir(), TILE_STATE_FILE);
        if (!file.exists()) {
            return false;
        }
        try (InputStream input = new FileInputStream(file)) {
            return new JSONObject(new String(Streams.readAll(input), StandardCharsets.UTF_8))
                .optBoolean(SIGNED_IN_FIELD);
        } catch (IOException | JSONException ex) {
            Log.w(VpnSettings.LOG_TAG, "Sign-in state lookup failed: " + ex.getClass().getSimpleName());
            return false;
        }
    }

    private boolean isVpnAllowed() {
        final AppOpsManager operations = (AppOpsManager) this.context.getSystemService(Context.APP_OPS_SERVICE);
        return operations.checkOpNoThrow(VPN_OPERATION, Process.myUid(),
                this.context.getPackageName()) == AppOpsManager.MODE_ALLOWED;
    }

    static Class<?> quickTileReceiver() {
        return null;
    }

}
