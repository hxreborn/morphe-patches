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
package hx.gateway;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import hx.platform.InstalledApp;
import hx.util.Logs;
import org.json.JSONException;
import org.json.JSONObject;

public final class ClientIdentity {

    static final String DEVICE_ID = "device_id";

    private static final String PREFERENCES = "hx_client_identity";

    private static final String GUEST_LOGIN_TIME = "guest_login_time";

    private static final String[] REQUIRED_FIELDS = { "package_name", "version_code", DEVICE_ID, "gaid" };

    private final JSONObject fallback;

    private final SharedPreferences preferences;

    private final Set<String> reportedFields = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private volatile String deviceId;

    ClientIdentity(String fallback, SharedPreferences preferences) {
        try {
            this.fallback = new JSONObject(fallback);
        } catch (JSONException ex) {
            throw new IllegalArgumentException(ex);
        }
        this.preferences = preferences;
        this.deviceId = (preferences != null) ? preferences.getString(DEVICE_ID, null) : null;
    }

    public static ClientIdentity forInstalledApp() {
        return new ClientIdentity(ClientInfo.forInstalledApp(), appPreferences());
    }

    private static SharedPreferences appPreferences() {
        try {
            return InstalledApp.context().getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        } catch (ReflectiveOperationException ex) {
            Log.w(Logs.TAG, "app preferences unavailable, device id kept for this process only", ex);
            return null;
        }
    }

    String deviceId() {
        return this.deviceId;
    }

    synchronized void replaceDeviceId(String rejected) {
        if (!Objects.equals(rejected, this.deviceId)) {
            return;
        }
        useDeviceId(newDeviceId());
        Log.w(Logs.TAG, "upgrade notice for " + ((rejected != null) ? "the sent device id" : "the app's device id")
                + ", now sending a new one");
    }

    synchronized void useDeviceId(String deviceId) {
        this.deviceId = deviceId;
        if (this.preferences != null) {
            this.preferences.edit().putString(DEVICE_ID, deviceId).apply();
        }
    }

    synchronized boolean tryRecordGuestLogin(long nowMs, long pauseMs) {
        if (this.preferences == null) {
            return false;
        }
        long elapsedMs = nowMs - this.preferences.getLong(GUEST_LOGIN_TIME, 0);
        if (elapsedMs >= 0 && elapsedMs < pauseMs) {
            return false;
        }
        return this.preferences.edit().putLong(GUEST_LOGIN_TIME, nowMs).commit();
    }

    static String newDeviceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    String rewrite(String clientInfo) {
        JSONObject info;
        try {
            info = new JSONObject(clientInfo);
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "client info not rewritten");
            return clientInfo;
        }
        boolean changed = false;
        String deviceId = this.deviceId;
        if (deviceId != null && !deviceId.equals(info.optString(DEVICE_ID))) {
            put(info, DEVICE_ID, deviceId);
            changed = true;
        }
        for (String field : REQUIRED_FIELDS) {
            if ((info.isNull(field) || info.optString(field).isEmpty()) && this.fallback.has(field)) {
                put(info, field, this.fallback.opt(field));
                reportMissing(field);
                changed = true;
            }
        }
        return changed ? info.toString() : clientInfo;
    }

    private static void put(JSONObject info, String field, Object value) {
        try {
            info.put(field, value);
        } catch (JSONException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private void reportMissing(String field) {
        if (this.reportedFields.add(field)) {
            Log.w(Logs.TAG, "client info had no " + field + ", sent the hook's own");
        }
    }

}
