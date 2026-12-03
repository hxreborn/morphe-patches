/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.pepper.alerts;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;

import app.hxreborn.extension.pepper.auth.SigningCredentials;

final class LocalAlertStore {

    static final int MAX_ALERTS = 20;

    private static final int DEFAULT_CHECK_INTERVAL_HOURS = 1;

    private static final String LOG_TAG = "hxPepper";

    private static final String PREFERENCES_NAME = "morphe_pepper_alerts";

    private static final String ALERTS_KEY = "alerts";

    private static final String SEEN_KEY_PREFIX = "seen_";

    private static final String CONSUMER_KEY_KEY = "consumer_key";

    private static final String CONSUMER_SECRET_KEY = "consumer_secret";

    private static final String CLOUDFLARE_SECRET_KEY = "cloudflare_secret";

    private static final String CHECK_ON_APP_LAUNCH_KEY = "check_on_app_launch";

    private static final String CHECK_INTERVAL_HOURS_KEY = "check_interval_hours";

    private static final int MAX_REMEMBERED_DEALS = 200;

    private static final Object LOCK = new Object();

    private final SharedPreferences preferences;

    LocalAlertStore(Context context) {
        this.preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    List<LocalAlert> alerts() {
        synchronized (LOCK) {
            return readAlerts();
        }
    }

    boolean isEmpty() {
        return alerts().isEmpty();
    }

    boolean hasKeyword(String keyword) {
        String normalized = keyword.trim().toLowerCase(Locale.ROOT);
        for (LocalAlert alert : alerts()) {
            if (alert.normalizedKeyword().equals(normalized)) {
                return true;
            }
        }
        return false;
    }

    LocalAlert add(LocalAlert alert) {
        synchronized (LOCK) {
            List<LocalAlert> alerts = readAlerts();
            for (LocalAlert existing : alerts) {
                if (existing.hasSameCriteria(alert)) {
                    return existing;
                }
            }
            if (alerts.size() >= MAX_ALERTS) {
                return null;
            }
            alerts.add(alert);
            writeAlerts(alerts);
            return alert;
        }
    }

    void remove(String alertId) {
        synchronized (LOCK) {
            List<LocalAlert> alerts = readAlerts();
            Iterator<LocalAlert> iterator = alerts.iterator();
            while (iterator.hasNext()) {
                if (iterator.next().getId().equals(alertId)) {
                    iterator.remove();
                }
            }
            this.preferences.edit().putString(ALERTS_KEY, serialize(alerts)).remove(SEEN_KEY_PREFIX + alertId).commit();
        }
    }

    Set<String> seenDealIds(String alertId) {
        synchronized (LOCK) {
            String stored = this.preferences.getString(SEEN_KEY_PREFIX + alertId, null);
            if (stored == null) {
                return null;
            }
            Set<String> ids = new LinkedHashSet<>();
            try {
                JSONArray array = new JSONArray(stored);
                for (int index = 0; index < array.length(); index++) {
                    ids.add(array.getString(index));
                }
            } catch (JSONException ex) {
                Log.w(LOG_TAG, "Seen deals could not be read", ex);
            }
            return ids;
        }
    }

    void rememberDealIds(String alertId, Collection<String> dealIds) {
        synchronized (LOCK) {
            Set<String> previous = seenDealIds(alertId);
            Set<String> merged = (previous != null) ? new LinkedHashSet<>(previous) : new LinkedHashSet<String>();
            merged.addAll(dealIds);
            if (previous != null && merged.size() == previous.size()) {
                return;
            }
            List<String> kept = new ArrayList<>(merged);
            if (kept.size() > MAX_REMEMBERED_DEALS) {
                kept = kept.subList(kept.size() - MAX_REMEMBERED_DEALS, kept.size());
            }
            this.preferences.edit().putString(SEEN_KEY_PREFIX + alertId, new JSONArray(kept).toString()).commit();
        }
    }

    boolean checksOnAppLaunch() {
        return this.preferences.getBoolean(CHECK_ON_APP_LAUNCH_KEY, false);
    }

    int checkIntervalHours() {
        return this.preferences.getInt(CHECK_INTERVAL_HOURS_KEY, DEFAULT_CHECK_INTERVAL_HOURS);
    }

    void saveCheckOnAppLaunch() {
        this.preferences.edit().putBoolean(CHECK_ON_APP_LAUNCH_KEY, true).commit();
    }

    void saveCheckIntervalHours(int hours) {
        this.preferences.edit()
            .putBoolean(CHECK_ON_APP_LAUNCH_KEY, false)
            .putInt(CHECK_INTERVAL_HOURS_KEY, hours)
            .commit();
    }

    void rememberConsumer(String key, String secret) {
        this.preferences.edit().putString(CONSUMER_KEY_KEY, key).putString(CONSUMER_SECRET_KEY, secret).apply();
    }

    void rememberCloudflareSecret(String secret) {
        this.preferences.edit().putString(CLOUDFLARE_SECRET_KEY, secret).apply();
    }

    SigningCredentials credentials() {
        String key = this.preferences.getString(CONSUMER_KEY_KEY, null);
        String secret = this.preferences.getString(CONSUMER_SECRET_KEY, null);
        String cloudflare = this.preferences.getString(CLOUDFLARE_SECRET_KEY, null);
        if (isBlank(key) || isBlank(secret) || isBlank(cloudflare)) {
            return null;
        }
        return new SigningCredentials(key, secret, cloudflare);
    }

    private List<LocalAlert> readAlerts() {
        List<LocalAlert> alerts = new ArrayList<>();
        String stored = this.preferences.getString(ALERTS_KEY, null);
        if (stored == null) {
            return alerts;
        }
        try {
            JSONArray array = new JSONArray(stored);
            for (int index = 0; index < array.length(); index++) {
                alerts.add(LocalAlert.fromJson(array.getJSONObject(index)));
            }
        } catch (JSONException ex) {
            Log.w(LOG_TAG, "Local alerts could not be read", ex);
        }
        return alerts;
    }

    private void writeAlerts(List<LocalAlert> alerts) {
        this.preferences.edit().putString(ALERTS_KEY, serialize(alerts)).commit();
    }

    private static String serialize(List<LocalAlert> alerts) {
        JSONArray array = new JSONArray();
        try {
            for (LocalAlert alert : alerts) {
                array.put(alert.toJson());
            }
        } catch (JSONException ex) {
            throw new IllegalStateException("Local alerts could not be serialized", ex);
        }
        return array.toString();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isEmpty();
    }

}
