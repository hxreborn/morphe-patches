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
package app.hxreborn.extension.shared.gms;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

@SuppressWarnings("unused")
public final class MapPosition {

    private static final String TAG = "hxMicroG";

    @SuppressLint("StaticFieldLeak")
    private static Context application;

    private MapPosition() {
    }

    static void useApplication(Context context) {
        application = context.getApplicationContext();
    }

    public static boolean canShow(boolean requested) {
        return requested && application != null && isGranted(Manifest.permission.ACCESS_COARSE_LOCATION)
                && isGranted(Manifest.permission.ACCESS_FINE_LOCATION) && (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
                        || isGranted(Manifest.permission.ACCESS_BACKGROUND_LOCATION));
    }

    private static boolean isGranted(String permission) {
        if (application.getPackageManager()
            .checkPermission(permission, MicroG.packageName()) == PackageManager.PERMISSION_GRANTED) {
            return true;
        }
        Log.w(TAG, "The map hides the position, " + MicroG.label() + " lacks " + permission);
        return false;
    }

}
