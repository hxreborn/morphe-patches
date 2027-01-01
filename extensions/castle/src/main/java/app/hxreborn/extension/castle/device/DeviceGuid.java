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
package app.hxreborn.extension.castle.device;

import android.content.SharedPreferences;

@SuppressWarnings("unused")
public final class DeviceGuid {

    private static final String GUID_KEY = "hx_registered_device_guid";

    private static final String BLACKLISTED = "\"inBlacklist\":true";

    private static final ThreadLocal<Boolean> FLAGGED_REPLY = new ThreadLocal<>();

    private static final ThreadLocal<Boolean> RETRYING = new ThreadLocal<>();

    private static volatile SharedPreferences deviceStore;

    private static volatile byte[] responseKey;

    private DeviceGuid() {

    }

    public static String registeredGuid(SharedPreferences store) {
        deviceStore = store;
        return store.getString(GUID_KEY, null);
    }

    public static void observeResponseKey(byte[] key) {
        responseKey = key;
    }

    public static void observeResponse(String json) {
        FLAGGED_REPLY.set(json != null && json.contains(BLACKLISTED));
    }

    public static boolean shouldRetry(Object response, String clientType, String reportKey) {
        boolean flagged = Boolean.TRUE.equals(FLAGGED_REPLY.get()) && !Boolean.TRUE.equals(RETRYING.get());
        FLAGGED_REPLY.remove();
        boolean retry = flagged && replaceGuid(response.toString(), clientType, reportKey);
        RETRYING.set(retry);
        return retry;
    }

    private static boolean replaceGuid(String response, String clientType, String reportKey) {
        String guid = DeviceRegistration.register(response, clientType, reportKey, responseKey);
        if (guid == null) {
            return false;
        }
        deviceStore.edit().putString(GUID_KEY, guid).apply();
        return true;
    }

}
