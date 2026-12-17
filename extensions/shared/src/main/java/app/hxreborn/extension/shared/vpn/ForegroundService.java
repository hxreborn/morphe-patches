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
package app.hxreborn.extension.shared.vpn;

import android.app.Notification;
import android.app.Service;
import android.os.Build;
import android.util.Log;

@SuppressWarnings("unused")
public final class ForegroundService {

    private static final String TAG = "ForegroundService";

    private ForegroundService() {

    }

    public static boolean start(Service service, int id, Notification notification, int type) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                service.startForeground(id, notification, type);
            } else {
                service.startForeground(id, notification);
            }
            return true;
        } catch (RuntimeException ex) {
            Log.w(TAG, "startForeground failed for notification " + id, ex);
            service.stopSelf();
            return false;
        }
    }

}
