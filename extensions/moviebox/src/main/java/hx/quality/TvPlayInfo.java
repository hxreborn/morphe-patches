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
package hx.quality;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import android.net.Uri;
import android.util.Log;
import hx.gateway.BuildTag;
import hx.gateway.BuildTagFormat;
import hx.gateway.CloudFrontPlayInfoClient;
import hx.gateway.PlayInfoLookup;
import hx.loopback.DashServer;
import hx.source.MovieBoxSource;
import hx.source.SignedResource;
import hx.util.Logs;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

@SuppressWarnings("unused")
public final class TvPlayInfo {

    static final int LOOPBACK_PORT = 47293;

    private static final String PLAY_INFO_PATH = "/wefeed-tv-bff/subject/play-info/v2";

    private static final String MOBILE_PLAY_INFO_PATH = "/wefeed-mobile-bff/subject-api/play-info/v2";

    private static final int MOBILE_PLAYBACK_VERSION = 50020132;

    private static final String NO_RESOURCE_ID = "0";

    private static final int FULL_LENGTH_PERCENT = 90;

    private static final int MAX_HEIGHT_DIGITS = 5;

    private TvPlayInfo() {
    }

    public static boolean isPlayInfo(String url) {
        return PLAY_INFO_PATH.equals(Uri.parse(url).getPath());
    }

    public static byte[] rewrite(String url, byte[] body) {
        return rewrite(url, body, Client.INSTANCE, Client.SOURCE);
    }

    static byte[] rewrite(String url, byte[] body, PlayInfoLookup lookup, MovieBoxSource source) {
        Uri request = Uri.parse(url);
        String subjectId = request.getQueryParameter("subjectId");
        String season = request.getQueryParameter("se");
        String episode = request.getQueryParameter("ep");
        if (!PLAY_INFO_PATH.equals(request.getPath()) || subjectId == null || season == null || episode == null) {
            return body;
        }
        String path = new Uri.Builder().path(MOBILE_PLAY_INFO_PATH)
            .appendQueryParameter("subjectId", subjectId)
            .appendQueryParameter("se", season)
            .appendQueryParameter("ep", episode)
            .build()
            .toString();
        String replacement = lookup.fetchPlayInfo(path, (answer) -> SignedResource.fromPlayInfo(answer) != null);
        if (replacement == null) {
            return body;
        }
        try {
            JSONObject original = new JSONObject(new String(body, StandardCharsets.UTF_8));
            JSONObject data = original.getJSONObject("data");
            String directFiles = source.directFilePlayInfoBeyondLimitedStream(replacement, subjectId,
                    MovieBoxSource.queryInt(request, "se"), MovieBoxSource.queryInt(request, "ep"));
            if (directFiles != null) {
                JSONArray resources = mergedResources(data.optJSONArray("resources"), streamsOf(directFiles));
                data.put("streams", new JSONArray()).put("resources", resources);
                Log.i(Logs.TAG, "TV playback uses direct files");
            } else {
                JSONArray streams = signedStreams(replacement);
                if (streams.length() == 0) {
                    return body;
                }
                data.put("streams", streams).put("resources", new JSONArray());
                Log.i(Logs.TAG, "TV playback uses signed DASH streams");
            }
            return original.toString().getBytes(StandardCharsets.UTF_8);
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "TV playback response is invalid");
            return body;
        }
    }

    private static JSONArray streamsOf(String playInfo) throws JSONException {
        return new JSONObject(playInfo).getJSONObject("data").getJSONArray("streams");
    }

    private static JSONArray mergedResources(JSONArray tvResources, JSONArray directStreams) throws JSONException {
        String captionResourceId = captionResourceId(tvResources);
        int longestDirectSeconds = longestDuration(directStreams);
        Map<Integer, JSONObject> byHeight = new TreeMap<>();
        List<JSONObject> repeatedFiles = new ArrayList<>();
        Set<String> lowerHeightUrls = new HashSet<>();
        for (JSONObject resource : tvResourcesByHeight(tvResources)) {
            boolean ownFile = lowerHeightUrls.add(resource.optString("url"));
            int durationSeconds = resource.optInt("duration");
            if (durationSeconds <= 0 || durationSeconds * 100L >= longestDirectSeconds * (long) FULL_LENGTH_PERCENT) {
                if (ownFile) {
                    putIfAbsent(byHeight, resource);
                } else {
                    repeatedFiles.add(resource);
                }
            }
        }
        for (int i = 0; i < directStreams.length(); i++) {
            JSONObject stream = directStreams.getJSONObject(i);
            putIfAbsent(byHeight,
                    new JSONObject()
                        .put("resourceId", (captionResourceId != null) ? captionResourceId : stream.getString("id"))
                        .put("url", stream.getString("url"))
                        .put("resolution", stream.getString("resolutions") + "p")
                        .put("duration", stream.optInt("duration")));
        }
        for (JSONObject resource : repeatedFiles) {
            putIfAbsent(byHeight, resource);
        }
        return new JSONArray(byHeight.values());
    }

    private static List<JSONObject> tvResourcesByHeight(JSONArray tvResources) {
        List<JSONObject> resources = new ArrayList<>();
        for (int i = 0; (tvResources != null) && i < tvResources.length(); i++) {
            JSONObject resource = tvResources.optJSONObject(i);
            if (resource != null && !resource.isNull("url") && !resource.optString("url").isEmpty()) {
                resources.add(resource);
            }
        }
        Collections.sort(resources, (a, b) -> Integer.compare(heightOf(a), heightOf(b)));
        return resources;
    }

    private static void putIfAbsent(Map<Integer, JSONObject> byHeight, JSONObject resource) {
        int height = heightOf(resource);
        if (!byHeight.containsKey(height)) {
            byHeight.put(height, resource);
        }
    }

    private static int longestDuration(JSONArray streams) throws JSONException {
        int longest = 0;
        for (int i = 0; i < streams.length(); i++) {
            longest = Math.max(longest, streams.getJSONObject(i).optInt("duration"));
        }
        return longest;
    }

    private static int heightOf(JSONObject resource) {
        String resolution = resource.optString("resolution");
        int end = 0;
        while (end < resolution.length() && end < MAX_HEIGHT_DIGITS && Character.isDigit(resolution.charAt(end))) {
            end++;
        }
        return (end > 0) ? Integer.parseInt(resolution.substring(0, end)) : 0;
    }

    private static String captionResourceId(JSONArray tvResources) {
        if (tvResources == null) {
            return null;
        }
        for (int i = 0; i < tvResources.length(); i++) {
            JSONObject resource = tvResources.optJSONObject(i);
            String id = (resource != null) ? resource.optString("resourceId") : "";
            if (!id.isEmpty() && !NO_RESOURCE_ID.equals(id)) {
                return id;
            }
        }
        return null;
    }

    static MovieBoxSource startLoopbackServer(MovieBoxSource source) {
        try {
            DashServer.bind(source, LOOPBACK_PORT).start();
        } catch (IOException ex) {
            Log.e(Logs.TAG, "loopback server unavailable, TV playback leaves out website files", ex);
            source.stopServingWebsiteFiles();
        }
        return source;
    }

    private static JSONArray signedStreams(String playInfo) throws JSONException {
        JSONArray streams = streamsOf(playInfo);
        JSONArray signedStreams = new JSONArray();
        for (int i = 0; i < streams.length(); i++) {
            JSONObject stream = streams.getJSONObject(i);
            SignedResource resource = SignedResource.fromStream(stream);
            if (resource != null) {
                stream.put("url", resource.manifestUrl).put("format", "DASH");
                signedStreams.put(stream);
            }
        }
        return signedStreams;
    }

    private static final class Client {

        private static final CloudFrontPlayInfoClient INSTANCE = new CloudFrontPlayInfoClient(
                BuildTag.fromInstalledApp(BuildTagFormat.MICROS_WITH_NONCE), MOBILE_PLAYBACK_VERSION);

        private static final MovieBoxSource SOURCE = startLoopbackServer(new MovieBoxSource(INSTANCE, INSTANCE));

    }

}
