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
package hx.downloads;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

import android.net.Uri;
import hx.loopback.DashServer;
import hx.source.Endpoints;
import hx.source.MovieBoxSource;
import hx.source.SignedResource;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class TvVideo {

    private static final int HEIGHT_4K = 2160;

    private static final Pattern UNSAFE_IN_FILE_NAMES = Pattern.compile("[\\\\/:*?\"<>|#%\\p{Cntrl}]");

    final String[] qualities;

    private final int season;

    private final int episode;

    private final List<String> urls;

    private TvVideo(int season, int episode, Map<Integer, String> urlsByHeight) {
        this.season = season;
        this.episode = episode;
        this.qualities = new String[urlsByHeight.size()];
        int index = 0;
        for (int height : urlsByHeight.keySet()) {
            this.qualities[index++] = (height == HEIGHT_4K) ? "4K" : height + "P";
        }
        this.urls = new ArrayList<>(urlsByHeight.values());
    }

    static TvVideo fromPlayInfo(Uri request, byte[] playInfo) throws JSONException {
        String subjectId = request.getQueryParameter("subjectId");
        int season = MovieBoxSource.queryInt(request, "se");
        int episode = MovieBoxSource.queryInt(request, "ep");
        JSONObject data = new JSONObject(new String(playInfo, StandardCharsets.UTF_8)).getJSONObject("data");
        Map<Integer, String> urlsByHeight = new TreeMap<>();
        JSONArray streams = Endpoints.streamsOf(data);
        for (int i = 0; i < streams.length(); i++) {
            JSONObject stream = streams.getJSONObject(i);
            if (SignedResource.fromStream(stream) != null) {
                for (int height : Endpoints.heightsIn(stream.optString("resolutions"))) {
                    urlsByHeight.put(height, DashServer.buildUrl(subjectId, season, episode, height, "", 0, null));
                }
            }
        }
        JSONArray files = data.optJSONArray("resources");
        for (int i = 0; files != null && i < files.length(); i++) {
            JSONObject file = files.getJSONObject(i);
            int height = Endpoints.tallestIn(file.optString("resolution"));
            if (height > 0 && !file.optString("url").isEmpty()) {
                urlsByHeight.put(height, file.getString("url"));
            }
        }
        return new TvVideo(season, episode, urlsByHeight);
    }

    String url(int quality) {
        return this.urls.get(quality);
    }

    String fileName(String title, int quality) {
        String name = UNSAFE_IN_FILE_NAMES.matcher(title).replaceAll("").trim();
        if (this.episode > 0) {
            name += String.format(Locale.ROOT, " S%02dE%02d", this.season, this.episode);
        }
        return name + " " + this.qualities[quality] + ".mp4";
    }

}
