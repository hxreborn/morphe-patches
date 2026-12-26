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
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class HomeRowsPage {

    final List<HomeRow> rows = new ArrayList<>();

    final boolean hasMore;

    final boolean everyRowHidden;

    final String body;

    HomeRowsPage(String received, String tabId, int requestedPage, HomeRowsFilter filter) throws JSONException {
        JSONObject root = new JSONObject(received);
        JSONObject data = root.optJSONObject("data");
        JSONArray items = (data != null) ? data.optJSONArray("items") : null;
        this.hasMore = data != null && data.optBoolean("hasMore");
        for (int i = 0; items != null && i < items.length(); i++) {
            this.rows.add(HomeRow.fromItem(tabId, items.getJSONObject(i)));
        }
        if (data == null || filter.isEmpty()) {
            this.everyRowHidden = false;
            this.body = received;
            return;
        }
        this.everyRowHidden = filter.hideRows(data, tabId, requestedPage);
        this.body = root.toString();
    }

}
