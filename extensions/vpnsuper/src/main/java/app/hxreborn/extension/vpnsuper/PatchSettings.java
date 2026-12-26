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
package app.hxreborn.extension.vpnsuper;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

import app.hxreborn.extension.vpnsuper.settings.AppliedPatches;

public final class PatchSettings {

    public static final String LOG_TAG = "hxVpnSuper";

    public static final String DISCONNECT_FROM_NOTIFICATION = "disconnect_from_notification";

    public static final String PREFERENCES_NAME = "hx_vpnsuper_patches";

    private PatchSettings() {
    }

    public static boolean isDisconnectFromNotificationEnabled(Context context) {
        return AppliedPatches.isApplied(AppliedPatches.DISCONNECT_FROM_NOTIFICATION)
                && isEnabled(context, DISCONNECT_FROM_NOTIFICATION);
    }

    @SuppressWarnings("SameParameterValue")
    public static boolean isEnabled(Context context, String key) {
        return preferences(context).getBoolean(key, true);
    }

    @SuppressLint("ApplySharedPref")
    public static boolean setEnabled(Context context, String key, boolean enabled) {
        return preferences(context).edit().putBoolean(key, enabled).commit();
    }

    @SuppressLint("ApplySharedPref")
    public static void resetToDefaults(Context context) {
        preferences(context).edit().clear().commit();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

}
