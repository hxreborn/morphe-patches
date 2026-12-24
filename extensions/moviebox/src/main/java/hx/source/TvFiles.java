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
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import android.net.Uri;
import android.util.Log;
import hx.loopback.DashServer;
import hx.quality.NoticeClip;
import hx.util.Logs;
import hx.util.PlayBudget;
import hx.util.RemoteFile;
import hx.util.Tasks;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class TvFiles {

    private static final Pattern HEIGHT = Pattern.compile("(\\d{3,4})[pP]?");

    private static final Pattern FILE_NAME = Pattern.compile("tv(\\d{3,4})\\.mp4");

    private static final String ROUTE = "TV";

    private static final int RETENTION = 32;

    private static final long LISTING_TIMEOUT_MS = 5000L;

    private static final long SIZE_PROBE_TIMEOUT_MS = 2000L;

    private static final long SIZE_PROBE_RESERVE_MS = 500L;

    private static final long UNKNOWN_SIZE = -1L;

    private final MobileApi api;

    private final EpisodeLengths lengths;

    private final ExecutorService executor = Executors.newCachedThreadPool();

    private final Map<String, Mp4Link> links = new LruMap<>(RETENTION);

    private volatile boolean served = true;

    TvFiles(MobileApi api, EpisodeLengths lengths) {
        this.api = api;
        this.lengths = lengths;
    }

    void stopServing() {
        this.served = false;
    }

    Mp4Link lookUpFile(String subjectId, int season, int episode, String fileName) throws IOException {
        if (!FILE_NAME.matcher(fileName).matches()) {
            return null;
        }
        String fileKey = WebsiteFiles.fileKey(subjectId, season, episode, fileName);
        Mp4Link known = knownLink(fileKey);
        if (known != null) {
            return known;
        }
        try {
            fetchFilesLongerThan(0, subjectId, season, episode);
        } catch (JSONException ex) {
            throw new IOException("TV files of " + SignedResource.key(subjectId, season, episode) + " unreadable");
        }
        return knownLink(fileKey);
    }

    private Mp4Link knownLink(String fileKey) {
        synchronized (this.links) {
            return this.links.get(fileKey);
        }
    }

    private static String fileNameOf(JSONObject file) {
        return "tv" + heightOf(file) + ".mp4";
    }

    String playInfoLongerThan(PlayAnswer limited) {
        if (!this.served || !limited.shortened) {
            return null;
        }
        String key = limited.key();
        long timeoutMs = PlayBudget.remainingMs(LISTING_TIMEOUT_MS, SIZE_PROBE_RESERVE_MS);
        Future<Collection<JSONObject>> listing = this.executor
            .submit(() -> fetchFilesLongerThan(limited.seconds, limited.subjectId, limited.season, limited.episode));
        limited.recordRoute(ROUTE, "failed");
        try {
            List<JSONObject> streams = probeStreams(Tasks.awaitUntil(listing, System.currentTimeMillis() + timeoutMs),
                    key, limited.subjectId, limited.season, limited.episode);
            if (!streams.isEmpty()) {
                return DirectFiles.withStreams(limited.playInfo, streams, key, "TV");
            }
            limited.recordRoute(ROUTE, "none");
            Log.w(Logs.TAG, "play-info " + key + ": no usable TV file longer than the preview");
        } catch (TimeoutException ex) {
            limited.recordRoute(ROUTE, "no answer");
            Log.w(Logs.TAG, "play-info " + key + ": no TV answer in " + timeoutMs + " ms");
        } catch (ExecutionException ex) {
            Logs.warn("play-info " + key + ": TV files not resolved", ex.getCause());
        } catch (JSONException ex) {
            Logs.warn("play-info " + key + ": TV files not resolved", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
        return null;
    }

    private Collection<JSONObject> fetchFilesLongerThan(int seconds, String subjectId, int season, int episode)
            throws IOException, JSONException {
        String query = "?subjectId=" + subjectId + "&se=" + season + "&ep=" + episode;
        JSONArray listed = new JSONObject(this.api.get(this.api.url(Endpoints.TV_PLAY_INFO + query)))
            .getJSONObject("data")
            .optJSONArray("resources");
        String key = SignedResource.key(subjectId, season, episode);
        Map<Integer, JSONObject> byHeight = new TreeMap<>();
        for (int i = 0; listed != null && i < listed.length(); i++) {
            JSONObject file = listed.optJSONObject(i);
            int height = (file != null) ? heightOf(file) : 0;
            JSONObject longest = byHeight.get(height);
            int longestSeconds = (longest != null) ? longest.optInt("duration") : seconds;
            if (height > 0 && file.optInt("duration") > longestSeconds && !file.optString("url").isEmpty()
                    && !this.lengths.isShortened(key, file.optInt("duration"))) {
                byHeight.put(height, file);
            }
        }
        Collection<JSONObject> files = withoutRepeatedFiles(byHeight.values());
        synchronized (this.links) {
            for (JSONObject file : files) {
                this.links.put(WebsiteFiles.fileKey(subjectId, season, episode, fileNameOf(file)),
                        new Mp4Link(file.optString("url"), null));
            }
        }
        return files;
    }

    public static List<JSONObject> withoutRepeatedFiles(Collection<JSONObject> lowestHeightFirst) {
        Map<String, JSONObject> byPath = new LinkedHashMap<>();
        for (JSONObject file : lowestHeightFirst) {
            String path = String.valueOf(Uri.parse(file.optString("url")).getPath());
            if (!byPath.containsKey(path)) {
                byPath.put(path, file);
            }
        }
        return new ArrayList<>(byPath.values());
    }

    private List<JSONObject> probeStreams(Collection<JSONObject> files, String key, String subjectId, int season,
            int episode) throws InterruptedException, JSONException {
        List<Callable<Long>> probes = new ArrayList<>();
        for (JSONObject file : files) {
            probes.add(() -> RemoteFile.probeLength(file.optString("url")));
        }
        long timeoutMs = PlayBudget.remainingMs(SIZE_PROBE_TIMEOUT_MS, 0);
        Iterator<Future<Long>> sizes = this.executor.invokeAll(probes, timeoutMs, TimeUnit.MILLISECONDS).iterator();
        List<JSONObject> streams = new ArrayList<>();
        for (JSONObject file : files) {
            Future<Long> size = sizes.next();
            long bytes = UNKNOWN_SIZE;
            if (size.isCancelled()) {
                Log.w(Logs.TAG, "play-info " + key + ": TV file size not read in " + timeoutMs + " ms");
            } else {
                try {
                    bytes = size.get();
                } catch (ExecutionException ex) {
                    Logs.warn("play-info " + key + ": TV file not read", ex.getCause());
                    continue;
                }
            }
            JSONObject row = rowOf(file, bytes);
            if (!NoticeClip.isNotice(row)) {
                streams.add(DirectFiles.streamOf(row, file.optString("resourceId"),
                        DashServer.buildCdnUrl(subjectId, season, episode, fileNameOf(file))));
            }
        }
        return streams;
    }

    private static JSONObject rowOf(JSONObject file, long bytes) throws JSONException {
        return new JSONObject().put("url", file.optString("url"))
            .put("resolution", heightOf(file))
            .put("size", (bytes > 0) ? String.valueOf(bytes) : "")
            .put("duration", file.optInt("duration"))
            .put("codecName", file.optString("codec"));
    }

    private static int heightOf(JSONObject file) {
        Matcher height = HEIGHT.matcher(file.optString("resolution"));
        return height.matches() ? Integer.parseInt(height.group(1)) : 0;
    }

}
