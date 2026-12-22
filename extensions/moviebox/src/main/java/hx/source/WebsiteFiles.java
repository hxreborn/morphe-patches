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
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.regex.Pattern;

import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import hx.loopback.DashServer;
import hx.util.Logs;
import hx.util.Streams;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class WebsiteFiles {

    private static final int RETENTION = 512;

    private static final int CONNECT_TIMEOUT_MS = 3000;

    private static final int PAGE_CHECK_READ_TIMEOUT_MS = 3000;

    private static final int PLAY_READ_TIMEOUT_MS = 10000;

    private static final String FALLBACK_SITE = "https://moviebox01.com";

    private static final String FALLBACK_PLAY_ORIGIN = "https://h5-api.aoneroom.com";

    private static final String FILE_NAME_PREFIX = "web";

    private static final String FILE_NAME_SUFFIX = ".mp4";

    private static final Pattern STREAM_ID = Pattern.compile("[0-9A-Za-z]{1,40}");

    private static final Pattern REASON = Pattern.compile("[A-Z0-9_]{1,64}");

    private static final int MAX_REFUSAL_BYTES = 4096;

    private static final int MAX_PAGE_MOVES = 3;

    private final MobileApi api;

    private final String fallbackSite;

    private final String fallbackPlayOrigin;

    private volatile boolean served = true;

    private final Map<String, String> detailUrls = new LruMap<>(RETENTION);

    private final Map<String, FutureTask<WebsitePage>> currentPages = new LruMap<>(RETENTION);

    private final Map<String, WebsiteFile> files = new LruMap<>(RETENTION);

    private final Map<String, List<JSONObject>> streamsByEpisode = new LruMap<>(RETENTION);

    WebsiteFiles(MobileApi api) {
        this(api, FALLBACK_SITE, FALLBACK_PLAY_ORIGIN);
    }

    WebsiteFiles(MobileApi api, String fallbackSite, String fallbackPlayOrigin) {
        this.api = api;
        this.fallbackSite = fallbackSite;
        this.fallbackPlayOrigin = fallbackPlayOrigin;
    }

    void stopServing() {
        this.served = false;
    }

    List<JSONObject> streamsOf(String subjectId, int season, int episode) throws IOException, JSONException {
        if (!this.served) {
            return Collections.emptyList();
        }
        synchronized (this.streamsByEpisode) {
            List<JSONObject> known = this.streamsByEpisode.get(SignedResource.key(subjectId, season, episode));
            if (known != null) {
                return new ArrayList<>(known);
            }
        }
        return fetchStreams(subjectId, season, episode);
    }

    List<JSONObject> fetchStreams(String subjectId, int season, int episode) throws IOException, JSONException {
        String listedUrl = lookUpDetailUrl(subjectId);
        if (listedUrl.isEmpty()) {
            return Collections.emptyList();
        }
        String key = SignedResource.key(subjectId, season, episode);
        WebsitePage page = currentPageOf(subjectId, listedUrl);
        if (page.answered) {
            try {
                return fetchStreamsFrom(originOf(page.url), page.url, subjectId, season, episode);
            } catch (IOException | JSONException ex) {
                Logs.warn("website streams of " + key + " not read from the site", ex);
                return fetchStreamsFrom(this.fallbackPlayOrigin, page.url, subjectId, season, episode);
            }
        }
        String fallbackPage = page.url.equals(listedUrl) ? this.fallbackSite + Uri.parse(listedUrl).getEncodedPath()
                : page.url;
        try {
            List<JSONObject> streams = fetchStreamsFrom(this.fallbackPlayOrigin, fallbackPage, subjectId, season,
                    episode);
            if (!streams.isEmpty()) {
                return streams;
            }
        } catch (IOException | JSONException ex) {
            Logs.warn("website streams of " + key + " not read from the fallback server", ex);
        }
        return fetchStreamsFrom(originOf(listedUrl), listedUrl, subjectId, season, episode);
    }

    private static String originOf(String pageUrl) {
        Uri page = Uri.parse(pageUrl);
        return page.getScheme() + "://" + page.getAuthority();
    }

    private List<JSONObject> fetchStreamsFrom(String origin, String detailUrl, String subjectId, int season,
            int episode) throws IOException, JSONException {
        Uri detail = Uri.parse(detailUrl);
        String playUrl = origin + "/" + Endpoints.WEBSITE_PLAY + "?subjectId=" + subjectId + "&se=" + season + "&ep="
                + episode;
        String key = SignedResource.key(subjectId, season, episode);
        JSONObject play = new JSONObject(fetchPlay(key, playUrl, detailUrl, detail.getHost()));
        JSONObject data = play.optJSONObject("data");
        JSONArray listed = (data != null) ? data.optJSONArray("streams") : null;
        Log.i(Logs.TAG, "website play " + key + ": HTTP 200" + reasonOf(play) + ", code " + play.optInt("code", -1)
                + ", " + ((listed != null) ? listed.length() : 0) + " streams, referer host " + detail.getHost());
        List<JSONObject> streams = new ArrayList<>();
        Map<Integer, Integer> filesPerHeight = new HashMap<>();
        Set<String> cdnHosts = new LinkedHashSet<>();
        for (int i = 0; listed != null && i < listed.length(); i++) {
            JSONObject stream = listed.getJSONObject(i);
            String url = stream.optString("url", "");
            int height = stream.optInt("resolutions");
            if (url.isEmpty() || height <= 0) {
                continue;
            }
            cdnHosts.add(Uri.parse(url).getHost());
            String id = stream.optString("id", "");
            String fileId = fileIdOf(height, id, filesPerHeight);
            String fileName = FILE_NAME_PREFIX + fileId + FILE_NAME_SUFFIX;
            synchronized (this.files) {
                this.files.put(fileKey(subjectId, season, episode, fileName), new WebsiteFile(url, detailUrl));
            }
            streams.add(new JSONObject().put("format", "MP4")
                .put("id", id.isEmpty() ? FILE_NAME_PREFIX + fileId : id)
                .put("url", DashServer.buildCdnUrl(subjectId, season, episode, fileName))
                .put("resolutions", String.valueOf(height))
                .put("size", stream.optString("size"))
                .put("duration", stream.optInt("duration"))
                .put("codecName", stream.optString("codecName"))
                .put("signCookie", "")
                .put("idType", ""));
        }
        synchronized (this.streamsByEpisode) {
            this.streamsByEpisode.put(key, streams);
        }
        Log.i(Logs.TAG, "website files " + key + ": " + streams.size() + " on " + detail.getHost()
                + (cdnHosts.isEmpty() ? "" : ", files on " + TextUtils.join(", ", cdnHosts)));
        return new ArrayList<>(streams);
    }

    WebsiteFile lookUpFile(String subjectId, int season, int episode, String fileName) throws IOException {
        WebsiteFile known = knownFile(subjectId, season, episode, fileName);
        if (known != null || !isFileName(fileName)) {
            return known;
        }
        try {
            fetchStreams(subjectId, season, episode);
        } catch (JSONException ex) {
            throw new IOException(
                    "website streams of " + SignedResource.key(subjectId, season, episode) + " unreadable");
        }
        WebsiteFile fetched = knownFile(subjectId, season, episode, fileName);
        if (fetched == null) {
            throw new IOException("no website file " + fileKey(subjectId, season, episode, fileName));
        }
        return fetched;
    }

    WebsiteFile knownFile(String subjectId, int season, int episode, String fileName) {
        synchronized (this.files) {
            return this.files.get(fileKey(subjectId, season, episode, fileName));
        }
    }

    String lookUpDetailUrl(String subjectId) throws IOException, JSONException {
        if (!this.served) {
            return "";
        }
        synchronized (this.detailUrls) {
            String known = this.detailUrls.get(subjectId);
            if (known != null) {
                return known;
            }
        }
        JSONObject data = new JSONObject(this.api.get(this.api.url(Endpoints.SUBJECT + "?subjectId=" + subjectId)))
            .optJSONObject("data");
        String detailUrl = (data != null) ? data.optString("detailUrl", "") : "";
        synchronized (this.detailUrls) {
            this.detailUrls.put(subjectId, detailUrl);
        }
        return detailUrl;
    }

    private WebsitePage currentPageOf(String subjectId, String listedUrl) {
        FutureTask<WebsitePage> lookup;
        synchronized (this.currentPages) {
            lookup = this.currentPages.get(subjectId);
            if (lookup == null) {
                lookup = new FutureTask<>(() -> followMoves(subjectId, listedUrl));
                this.currentPages.put(subjectId, lookup);
            }
        }
        lookup.run();
        WebsitePage page = new WebsitePage(listedUrl, false);
        try {
            page = lookup.get();
        } catch (ExecutionException ex) {
            Logs.warn("website page of " + subjectId + " not checked for a move", ex.getCause());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
        if (!page.answered) {
            synchronized (this.currentPages) {
                if (this.currentPages.get(subjectId) == lookup) {
                    this.currentPages.remove(subjectId);
                }
            }
        }
        return page;
    }

    private static WebsitePage followMoves(String subjectId, String listedUrl) {
        String current = listedUrl;
        boolean answered = true;
        try {
            for (int moves = 0; moves < MAX_PAGE_MOVES; moves++) {
                String moved = movedAddressOf(current);
                if (moved == null) {
                    break;
                }
                current = moved;
            }
        } catch (IOException ex) {
            Logs.warn("website page of " + subjectId + " not checked for a move", ex);
            answered = false;
        }
        if (!current.equals(listedUrl)) {
            Log.i(Logs.TAG, "website page of " + subjectId + " moved from " + Uri.parse(listedUrl).getHost() + " to "
                    + Uri.parse(current).getHost());
        }
        return new WebsitePage(current, answered);
    }

    private static String movedAddressOf(String pageUrl) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(pageUrl).openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setRequestMethod("HEAD");
        connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(PAGE_CHECK_READ_TIMEOUT_MS);
        try {
            int code = connection.getResponseCode();
            String location = connection.getHeaderField("Location");
            if (code < HttpURLConnection.HTTP_MULT_CHOICE || code >= HttpURLConnection.HTTP_BAD_REQUEST
                    || location == null) {
                return null;
            }
            URL moved = new URL(new URL(pageUrl), location);
            return ("https".equals(moved.getProtocol()) || "http".equals(moved.getProtocol())) ? moved.toString()
                    : null;
        } finally {
            connection.disconnect();
        }
    }

    private static String fileIdOf(int height, String streamId, Map<Integer, Integer> filesPerHeight) {
        if (STREAM_ID.matcher(streamId).matches()) {
            return height + "-id" + streamId;
        }
        Integer earlierFiles = filesPerHeight.get(height);
        int ordinal = (earlierFiles != null) ? earlierFiles : 0;
        filesPerHeight.put(height, ordinal + 1);
        return height + ((ordinal > 0) ? "-" + (ordinal + 1) : "");
    }

    private static boolean isFileName(String name) {
        return name.startsWith(FILE_NAME_PREFIX) && name.endsWith(FILE_NAME_SUFFIX);
    }

    private static String fileKey(String subjectId, int season, int episode, String fileName) {
        return SignedResource.key(subjectId, season, episode) + "/" + fileName;
    }

    private static String fetchPlay(String key, String url, String referer, String refererHost) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(PLAY_READ_TIMEOUT_MS);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("Referer", referer);
        try {
            int code;
            try {
                code = connection.getResponseCode();
            } catch (IOException ex) {
                Log.w(Logs.TAG, "website play " + key + ": no answer (" + ex.getClass().getSimpleName()
                        + "), referer host " + refererHost);
                throw ex;
            }
            if (code != HttpURLConnection.HTTP_OK) {
                String reason = refusalReasonOf(connection);
                Log.w(Logs.TAG, "website play " + key + ": HTTP " + code + reason + ", referer host " + refererHost);
                throw new IOException("HTTP " + code + reason + " for " + Uri.parse(url).getPath());
            }
            try (InputStream in = connection.getInputStream()) {
                return new String(Streams.readAll(in), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static String refusalReasonOf(HttpURLConnection connection) {
        try (InputStream in = connection.getErrorStream()) {
            if (in == null) {
                return "";
            }
            byte[] body = new byte[MAX_REFUSAL_BYTES];
            int length = Streams.readUpTo(in, body);
            return reasonOf(new JSONObject(new String(body, 0, length, StandardCharsets.UTF_8)));
        } catch (IOException | JSONException ex) {
            return "";
        }
    }

    private static String reasonOf(JSONObject answer) {
        String reason = answer.optString("reason", "");
        return REASON.matcher(reason).matches() ? " " + reason : "";
    }

}
