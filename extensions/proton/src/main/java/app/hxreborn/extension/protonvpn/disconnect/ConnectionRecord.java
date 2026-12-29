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
package app.hxreborn.extension.protonvpn.disconnect;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.util.Log;

import app.hxreborn.extension.protonvpn.settings.VpnSettings;

final class ConnectionRecord {

    private static final String PREFERENCES = "hx_vpn_disconnect_warning";

    private static final String BOOT_COUNT_KEY = "connected_boot_count";

    private static final String INSTALL_TIME_KEY = "connected_install_time";

    private static final int UNKNOWN_BOOT_COUNT = -1;

    private final Context context;

    ConnectionRecord(Context context) {
        this.context = context;
    }

    void save() {
        preferences().edit().putInt(BOOT_COUNT_KEY, bootCount()).putLong(INSTALL_TIME_KEY, installTime()).apply();
    }

    void clear() {
        preferences().edit().clear().apply();
    }

    boolean isCurrent() {
        final SharedPreferences preferences = preferences();
        return preferences.getInt(BOOT_COUNT_KEY, UNKNOWN_BOOT_COUNT) == bootCount()
                && preferences.getLong(INSTALL_TIME_KEY, 0L) == installTime();
    }

    private int bootCount() {
        return Settings.Global.getInt(this.context.getContentResolver(), Settings.Global.BOOT_COUNT, 0);
    }

    private long installTime() {
        try {
            return this.context.getPackageManager().getPackageInfo(this.context.getPackageName(), 0).lastUpdateTime;
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(VpnSettings.LOG_TAG, "Install time lookup failed", ex);
            return 0L;
        }
    }

    private SharedPreferences preferences() {
        return this.context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

}
