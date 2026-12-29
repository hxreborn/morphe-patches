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

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.provider.Settings;

final class WifiVisit {

    static final long ENDS_AFTER_MS = 120_000L;

    static final String PREFERENCES = "hx_vpn_wifi_connect";

    private static final String BOOT_COUNT_KEY = "boot_count";

    private static final String NETWORK_KEY = "network";

    private static final String TRAITS_HASH_KEY = "traits_hash";

    private static final String AWAY_SINCE_KEY = "away_since";

    private static final String CONNECTED_BY_PATCH_KEY = "connected_by_patch";

    private static final long NO_NETWORK = 0L;

    private static final int UNKNOWN_BOOT_COUNT = -1;

    private final Context context;

    private final SharedPreferences preferences;

    WifiVisit(Context context) {
        this.context = context;
        this.preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    void forgetAfterRestart() {
        final int bootCount = Settings.Global.getInt(this.context.getContentResolver(), Settings.Global.BOOT_COUNT, 0);
        if (this.preferences.getInt(BOOT_COUNT_KEY, UNKNOWN_BOOT_COUNT) != bootCount) {
            this.preferences.edit().clear().putInt(BOOT_COUNT_KEY, bootCount).apply();
        }
    }

    void begin(WifiNetwork wifi) {
        this.preferences.edit()
            .putLong(NETWORK_KEY, wifi.getHandle())
            .putInt(TRAITS_HASH_KEY, wifi.getTraitsHash())
            .remove(AWAY_SINCE_KEY)
            .apply();
    }

    void end() {
        this.preferences.edit().remove(NETWORK_KEY).remove(TRAITS_HASH_KEY).remove(AWAY_SINCE_KEY).apply();
    }

    boolean exists() {
        return networkHandle() != NO_NETWORK;
    }

    long networkHandle() {
        return this.preferences.getLong(NETWORK_KEY, NO_NETWORK);
    }

    boolean includes(WifiNetwork wifi) {
        if (!exists()) {
            return false;
        }
        return networkHandle() == wifi.getHandle()
                || (this.preferences.getInt(TRAITS_HASH_KEY, 0) == wifi.getTraitsHash() && remainingMs() > 0L);
    }

    void markAway() {
        if (!this.preferences.contains(AWAY_SINCE_KEY)) {
            this.preferences.edit().putLong(AWAY_SINCE_KEY, SystemClock.elapsedRealtime()).apply();
        }
    }

    long remainingMs() {
        final long now = SystemClock.elapsedRealtime();
        return this.preferences.getLong(AWAY_SINCE_KEY, now) + ENDS_AFTER_MS - now;
    }

    boolean isConnectedByPatch() {
        return this.preferences.getBoolean(CONNECTED_BY_PATCH_KEY, false);
    }

    void setConnectedByPatch(boolean connectedByPatch) {
        this.preferences.edit().putBoolean(CONNECTED_BY_PATCH_KEY, connectedByPatch).apply();
    }

}
