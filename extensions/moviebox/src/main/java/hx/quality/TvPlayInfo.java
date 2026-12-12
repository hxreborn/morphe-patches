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
package hx.quality;

import java.nio.charset.StandardCharsets;

import android.net.Uri;
import android.util.Log;
import hx.gateway.BuildTag;
import hx.gateway.BuildTagFormat;
import hx.gateway.CloudFrontPlayInfoClient;
import hx.gateway.PlayInfoLookup;
import hx.source.MovieBoxSource;
import hx.source.SignedResource;
import hx.util.Logs;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

@SuppressWarnings("unused")
public final class TvPlayInfo {

    private static final String PLAY_INFO_PATH = "/wefeed-tv-bff/subject/play-info/v2";

    private static final String MOBILE_PLAY_INFO_PATH = "/wefeed-mobile-bff/subject-api/play-info/v2";

    private static final int MOBILE_PLAYBACK_VERSION = 50020132;

    private static final String NO_RESOURCE_ID = "0";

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
                JSONArray resources = resourcesOf(streamsOf(directFiles), data.optJSONArray("resources"));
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
            Log.w(Logs.TAG, "TV playback response is invalid", ex);
            return body;
        }
    }

    private static JSONArray streamsOf(String playInfo) throws JSONException {
        return new JSONObject(playInfo).getJSONObject("data").getJSONArray("streams");
    }

    private static JSONArray resourcesOf(JSONArray directStreams, JSONArray tvResources) throws JSONException {
        String captionResourceId = captionResourceId(tvResources);
        JSONArray resources = new JSONArray();
        for (int i = 0; i < directStreams.length(); i++) {
            JSONObject stream = directStreams.getJSONObject(i);
            resources.put(new JSONObject()
                .put("resourceId", (captionResourceId != null) ? captionResourceId : stream.getString("id"))
                .put("url", stream.getString("url"))
                .put("resolution", stream.getString("resolutions") + "p")
                .put("duration", stream.optInt("duration")));
        }
        return resources;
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

        private static final MovieBoxSource SOURCE = new MovieBoxSource(INSTANCE, INSTANCE);

    }

}
