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
package hx.search;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import android.net.Uri;
import android.util.Log;
import hx.gateway.PhoneApi;
import hx.util.Logs;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

@SuppressWarnings("unused")
public final class TvSearchResults {

    private static final String SEARCH_PATH = "/wefeed-tv-bff/search/result";

    private static final String PHONE_SEARCH_PATH = "wefeed-mobile-bff/subject-api/search";

    private static final int PHONE_PAGE_SIZE = 20;

    private static final String FIRST_PAGE = "1";

    private static final int FILM = 1;

    private static final int SERIES = 2;

    private static final int SHORT_SERIES = 7;

    private static final Set<Integer> PLAYABLE_TYPES = new HashSet<>(
            Arrays.asList(FILM, SERIES, SHORT_SERIES));

    private static final String[] CARD_FIELDS = { "subjectId", "subjectType", "title", "cover", "corner", "ops" };

    private TvSearchResults() {
    }

    public static boolean rewrites(String url) {
        return SEARCH_PATH.equals(Uri.parse(url).getPath());
    }

    public static byte[] rewrite(String url, byte[] body) {
        return rewrite(Uri.parse(url), body, (requestBody) -> PhoneApi.CLIENT.post(PHONE_SEARCH_PATH, requestBody));
    }

    static byte[] rewrite(Uri request, byte[] body, PhoneSearch phoneSearch) {
        try {
            JSONObject response = new JSONObject(new String(body, StandardCharsets.UTF_8));
            JSONObject tvResults = response.optJSONObject("data");
            if (tvResults == null || !needsPhoneResults(request, tvResults)) {
                return body;
            }
            JSONObject phoneResults = new JSONObject(phoneSearch.search(phoneRequestBody(request)))
                .getJSONObject("data");
            JSONArray rows = playableRows(phoneResults.getJSONArray("items"));
            if (rows.length() == 0) {
                return body;
            }
            tvResults.put("items", rows).put("pager", phoneResults.getJSONObject("pager"));
            Log.i(Logs.TAG, "TV search lists " + rows.length() + " phone results");
            return response.toString().getBytes(StandardCharsets.UTF_8);
        } catch (IOException | JSONException ex) {
            Logs.warn("phone results not added to TV search", ex);
            return body;
        }
    }

    private static boolean needsPhoneResults(Uri request, JSONObject tvResults) {
        JSONArray rows = tvResults.optJSONArray("items");
        boolean firstPage = FIRST_PAGE.equals(request.getQueryParameter("page"));
        boolean searchRefused = tvResults.isNull("pager");
        return rows != null && rows.length() == 0 && (firstPage || searchRefused);
    }

    private static String phoneRequestBody(Uri request) throws JSONException {
        return new JSONObject().put("keyword", request.getQueryParameter("keyword"))
            .put("page", request.getQueryParameter("page"))
            .put("perPage", PHONE_PAGE_SIZE)
            .put("subjectType", request.getQueryParameter("subjectType"))
            .toString();
    }

    private static JSONArray playableRows(JSONArray items) throws JSONException {
        JSONArray rows = new JSONArray();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            if (item.optBoolean("hasResource") && PLAYABLE_TYPES.contains(item.optInt("subjectType"))) {
                rows.put(new JSONObject(item, CARD_FIELDS));
            }
        }
        return rows;
    }

}
