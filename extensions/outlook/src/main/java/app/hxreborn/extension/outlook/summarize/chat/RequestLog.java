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
package app.hxreborn.extension.outlook.summarize.chat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.outlook.settings.PatchSettings;
import app.hxreborn.extension.outlook.summarize.provider.ProviderConfig;
import app.hxreborn.extension.outlook.summarize.provider.ProviderEndpoint;

public final class RequestLog {

    static final int MAX_ENTRIES = 200;

    static final int MAX_DETAILED_ENTRIES = 50;

    static final String PREFERENCES_NAME = "hx_outlook_ai_request_log";

    private static final String ENTRIES_KEY = "entries";

    private static final String COUNT_KEY = "entry_count";

    private static final Object STORE_LOCK = new Object();

    private final SharedPreferences preferences;

    RequestLog(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    static RequestLog forContext(Context context) {
        return new RequestLog(
                context.getApplicationContext().getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE));
    }

    void record(RequestKind kind, ProviderConfig config, Exchange exchange, ChatReply reply, String endedBy) {
        if (!exchange.wasSent()) {
            return;
        }
        String host = ProviderEndpoint.host(config.baseUrl());
        boolean ended = !endedBy.isEmpty();
        ChatFailure failure = (!ended && reply != null && !reply.isSuccess()) ? reply.failure() : null;
        String model = (kind == RequestKind.MODEL_LIST) ? "" : config.model();
        LoggedRequest entry = new LoggedRequest(System.currentTimeMillis(), kind, (host != null) ? host : "", model,
                exchange.status(), failure, endedBy, exchange.durationMs(), exchange.promptTokens(),
                exchange.completionTokens(), exchange.totalTokens(), details(exchange, config.apiKey()));
        synchronized (STORE_LOCK) {
            try {
                JSONArray stored = readArray();
                JSONArray updated = new JSONArray().put(entry.toJson());
                for (int index = 0; index < stored.length() && updated.length() < MAX_ENTRIES; index++) {
                    Object older = stored.opt(index);
                    if (updated.length() >= MAX_DETAILED_ENTRIES && older instanceof JSONObject) {
                        ((JSONObject) older).remove(LoggedRequest.DETAILS_FIELD);
                    }
                    updated.put(older);
                }
                if (!this.preferences.edit()
                    .putString(ENTRIES_KEY, updated.toString())
                    .putInt(COUNT_KEY, updated.length())
                    .commit()) {
                    Log.w(PatchSettings.LOG_TAG, "Request log entry could not be saved");
                }
            } catch (JSONException ex) {
                Log.w(PatchSettings.LOG_TAG, "Request log entry could not be written");
            }
        }
    }

    public void watch(SharedPreferences.OnSharedPreferenceChangeListener listener) {
        this.preferences.registerOnSharedPreferenceChangeListener(listener);
    }

    public void unwatch(SharedPreferences.OnSharedPreferenceChangeListener listener) {
        this.preferences.unregisterOnSharedPreferenceChangeListener(listener);
    }

    public List<LoggedRequest> entries() {
        JSONArray stored;
        synchronized (STORE_LOCK) {
            stored = readArray();
        }
        List<LoggedRequest> entries = new ArrayList<>();
        for (int index = 0; index < stored.length(); index++) {
            JSONObject json = stored.optJSONObject(index);
            LoggedRequest entry = (json != null) ? LoggedRequest.fromJson(json) : null;
            if (entry != null) {
                entries.add(entry);
            }
        }
        return Collections.unmodifiableList(entries);
    }

    public int size() {
        synchronized (STORE_LOCK) {
            try {
                if (this.preferences.contains(COUNT_KEY)) {
                    return this.preferences.getInt(COUNT_KEY, 0);
                }
            } catch (ClassCastException ex) {
                Log.w(PatchSettings.LOG_TAG, "Request log count has an unexpected type");
            }
            int count = readArray().length();
            this.preferences.edit().putInt(COUNT_KEY, count).apply();
            return count;
        }
    }

    private static String details(Exchange exchange, String apiKey) {
        String text = exchange.requestText();
        if (exchange.hasResponse()) {
            text = text + "\n\n" + exchange.responseText();
        }
        return exchange.redactSecrets(text, apiKey);
    }

    public boolean clear() {
        synchronized (STORE_LOCK) {
            Map<String, ?> before = this.preferences.getAll();
            if (!this.preferences.edit().remove(ENTRIES_KEY).remove(COUNT_KEY).commit()) {
                Log.w(PatchSettings.LOG_TAG, "Request log could not be cleared");
                restore(before);
                return false;
            }
            return true;
        }
    }

    private void restore(Map<String, ?> before) {
        SharedPreferences.Editor restore = this.preferences.edit();
        Object entries = before.get(ENTRIES_KEY);
        if (entries instanceof String) {
            restore.putString(ENTRIES_KEY, (String) entries);
        }
        Object count = before.get(COUNT_KEY);
        if (count instanceof Integer) {
            restore.putInt(COUNT_KEY, (Integer) count);
        }
        restore.apply();
    }

    private JSONArray readArray() {
        String stored;
        try {
            stored = this.preferences.getString(ENTRIES_KEY, "");
        } catch (ClassCastException ex) {
            Log.w(PatchSettings.LOG_TAG, "Request log has an unexpected type");
            return new JSONArray();
        }
        if (stored == null || stored.isEmpty()) {
            return new JSONArray();
        }
        try {
            return new JSONArray(stored);
        } catch (JSONException ex) {
            Log.w(PatchSettings.LOG_TAG, "Request log is not valid JSON");
            return new JSONArray();
        }
    }

}
