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
package app.hxreborn.extension.pepper.alerts;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class DealResponse {

    private static final String DATA_KEY = "data";

    private static final String THREAD_ID_KEY = "thread_id";

    private static final String TITLE_KEY = "title";

    private static final String DEAL_URI_KEY = "deal_uri";

    private static final String SHAREABLE_LINK_KEY = "shareable_link";

    private static final String PRICE_DISPLAY_KEY = "price_display";

    private DealResponse() {
    }

    static List<Deal> parse(String body) throws JSONException {
        JSONArray threads = new JSONObject(body).getJSONArray(DATA_KEY);
        List<Deal> deals = new ArrayList<>(threads.length());
        for (int index = 0; index < threads.length(); index++) {
            JSONObject thread = threads.getJSONObject(index);
            String link = thread.optString(DEAL_URI_KEY, "");
            if (link.isEmpty()) {
                link = thread.optString(SHAREABLE_LINK_KEY, "");
            }
            if (!thread.has(THREAD_ID_KEY) || link.isEmpty()) {
                continue;
            }
            deals.add(new Deal(String.valueOf(thread.getLong(THREAD_ID_KEY)), thread.optString(TITLE_KEY, ""), link,
                    thread.optString(PRICE_DISPLAY_KEY, "")));
        }
        return deals;
    }

}
