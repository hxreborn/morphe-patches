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
import java.util.List;
import java.util.Map;

import android.net.Uri;
import android.util.Log;
import hx.loopback.DashServer;
import hx.util.Logs;
import hx.util.Streams;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class WebsiteFiles {

    private static final int RETENTION = 64;

    private static final int TIMEOUT_MS = 10000;

    private final MobileApi api;

    private final Map<String, String> detailUrls = new LruMap<>(RETENTION);

    private final Map<String, WebsiteFile> files = new LruMap<>(RETENTION);

    WebsiteFiles(MobileApi api) {
        this.api = api;
    }

    List<JSONObject> fetchStreams(String subjectId, int season, int episode) throws IOException, JSONException {
        String detailUrl = lookUpDetailUrl(subjectId);
        if (detailUrl.isEmpty()) {
            return Collections.emptyList();
        }
        Uri detail = Uri.parse(detailUrl);
        String playUrl = detail.getScheme() + "://" + detail.getAuthority() + "/" + Endpoints.WEBSITE_PLAY
                + "?subjectId=" + subjectId + "&se=" + season + "&ep=" + episode;
        JSONObject data = new JSONObject(fetch(playUrl, detailUrl)).optJSONObject("data");
        JSONArray listed = (data != null) ? data.optJSONArray("streams") : null;
        List<JSONObject> streams = new ArrayList<>();
        for (int i = 0; listed != null && i < listed.length(); i++) {
            JSONObject stream = listed.getJSONObject(i);
            String url = stream.optString("url", "");
            int height = stream.optInt("resolutions");
            if (url.isEmpty() || height <= 0) {
                continue;
            }
            String fileName = "web" + height + ".mp4";
            synchronized (this.files) {
                this.files.put(fileKey(subjectId, season, episode, fileName), new WebsiteFile(url, detailUrl));
            }
            streams.add(new JSONObject().put("format", "MP4")
                .put("id", stream.optString("id"))
                .put("url", DashServer.buildCdnUrl(subjectId, season, episode, fileName))
                .put("resolutions", String.valueOf(height))
                .put("size", stream.optString("size"))
                .put("duration", stream.optInt("duration"))
                .put("codecName", stream.optString("codecName"))
                .put("signCookie", "")
                .put("idType", ""));
        }
        Log.i(Logs.TAG, "website files " + SignedResource.key(subjectId, season, episode) + ": " + streams.size()
                + " on " + detail.getHost());
        return streams;
    }

    WebsiteFile knownFile(String subjectId, int season, int episode, String fileName) {
        synchronized (this.files) {
            return this.files.get(fileKey(subjectId, season, episode, fileName));
        }
    }

    private String lookUpDetailUrl(String subjectId) throws IOException, JSONException {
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

    private static String fileKey(String subjectId, int season, int episode, String fileName) {
        return SignedResource.key(subjectId, season, episode) + "/" + fileName;
    }

    private static String fetch(String url, String referer) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("Referer", referer);
        try {
            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + code + " for " + Uri.parse(url).getPath());
            }
            try (InputStream in = connection.getInputStream()) {
                return new String(Streams.readAll(in), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

}
