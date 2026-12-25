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
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import android.net.Uri;
import android.util.Log;
import hx.gateway.BuildTag;
import hx.gateway.BuildTagFormat;
import hx.gateway.CloudFrontPlayInfoClient;
import hx.gateway.PlayInfoLookup;
import hx.loopback.DashServer;
import hx.source.Endpoints;
import hx.source.MovieBoxSource;
import hx.source.PlayAnswer;
import hx.source.SignedResource;
import hx.source.TvFiles;
import hx.util.Logs;
import hx.util.PlayBudget;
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

    private static final String HLS_FORMAT = "HLS";

    private static final String EMPTY_PLAY_INFO = "{\"data\":{}}";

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
        PlayBudget.start();
        try {
            JSONObject answer = PlayAnswer.successEnvelopeOf(new String(body, StandardCharsets.UTF_8));
            return replaceSources(answer.getJSONObject("data"), request, path, lookup, source)
                    ? answer.toString().getBytes(StandardCharsets.UTF_8) : body;
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "TV playback response is invalid");
            return body;
        } finally {
            PlayBudget.end();
        }
    }

    private static boolean replaceSources(JSONObject data, Uri request, String path, PlayInfoLookup lookup,
            MovieBoxSource source) throws JSONException {
        List<JSONObject> listedFiles = tvResourcesByHeight(data.optJSONArray("resources"));
        List<JSONObject> tvFiles = TvFiles.withoutRepeatedFiles(listedFiles);
        boolean repeatsListed = tvFiles.size() < listedFiles.size();
        NoticeClip noticeClip = NoticeClip.startSizeLookups(tvFiles);
        try {
            String replacement = lookup.fetchPlayInfo(path, TvPlayInfo::listsEpisode);
            List<JSONObject> episodeFiles = noticeClip.removeFrom(tvFiles);
            JSONArray tvStreams = data.optJSONArray("streams");
            boolean noticeListed = episodeFiles.size() < tvFiles.size() || (tvStreams != null && hasNotice(tvStreams));
            if (replacement != null) {
                if (useReplacement(data, episodeFiles, replacement, request, source)) {
                    return true;
                }
            } else if (episodeFiles.isEmpty() && (noticeListed || tvStreams == null || tvStreams.length() == 0)
                    && useDirectFiles(data, episodeFiles,
                            source.directFilePlayInfo(answerTo(request, EMPTY_PLAY_INFO), 0))) {
                return true;
            }
            if (noticeListed) {
                setSources(data, new JSONArray(), new JSONArray(episodeFiles));
                Log.w(Logs.TAG,
                        "TV playback leaves out the unofficial app notice, " + episodeFiles.size() + " files left");
            } else if (repeatsListed) {
                data.put("resources", new JSONArray(episodeFiles));
                Log.i(Logs.TAG, "TV playback leaves out qualities that repeat a lower file");
            }
            return noticeListed || repeatsListed;
        } finally {
            noticeClip.cancelSizeLookups();
        }
    }

    private static boolean listsEpisode(String playInfo) {
        try {
            JSONArray streams = streamsOf(playInfo);
            return streams.length() > 0 && !hasNotice(streams);
        } catch (JSONException ex) {
            return false;
        }
    }

    private static boolean hasNotice(JSONArray files) throws JSONException {
        for (int i = 0; i < files.length(); i++) {
            if (NoticeClip.isNotice(files.getJSONObject(i))) {
                return true;
            }
        }
        return false;
    }

    private static boolean useReplacement(JSONObject data, List<JSONObject> tvFiles, String replacement, Uri request,
            MovieBoxSource source) throws JSONException {
        PlayAnswer answer = answerTo(request, replacement);
        PlayAnswer limited = source.findLimit(answer);
        if (useDirectFiles(data, tvFiles, source.directFilePlayInfoBeyond(limited, 0))) {
            return true;
        }
        JSONArray phoneStreams = streamsOf(limited.playInfoWithPlayableHeights());
        JSONArray streams = fullLengthStreams(phoneStreams, tvFiles);
        if ((streams.length() == 0 && phoneStreams.length() > 0) || (limited.shortened && !tvFiles.isEmpty())) {
            Log.i(Logs.TAG, "TV playback keeps its full-length files, the phone streams are shorter");
            return false;
        }
        List<JSONObject> fullLengthFiles = fullLengthFiles(tvFiles, Endpoints.longestSeconds(streams));
        int tallestTvFile = tallestFile(fullLengthFiles);
        JSONArray signedStreams = signedStreams(streams);
        int signedHeight = Endpoints.tallestHeight(signedStreams);
        if (signedStreams.length() > 0 && (signedHeight == 0 || signedHeight >= tallestTvFile)) {
            usePhoneStreams(data, signedStreams, "DASH", limited);
            return true;
        }
        JSONArray hlsStreams = signedHlsStreams(streams);
        if (Endpoints.tallestHeight(hlsStreams) > tallestTvFile) {
            usePhoneStreams(data, hlsStreams, HLS_FORMAT, limited);
            return true;
        }
        return fullLengthFiles.isEmpty() && useDirectFiles(data, tvFiles, source.directFilePlayInfo(answer, 0));
    }

    private static void usePhoneStreams(JSONObject data, JSONArray streams, String format, PlayAnswer limited)
            throws JSONException {
        setSources(data, streams, new JSONArray());
        Log.i(Logs.TAG, "TV playback uses signed " + format + " streams");
        if (limited.shortened) {
            Log.w(Logs.TAG, limited.describeRoutes());
        }
    }

    private static PlayAnswer answerTo(Uri request, String playInfo) {
        return PlayAnswer.unlimited(playInfo, request.getQueryParameter("subjectId"),
                MovieBoxSource.queryInt(request, "se"), MovieBoxSource.queryInt(request, "ep"));
    }

    private static boolean useDirectFiles(JSONObject data, List<JSONObject> tvFiles, String directFiles)
            throws JSONException {
        if (directFiles == null) {
            return false;
        }
        JSONArray resources = mergedResources(captionResourceId(data.optJSONArray("resources")), tvFiles,
                streamsOf(directFiles));
        if (resources.length() == 0) {
            return false;
        }
        setSources(data, new JSONArray(), resources);
        Log.i(Logs.TAG, "TV playback uses direct files");
        return true;
    }

    private static void setSources(JSONObject data, JSONArray streams, JSONArray resources) throws JSONException {
        data.put("streams", streams).put("resources", resources);
    }

    private static JSONArray streamsOf(String playInfo) throws JSONException {
        return new JSONObject(playInfo).getJSONObject("data").getJSONArray("streams");
    }

    private static List<JSONObject> fullLengthFiles(List<JSONObject> tvFiles, int episodeSeconds) {
        List<JSONObject> files = new ArrayList<>();
        for (JSONObject file : tvFiles) {
            if (isFullLength(file, episodeSeconds)) {
                files.add(file);
            }
        }
        return files;
    }

    private static JSONArray fullLengthStreams(JSONArray streams, List<JSONObject> tvFiles) throws JSONException {
        int tvSeconds = Endpoints.longestSeconds(new JSONArray(tvFiles));
        JSONArray fullLength = new JSONArray();
        for (int i = 0; i < streams.length(); i++) {
            JSONObject stream = streams.getJSONObject(i);
            if (isFullLength(stream, tvSeconds)) {
                fullLength.put(stream);
            }
        }
        return fullLength;
    }

    private static boolean isFullLength(JSONObject source, int episodeSeconds) {
        int seconds = source.optInt("duration");
        return seconds <= 0 || seconds * 100L >= episodeSeconds * (long) FULL_LENGTH_PERCENT;
    }

    private static JSONArray mergedResources(String captionResourceId, List<JSONObject> tvFiles,
            JSONArray directStreams) throws JSONException {
        Map<Integer, JSONObject> byHeight = new TreeMap<>();
        for (JSONObject resource : fullLengthFiles(tvFiles, Endpoints.longestSeconds(directStreams))) {
            putIfAbsent(byHeight, resource);
        }
        for (int i = 0; i < directStreams.length(); i++) {
            JSONObject stream = directStreams.getJSONObject(i);
            if (NoticeClip.isNotice(stream)) {
                continue;
            }
            putIfAbsent(byHeight,
                    new JSONObject()
                        .put("resourceId", (captionResourceId != null) ? captionResourceId : stream.getString("id"))
                        .put("url", stream.getString("url"))
                        .put("resolution", stream.getString("resolutions") + "p")
                        .put("duration", stream.optInt("duration")));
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

    private static int tallestFile(List<JSONObject> tvFiles) {
        int tallest = 0;
        for (JSONObject file : tvFiles) {
            tallest = Math.max(tallest, heightOf(file));
        }
        return tallest;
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
            source.stopServingMp4Files();
        }
        return source;
    }

    private static JSONArray signedStreams(JSONArray streams) throws JSONException {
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

    private static JSONArray signedHlsStreams(JSONArray streams) throws JSONException {
        JSONArray hlsStreams = new JSONArray();
        for (int i = 0; i < streams.length(); i++) {
            JSONObject stream = streams.getJSONObject(i);
            if (HLS_FORMAT.equals(stream.optString("format")) && !stream.optString("signCookie").isEmpty()) {
                hlsStreams.put(stream);
            }
        }
        return hlsStreams;
    }

    private static final class Client {

        private static final CloudFrontPlayInfoClient INSTANCE = new CloudFrontPlayInfoClient(
                BuildTag.fromInstalledApp(BuildTagFormat.MICROS_WITH_NONCE), MOBILE_PLAYBACK_VERSION);

        private static final MovieBoxSource SOURCE = startLoopbackServer(new MovieBoxSource(INSTANCE, INSTANCE));

    }

}
