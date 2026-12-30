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
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeoutException;
import java.util.regex.Pattern;

import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import hx.loopback.DashServer;
import hx.util.Logs;
import hx.util.Tasks;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class WebsiteFiles {

    private static final int RETENTION = 512;

    private static final int PAGE_CHECK_READ_TIMEOUT_MS = 3000;

    private static final String FALLBACK_SITE = "https://moviebox01.com";

    private static final String FALLBACK_PLAY_ORIGIN = "https://h5-api.aoneroom.com";

    private static final String FILE_NAME_PREFIX = "web";

    private static final String FILE_NAME_SUFFIX = ".mp4";

    private static final String BASE62_DIGITS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private static final Pattern STREAM_ID = Pattern.compile("[0-9A-Za-z]{1,40}");

    private static final Pattern REASON = Pattern.compile("[A-Z0-9_]{1,64}");

    private static final String UPGRADE_NOTICE = "UPGRADE_NOTICE";

    private static final String VIP_LOCKED = "VIP_LOCKED";

    private static final String NO_REASON = "";

    private static final int MAX_PAGE_MOVES = 3;

    private static final long PAGE_LOOKUP_TIMEOUT_MS = 2000L;

    private final ExecutorService executor = Executors.newCachedThreadPool();

    private final MobileApi api;

    private final String fallbackSite;

    private final String fallbackPlayOrigin;

    private final PublishedHeaders publishedHeaders;

    private volatile boolean served = true;

    private final Map<String, String> detailUrls = new LruMap<>(RETENTION);

    private final Map<String, FutureTask<WebsitePage>> currentPages = new LruMap<>(RETENTION);

    private final Map<String, Mp4Link> files = new LruMap<>(RETENTION);

    private final Map<String, List<JSONObject>> streamsByEpisode = new LruMap<>(RETENTION);

    WebsiteFiles(MobileApi api) {
        this(api, FALLBACK_SITE, FALLBACK_PLAY_ORIGIN, new PublishedHeaders(PublishedHeaders.ADDRESS));
    }

    WebsiteFiles(MobileApi api, String fallbackSite, String fallbackPlayOrigin, PublishedHeaders publishedHeaders) {
        this.api = api;
        this.fallbackSite = fallbackSite;
        this.fallbackPlayOrigin = fallbackPlayOrigin;
        this.publishedHeaders = publishedHeaders;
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
        JSONObject play = new JSONObject(fetchPlay(key, playUrl, detail));
        JSONObject data = play.optJSONObject("data");
        JSONArray listed = (data != null) ? data.optJSONArray("streams") : null;
        Log.i(Logs.TAG,
                "website play " + key + ": HTTP 200" + suffixOf(reasonOf(play)) + ", code " + play.optInt("code", -1)
                        + ", " + ((listed != null) ? listed.length() : 0) + " streams, referer host "
                        + detail.getHost());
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
                this.files.put(fileKey(subjectId, season, episode, fileName), new Mp4Link(url, detailUrl));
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
        if (!streams.isEmpty()) {
            synchronized (this.streamsByEpisode) {
                this.streamsByEpisode.put(key, streams);
            }
        }
        Log.i(Logs.TAG, "website files " + key + ": " + streams.size() + " on " + detail.getHost()
                + (cdnHosts.isEmpty() ? "" : ", files on " + TextUtils.join(", ", cdnHosts)));
        return new ArrayList<>(streams);
    }

    Mp4Link lookUpFile(String subjectId, int season, int episode, String fileName) throws IOException {
        Mp4Link known = knownFile(subjectId, season, episode, fileName);
        if (known != null || !isFileName(fileName)) {
            return known;
        }
        try {
            fetchStreams(subjectId, season, episode);
        } catch (JSONException ex) {
            throw new IOException(
                    "website streams of " + SignedResource.key(subjectId, season, episode) + " unreadable");
        }
        Mp4Link fetched = knownFile(subjectId, season, episode, fileName);
        if (fetched == null) {
            throw new IOException("no website file " + fileKey(subjectId, season, episode, fileName));
        }
        return fetched;
    }

    Mp4Link knownFile(String subjectId, int season, int episode, String fileName) {
        synchronized (this.files) {
            return this.files.get(fileKey(subjectId, season, episode, fileName));
        }
    }

    String lookUpDetailUrl(String subjectId) {
        if (!this.served) {
            return "";
        }
        synchronized (this.detailUrls) {
            String known = this.detailUrls.get(subjectId);
            if (known != null) {
                return known;
            }
        }
        String detailUrl;
        try {
            detailUrl = Tasks.awaitUntil(this.executor.submit(() -> fetchDetailUrl(subjectId)),
                    System.currentTimeMillis() + PAGE_LOOKUP_TIMEOUT_MS);
        } catch (ExecutionException ex) {
            Logs.warn("website page of " + subjectId + " not listed, using the computed page", ex.getCause());
            return computeDetailUrl(subjectId);
        } catch (TimeoutException ex) {
            Log.w(Logs.TAG, "website page of " + subjectId + " not listed in " + PAGE_LOOKUP_TIMEOUT_MS
                    + " ms, using the computed page");
            return computeDetailUrl(subjectId);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return "";
        }
        if (detailUrl.isEmpty()) {
            detailUrl = computeDetailUrl(subjectId);
        }
        synchronized (this.detailUrls) {
            this.detailUrls.put(subjectId, detailUrl);
        }
        return detailUrl;
    }

    private String fetchDetailUrl(String subjectId) throws IOException, JSONException {
        JSONObject data = new JSONObject(this.api.get(this.api.url(Endpoints.SUBJECT + "?subjectId=" + subjectId)))
            .optJSONObject("data");
        return (data != null) ? data.optString("detailUrl", "") : "";
    }

    private String computeDetailUrl(String subjectId) {
        long rest;
        try {
            rest = Long.parseLong(subjectId);
        } catch (NumberFormatException ex) {
            return "";
        }
        StringBuilder sb = new StringBuilder(this.fallbackSite).append("/detail/");
        for (; rest > 0; rest /= BASE62_DIGITS.length()) {
            sb.append(BASE62_DIGITS.charAt((int) (rest % BASE62_DIGITS.length())));
        }
        return sb.toString();
    }

    private WebsitePage currentPageOf(String subjectId, String listedUrl) {
        FutureTask<WebsitePage> lookup;
        synchronized (this.currentPages) {
            lookup = this.currentPages.get(listedUrl);
            if (lookup == null) {
                lookup = new FutureTask<>(() -> followMoves(subjectId, listedUrl));
                this.currentPages.put(listedUrl, lookup);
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
                if (this.currentPages.get(listedUrl) == lookup) {
                    this.currentPages.remove(listedUrl);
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
        connection.setConnectTimeout(WebsiteClient.CONNECT_TIMEOUT_MS);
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

    static String fileKey(String subjectId, int season, int episode, String fileName) {
        return SignedResource.key(subjectId, season, episode) + "/" + fileName;
    }

    private String fetchPlay(String key, String playUrl, Uri page) throws IOException {
        List<String> siteHeaders = this.publishedHeaders.latest();
        WebsiteAnswer answer = requestPlay(key, playUrl, page, siteHeaders);
        if (isRefused(answer)) {
            List<String> published = this.publishedHeaders.refresh();
            if (!published.equals(siteHeaders)) {
                siteHeaders = published;
                answer = requestPlay(key, playUrl, page, siteHeaders);
            }
        }
        String reason = reasonOf(answer.body);
        if (answer.code != HttpURLConnection.HTTP_OK || UPGRADE_NOTICE.equals(reason)) {
            throw new IOException("HTTP " + answer.code + suffixOf(reason) + " for " + Uri.parse(playUrl).getPath());
        }
        if (!VIP_LOCKED.equals(reason)) {
            this.publishedHeaders.saveAccepted(siteHeaders);
        }
        return answer.body;
    }

    private static WebsiteAnswer requestPlay(String key, String playUrl, Uri page, List<String> siteHeaders)
            throws IOException {
        String siteUrl = playUrl + PublishedHeaders.playQueryIn(siteHeaders);
        String playerUrl = siteUrl + playerQueryOf(page);
        WebsiteAnswer answer = request(key, playerUrl,
                WebsiteHeaders.ofPlayer(new URL(playerUrl), new URL(page.toString()), siteHeaders), page.getHost());
        return isRefused(answer)
                ? request(key, siteUrl, WebsiteHeaders.required(page.toString(), siteHeaders), page.getHost()) : answer;
    }

    private static String playerQueryOf(Uri page) {
        String detailPath = page.getLastPathSegment();
        return ((detailPath != null) ? "&detailPath=" + Uri.encode(detailPath) : "") + "&streamSignType=1";
    }

    private static WebsiteAnswer request(String key, String url, List<String> headers, String refererHost)
            throws IOException {
        try {
            WebsiteAnswer answer = WebsiteClient.get(url, headers);
            if (answer.code != HttpURLConnection.HTTP_OK || isRefused(answer)) {
                logRefusal(key, answer.code, reasonOf(answer.body), refererHost);
            }
            return answer;
        } catch (IOException ex) {
            Log.w(Logs.TAG, "website play " + key + ": no answer (" + ex.getClass().getSimpleName() + "), referer host "
                    + refererHost);
            throw ex;
        }
    }

    private static boolean isRefused(WebsiteAnswer answer) {
        String reason = reasonOf(answer.body);
        return answer.code == HttpURLConnection.HTTP_UNAUTHORIZED || answer.code == HttpURLConnection.HTTP_FORBIDDEN
                || UPGRADE_NOTICE.equals(reason) || VIP_LOCKED.equals(reason);
    }

    private static void logRefusal(String key, int code, String reason, String refererHost) {
        Log.w(Logs.TAG, "website play " + key + ": HTTP " + code + suffixOf(reason) + ", referer host " + refererHost);
    }

    private static String reasonOf(String body) {
        if (Endpoints.carriesUpgradeNotice(body)) {
            return UPGRADE_NOTICE;
        }
        try {
            return reasonOf(new JSONObject(body));
        } catch (JSONException ex) {
            return NO_REASON;
        }
    }

    private static String reasonOf(JSONObject answer) {
        JSONObject data = answer.optJSONObject("data");
        JSONArray streams = (data != null) ? data.optJSONArray("streams") : null;
        for (int i = 0; streams != null && i < streams.length(); i++) {
            JSONObject stream = streams.optJSONObject(i);
            if (stream != null && stream.optBoolean("vipLocked") && stream.optString("url").isEmpty()) {
                return VIP_LOCKED;
            }
        }
        String reason = answer.optString("reason", NO_REASON);
        return REASON.matcher(reason).matches() ? reason : NO_REASON;
    }

    private static String suffixOf(String reason) {
        return reason.isEmpty() ? "" : " " + reason;
    }

}
