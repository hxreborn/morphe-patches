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
package app.hxreborn.extension.netanalyzer.lan;

import java.util.Iterator;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import org.json.JSONException;
import org.json.JSONObject;

public final class LanNames {

    public static final int NAME = 0;

    static final int MAC = 1;

    static final int VENDOR = 2;

    private static final String TAG = "hxNetAnalyzer";

    private static final String PREFERENCES = "hxLanCustomNames";

    private static final String NAMES_KEY = "names";

    private static final String[] FIELDS = { "name", "mac", "vendor" };

    private static JSONObject names = new JSONObject();

    private static SharedPreferences preferences;

    private static volatile String currentNetwork;

    private LanNames() {
    }

    public static synchronized void load(Context context) {
        if (preferences != null) {
            return;
        }
        preferences = context.getApplicationContext().getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        try {
            names = new JSONObject(preferences.getString(NAMES_KEY, "{}"));
        } catch (JSONException ex) {
            Log.e(TAG, "Cannot read the custom LAN names", ex);
        }
    }

    public static void setCurrentNetwork(String network) {
        currentNetwork = network;
    }

    public static String currentNetwork() {
        return currentNetwork;
    }

    public static synchronized String[] get(String network, String ip) {
        final JSONObject entry = (network != null) ? entry(network, ip) : null;
        if (entry == null) {
            return null;
        }
        final String[] values = new String[FIELDS.length];
        for (int i = 0; i < FIELDS.length; i++) {
            values[i] = entry.optString(FIELDS[i], "");
        }
        return values;
    }

    static synchronized void put(String network, String ip, String[] values) {
        if (preferences == null || network == null) {
            return;
        }
        try {
            JSONObject devices = names.optJSONObject(network);
            if (devices == null) {
                devices = new JSONObject();
                names.put(network, devices);
            }
            if (isBlank(values)) {
                devices.remove(ip);
            } else {
                final JSONObject entry = new JSONObject();
                for (int i = 0; i < FIELDS.length; i++) {
                    entry.put(FIELDS[i], values[i]);
                }
                devices.put(ip, entry);
            }
            removeEmptyNetworks();
            preferences.edit().putString(NAMES_KEY, names.toString()).apply();
        } catch (JSONException ex) {
            Log.e(TAG, "Cannot save a custom LAN name", ex);
        }
    }

    private static JSONObject entry(String network, String ip) {
        final JSONObject devices = names.optJSONObject(network);
        return (devices != null) ? devices.optJSONObject(ip) : null;
    }

    private static void removeEmptyNetworks() {
        final Iterator<String> networks = names.keys();
        while (networks.hasNext()) {
            final JSONObject devices = names.optJSONObject(networks.next());
            if (devices == null || devices.length() == 0) {
                networks.remove();
            }
        }
    }

    private static boolean isBlank(String[] values) {
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

}
