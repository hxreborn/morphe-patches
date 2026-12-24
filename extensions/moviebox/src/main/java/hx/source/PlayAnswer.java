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

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import android.text.TextUtils;
import hx.util.Logs;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class PlayAnswer {

    static final int ANY_HEIGHT = 0;

    public final boolean shortened;

    final String playInfo;

    final String subjectId;

    final int season;

    final int episode;

    final int seconds;

    final int height;

    private final Map<String, String> routeResults = new LinkedHashMap<>();

    PlayAnswer(String playInfo, String subjectId, int season, int episode, int seconds, int height, boolean shortened) {
        this.playInfo = playInfo;
        this.subjectId = subjectId;
        this.season = season;
        this.episode = episode;
        this.seconds = seconds;
        this.height = height;
        this.shortened = shortened;
    }

    public static PlayAnswer unlimited(String playInfo, String subjectId, int season, int episode) {
        return new PlayAnswer(playInfo, subjectId, season, episode, 0, ANY_HEIGHT, false);
    }

    public static JSONObject successEnvelopeOf(String playInfo) throws JSONException {
        JSONObject root;
        try {
            root = new JSONObject(playInfo);
        } catch (JSONException ex) {
            root = new JSONObject();
        }
        if (root.optJSONObject("data") == null) {
            root.put("data", new JSONObject());
        }
        return root.put("code", 0).put("message", "ok");
    }

    String key() {
        return SignedResource.key(this.subjectId, this.season, this.episode);
    }

    boolean namesEpisode() {
        return this.subjectId != null && this.season >= 0 && this.episode >= 0;
    }

    boolean isLimited() {
        return this.shortened || this.height != ANY_HEIGHT;
    }

    void recordRoute(String route, String result) {
        this.routeResults.put(route, result);
    }

    public String describeRoutes() {
        List<String> results = new ArrayList<>();
        for (Map.Entry<String, String> route : this.routeResults.entrySet()) {
            results.add(route.getKey() + " " + route.getValue());
        }
        return "play-info " + key() + ": no full length, app answer " + this.seconds + " s, "
                + TextUtils.join(", ", results);
    }

    public String playInfoWithPlayableHeights() {
        if (this.height == ANY_HEIGHT) {
            return this.playInfo;
        }
        try {
            JSONObject root = new JSONObject(this.playInfo);
            JSONObject data = root.getJSONObject("data");
            JSONArray streams = data.getJSONArray("streams");
            Set<Integer> displayed = new LinkedHashSet<>();
            for (int i = 0; i < streams.length(); i++) {
                JSONObject stream = streams.getJSONObject(i);
                List<Integer> heights = playableHeights(stream.optString("resolutions"));
                stream.put("resolutions", TextUtils.join(",", heights));
                displayed.addAll(heights);
            }
            data.put("displayResolutions", TextUtils.join(",", displayed));
            return root.toString();
        } catch (JSONException ex) {
            Logs.warn("playable heights not applied", ex);
            return this.playInfo;
        }
    }

    private List<Integer> playableHeights(String listedHeights) {
        List<Integer> heights = new ArrayList<>();
        for (int listed : Endpoints.heightsIn(listedHeights)) {
            if (listed <= this.height) {
                heights.add(listed);
            }
        }
        return heights.isEmpty() ? Collections.singletonList(this.height) : heights;
    }

}
