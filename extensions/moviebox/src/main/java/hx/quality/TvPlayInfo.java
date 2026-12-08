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
            JSONArray streams;
            if (directFiles != null) {
                streams = streamsOf(directFiles);
                Log.i(Logs.TAG, "TV playback uses direct files");
            } else {
                streams = signedStreams(replacement);
                if (streams.length() == 0) {
                    return body;
                }
                Log.i(Logs.TAG, "TV playback uses signed DASH streams");
            }
            data.put("streams", streams).put("resources", new JSONArray());
            return original.toString().getBytes(StandardCharsets.UTF_8);
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "TV playback response is invalid", ex);
            return body;
        }
    }

    private static JSONArray streamsOf(String playInfo) throws JSONException {
        return new JSONObject(playInfo).getJSONObject("data").getJSONArray("streams");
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
