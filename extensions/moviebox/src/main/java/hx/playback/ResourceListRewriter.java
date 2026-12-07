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
package hx.playback;

import android.util.Log;
import hx.loopback.DashServer;
import hx.util.Logs;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class ResourceListRewriter {

    private static final String NO_RESOURCE_ID = "0";

    private ResourceListRewriter() {
    }

    public static String rewrite(String body) {
        try {
            JSONObject root = new JSONObject(body);
            JSONObject data = root.optJSONObject("data");
            String subjectId = (data != null) ? data.optString("subjectId", "") : "";
            JSONArray list = (data != null) ? data.optJSONArray("list") : null;
            if (subjectId.isEmpty() || list == null) {
                return body;
            }
            int dropped = dropRowsWithoutResource(list);
            if (dropped > 0) {
                Log.w(Logs.TAG,
                        "resource list " + subjectId + ": dropped " + dropped + " items without a link or resource id");
            }
            int routed = 0;
            for (int i = 0; i < list.length(); i++) {
                JSONObject item = list.optJSONObject(i);
                if (item != null && route(subjectId, item)) {
                    routed++;
                }
            }
            Log.i(Logs.TAG, "resource list " + subjectId + ": routed " + routed + " of " + list.length() + " items");
            return (routed > 0 || dropped > 0) ? root.toString() : body;
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "resource list not rewritten: " + ex.getMessage());
            return body;
        }
    }

    private static int dropRowsWithoutResource(JSONArray list) {
        int dropped = 0;
        for (int i = list.length() - 1; i >= 0; i--) {
            JSONObject item = list.optJSONObject(i);
            if (item != null && item.has("resourceLink") && item.optString("resourceLink").isEmpty()
                    && !hasResourceId(item)) {
                list.remove(i);
                dropped++;
            }
        }
        return dropped;
    }

    private static boolean hasResourceId(JSONObject item) {
        String resourceId = item.optString("resourceId", "");
        return !resourceId.isEmpty() && !NO_RESOURCE_ID.equals(resourceId);
    }

    private static boolean route(String subjectId, JSONObject item) throws JSONException {
        if (!item.has("resourceLink")) {
            return false;
        }
        int season;
        int episode;
        int height;
        String origin;
        try {
            season = item.getInt("se");
            episode = item.getInt("ep");
            height = item.getInt("resolution");
            origin = item.getString("resourceLink");
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "resource item " + item.optString("resourceId") + " not routed: " + ex.getMessage());
            return false;
        }
        if (season < 0 || episode < 0 || height <= 0) {
            Log.w(Logs.TAG, "resource item " + item.optString("resourceId") + " kept as is: se=" + season + " ep="
                    + episode + " resolution=" + height);
            return false;
        }
        String resourceId = item.optString("resourceId", "");
        item.put("resourceLink", DashServer.buildUrl(subjectId, season, episode, height, origin,
                item.optLong("size", 0), resourceId.isEmpty() ? null : resourceId));
        return true;
    }

}
