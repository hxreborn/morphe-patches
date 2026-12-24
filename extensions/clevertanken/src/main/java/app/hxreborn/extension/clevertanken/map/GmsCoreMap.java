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
package app.hxreborn.extension.clevertanken.map;

import java.io.File;

import android.Manifest;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.util.Log;
import android.view.Gravity;
import android.widget.TextView;

@SuppressWarnings("unused")
public final class GmsCoreMap {

    private static final String LOG_TAG = "hxCleverTanken";

    private static final int SERVICES_AVAILABLE = 0;

    private static final int SERVICES_MISSING = 1;

    private static final int LARGER_THAN_ANY_SCREEN_PX = 0x7fff;

    private static final int MESSAGE_PADDING_DP = 24;

    private GmsCoreMap() {
    }

    public static int getServicesStatus(Context context, String gmsCorePackage) {
        String appArchitecture = getArchitecture(context.getApplicationInfo());
        try {
            String gmsCoreArchitecture = getArchitecture(
                    context.getPackageManager().getApplicationInfo(gmsCorePackage, 0));
            if (gmsCoreArchitecture.equals(appArchitecture)) {
                return SERVICES_AVAILABLE;
            }
            Log.w(LOG_TAG, "GmsCore is installed for " + gmsCoreArchitecture + ", the map needs " + appArchitecture);
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(LOG_TAG, "GmsCore is not installed", ex);
        }
        return SERVICES_MISSING;
    }

    public static boolean canShowPosition(Context gmsCoreContext, boolean requested) {
        return requested && isGranted(gmsCoreContext, Manifest.permission.ACCESS_COARSE_LOCATION)
                && isGranted(gmsCoreContext, Manifest.permission.ACCESS_FINE_LOCATION)
                && (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
                        || isGranted(gmsCoreContext, Manifest.permission.ACCESS_BACKGROUND_LOCATION));
    }

    public static void styleUnavailableMessage(TextView message) {
        int padding = Math.round(MESSAGE_PADDING_DP * message.getResources().getDisplayMetrics().density);
        message.setPadding(padding, padding, padding, padding);
        message.setMinimumWidth(LARGER_THAN_ANY_SCREEN_PX);
        message.setMinimumHeight(LARGER_THAN_ANY_SCREEN_PX);
        message.setGravity(Gravity.CENTER);
        message.setTextColor(Color.WHITE);
    }

    private static boolean isGranted(Context gmsCoreContext, String permission) {
        if (gmsCoreContext.getPackageManager()
            .checkPermission(permission, gmsCoreContext.getPackageName()) == PackageManager.PERMISSION_GRANTED) {
            return true;
        }
        Log.w(LOG_TAG, "The map hides the position, GmsCore lacks " + permission);
        return false;
    }

    private static String getArchitecture(ApplicationInfo application) {
        return new File(application.nativeLibraryDir).getName();
    }

}
