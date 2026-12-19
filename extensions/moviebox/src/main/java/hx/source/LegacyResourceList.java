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
package hx.source;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.util.Log;
import hx.playback.ResourceListRewriter;
import hx.util.Logs;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class LegacyResourceList {

    private static final int EPISODES_PER_PAGE = 20;

    private final MobileApi api;

    LegacyResourceList(MobileApi api) {
        this.api = api;
    }

    List<JSONObject> fillMissingLinks(String subjectId, List<JSONObject> rows) throws IOException, JSONException {
        List<JSONObject> rowsWithoutLink = UserUploads.rowsWithoutLink(rows);
        if (rowsWithoutLink.isEmpty()) {
            return Collections.emptyList();
        }
        Collections.sort(rowsWithoutLink, LegacyResourceList::compareListingOrder);
        List<JSONObject> filled = new ArrayList<>();
        JSONObject listedFor = null;
        int lastListedEpisode = -1;
        JSONArray listed = new JSONArray();
        for (JSONObject row : rowsWithoutLink) {
            int episode = row.optInt("ep");
            if (listedFor == null || compareSeasonAndResolution(listedFor, row) != 0 || episode > lastListedEpisode) {
                listedFor = row;
                lastListedEpisode = episode + EPISODES_PER_PAGE - 1;
                listed = fetchRows(subjectId, row.optInt("se"), row.optInt("resolution"), episode, lastListedEpisode);
            }
            if (fillFrom(row, listed)) {
                filled.add(row);
            }
        }
        Log.i(Logs.TAG, "legacy resource list " + subjectId + ": filled " + filled.size() + " of "
                + rowsWithoutLink.size() + " items without a link");
        return filled;
    }

    private static int compareListingOrder(JSONObject a, JSONObject b) {
        int seasonAndResolution = compareSeasonAndResolution(a, b);
        return (seasonAndResolution != 0) ? seasonAndResolution : Integer.compare(a.optInt("ep"), b.optInt("ep"));
    }

    private static int compareSeasonAndResolution(JSONObject a, JSONObject b) {
        int season = Integer.compare(a.optInt("se"), b.optInt("se"));
        return (season != 0) ? season : Integer.compare(a.optInt("resolution"), b.optInt("resolution"));
    }

    private JSONArray fetchRows(String subjectId, int season, int resolution, int fromEpisode, int toEpisode)
            throws IOException, JSONException {
        String query = "?subjectId=" + subjectId + "&page=1&perPage=" + EPISODES_PER_PAGE + "&all=0&pagerMode=2"
                + "&resolution=" + resolution + "&se=" + season + "&epFrom=" + fromEpisode + "&epTo=" + toEpisode
                + "&isVip=true";
        JSONObject data = new JSONObject(this.api.get(this.api.url(Endpoints.LEGACY_RESOURCE_LIST + query)))
            .optJSONObject("data");
        JSONArray list = (data != null) ? data.optJSONArray("list") : null;
        return (list != null) ? list : new JSONArray();
    }

    private static boolean fillFrom(JSONObject row, JSONArray listed) throws JSONException {
        for (int i = 0; i < listed.length(); i++) {
            JSONObject candidate = listed.getJSONObject(i);
            String link = candidate.optString("resourceLink", "");
            if (candidate.optInt("se") == row.optInt("se") && candidate.optInt("ep") == row.optInt("ep")
                    && candidate.optInt("resolution") == row.optInt("resolution")
                    && candidate.optLong("size") == row.optLong("size") && ResourceListRewriter.hasResourceId(candidate)
                    && !link.isEmpty() && !Endpoints.carriesUpgradeNotice(link)) {
                row.put("resourceId", candidate.getString("resourceId")).put("resourceLink", link);
                return true;
            }
        }
        return false;
    }

}
