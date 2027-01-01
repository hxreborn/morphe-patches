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
package hx.tabs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import hx.util.Logs;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class HomeCatalog {

    private static final String PREFERENCES_NAME = "hx_moviebox_home";

    private static final String TABS_KEY = "tabs";

    private static final String PAGE_KEY_PREFIX = "rows_";

    private static final Set<String> HIDEABLE_BOTTOM_TABS = new HashSet<>(Arrays.asList("SHORTTV", "NOVEL"));

    private static final String LINE = "\n";

    private final SharedPreferences preferences;

    public HomeCatalog(Context context) {
        this.preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    void recordTabs(JSONObject data) {
        save(TABS_KEY, data.toString());
    }

    void recordRows(String tabId, int page, boolean lastPage, List<HomeRow> rows) {
        StringBuilder sb = new StringBuilder();
        for (HomeRow row : rows) {
            sb.append(row.serialize()).append(LINE);
        }
        save(pageKey(tabId, page), sb.toString());
        if (lastPage) {
            removePagesAfter(tabId, page);
        }
    }

    public boolean isRecorded(String tabId) {
        return isRecorded(tabId, HomeRowsFilter.FIRST_PAGE);
    }

    boolean isRecorded(String tabId, int page) {
        return this.preferences.contains(pageKey(tabId, page));
    }

    JSONObject tabs() {
        String saved = this.preferences.getString(TABS_KEY, null);
        if (saved == null) {
            return null;
        }
        try {
            return new JSONObject(saved);
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "recorded home categories not read");
            return null;
        }
    }

    public List<HomeCategory> categories() {
        JSONObject homeTab = HomeTabs.homeTab(tabs());
        JSONArray subTabs = (homeTab != null) ? homeTab.optJSONArray("subTabs") : null;
        if (subTabs == null) {
            return Collections.emptyList();
        }
        List<HomeCategory> categories = new ArrayList<>();
        for (int i = 0; i < subTabs.length(); i++) {
            JSONObject subTab = subTabs.optJSONObject(i);
            if (subTab != null && !subTab.optString("tabCode").isEmpty()) {
                categories.add(new HomeCategory(subTab.optString("tabCode"), subTab.optString("tabId"),
                        subTab.optString("name"), subTab.optString("type")));
            }
        }
        return categories;
    }

    public List<HomeCategory> bottomTabs() {
        JSONObject tabs = tabs();
        JSONArray bottomTabs = (tabs != null) ? tabs.optJSONArray("bottomTabs") : null;
        if (bottomTabs == null) {
            return Collections.emptyList();
        }
        List<HomeCategory> hideable = new ArrayList<>();
        for (int i = 0; i < bottomTabs.length(); i++) {
            JSONObject tab = bottomTabs.optJSONObject(i);
            String code = (tab != null) ? tab.optString(HomeTabs.BOTTOM_TAB_CODE) : "";
            if (HIDEABLE_BOTTOM_TABS.contains(code)) {
                hideable.add(new HomeCategory(code, "", tab.optString("name"), tab.optString("btTabType")));
            }
        }
        return hideable;
    }

    public List<HomeRow> rows(String tabId) {
        List<HomeRow> rows = new ArrayList<>();
        for (int page = HomeRowsFilter.FIRST_PAGE; isRecorded(tabId, page); page++) {
            for (String line : this.preferences.getString(pageKey(tabId, page), "").split(LINE)) {
                HomeRow row = HomeRow.parse(line);
                if (row != null && !row.isIn(rows)) {
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    private void removePagesAfter(String tabId, int lastPage) {
        SharedPreferences.Editor editor = this.preferences.edit();
        for (int page = lastPage + 1; this.preferences.contains(pageKey(tabId, page)); page++) {
            editor.remove(pageKey(tabId, page));
        }
        editor.apply();
    }

    private void save(String key, String value) {
        if (!value.equals(this.preferences.getString(key, null))) {
            this.preferences.edit().putString(key, value).apply();
        }
    }

    private static String pageKey(String tabId, int page) {
        return PAGE_KEY_PREFIX + tabId + "_" + page;
    }

}
