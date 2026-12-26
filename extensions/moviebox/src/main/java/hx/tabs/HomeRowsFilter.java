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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class HomeRowsFilter {

    static final int FIRST_PAGE = 1;

    static final String TRENDING_TAB_ID = "1";

    private static final String BLANK_ROW_TYPE = "SUBJECTS_MOVIE";

    private static final String SPACER_ROW_TYPE = "CUSTOM";

    private static final String SPACER_TITLE = "\u00a0";

    private static final int SPACER_ROWS = 3;

    private static final List<String> ROW_LISTS = Collections
        .unmodifiableList(Arrays.asList("groups", "subjects", "icons", "rankings", "filters", "liveList", "postData"));

    private final List<HomeRow> hidden;

    private final String versionMark;

    HomeRowsFilter(Set<String> savedRows) {
        this.hidden = HiddenHomeItems.parseRows(savedRows);
        this.versionMark = HiddenHomeItems.versionMark(savedRows);
    }

    boolean isEmpty() {
        return this.versionMark.isEmpty();
    }

    boolean hideRows(JSONObject data, String tabId, int page) throws JSONException {
        JSONArray items = data.optJSONArray("items");
        boolean everyRowHidden = false;
        if (items != null && items.length() > 0) {
            JSONArray visible = visibleItems(items, tabId);
            everyRowHidden = visible.length() == 0;
            data.put("items", withSpaceForHiddenRows(visible, tabId, page));
        }
        String version = data.optString("version");
        if (!version.isEmpty() && !HiddenHomeItems.hasVersionMark(version)) {
            data.put("version", version + this.versionMark);
        }
        return everyRowHidden;
    }

    private JSONArray visibleItems(JSONArray items, String tabId) throws JSONException {
        JSONArray visible = new JSONArray();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            if (!HomeRow.fromItem(tabId, item).isIn(this.hidden)) {
                visible.put(item);
            }
        }
        return visible;
    }

    private static JSONArray withSpaceForHiddenRows(JSONArray visible, String tabId, int page) throws JSONException {
        if (page == FIRST_PAGE && TRENDING_TAB_ID.equals(tabId) && !fillsSearchBarSpace(visible.optJSONObject(0))) {
            return withSpacers(visible);
        }
        return (visible.length() > 0) ? visible : new JSONArray().put(emptyRow(BLANK_ROW_TYPE, ""));
    }

    private static boolean fillsSearchBarSpace(JSONObject firstItem) {
        return firstItem != null && (HomeRow.isBanner(firstItem) || SPACER_TITLE.equals(firstItem.optString("title")));
    }

    private static JSONArray withSpacers(JSONArray visible) throws JSONException {
        JSONArray items = new JSONArray();
        for (int i = 0; i < SPACER_ROWS; i++) {
            items.put(emptyRow(SPACER_ROW_TYPE, SPACER_TITLE));
        }
        for (int i = 0; i < visible.length(); i++) {
            items.put(visible.get(i));
        }
        return items;
    }

    private static JSONObject emptyRow(String type, String title) throws JSONException {
        JSONObject row = new JSONObject().put("type", type).put("title", title).put("opId", "").put("deepLink", "");
        for (String list : ROW_LISTS) {
            row.put(list, new JSONArray());
        }
        return row;
    }

}
