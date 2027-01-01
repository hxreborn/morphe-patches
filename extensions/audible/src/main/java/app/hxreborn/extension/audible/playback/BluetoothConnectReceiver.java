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
package app.hxreborn.extension.audible.playback;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.SystemClock;

@SuppressWarnings("unused")
public final class BluetoothConnectReceiver extends BroadcastReceiver {

    private static final long AUTOPLAY_WINDOW_MS = 10_000;

    private static volatile long autoplayWindowEnd;

    public static boolean consumeRecentConnection() {
        boolean recent = SystemClock.elapsedRealtime() < autoplayWindowEnd;
        autoplayWindowEnd = 0;
        return recent;
    }

    public static void requestPermission(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && activity
            .checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            activity.requestPermissions(new String[] { Manifest.permission.BLUETOOTH_CONNECT }, 0);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        int state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_DISCONNECTED);
        if (state == BluetoothProfile.STATE_CONNECTED) {
            autoplayWindowEnd = SystemClock.elapsedRealtime() + AUTOPLAY_WINDOW_MS;
        }
    }

}
