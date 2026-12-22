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
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
import android.text.TextUtils;
import android.util.Log;
import hx.loopback.DashServer;
import hx.playback.ResourceListRewriter;
import hx.util.Logs;
import hx.util.RemoteFile;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class DirectFiles {

    private static final int RETENTION = 512;

    private static final long SIZE_LOOKUP_TIMEOUT_MS = 5000L;

    private static final long WEBSITE_LOOKUP_TIMEOUT_MS = 10000L;

    private static final String PREVIEW_PATH_PREFIX = "/preview/";

    private static final String LOW_PATH_PREFIX = "/low/";

    private static final Pattern LOW_TIER = Pattern.compile("/low/(\\d+)p/");

    private static final int ANY_DURATION = 0;

    private static final int ANY_HEIGHT = 0;

    private final MobileApi api;

    private final LegacyResourceList legacyResourceList;

    private final UserUploads userUploads;

    private final WebsiteFiles websiteFiles;

    private final Map<String, String> urls = new LruMap<>(RETENTION);

    private final Map<String, Long> sizes = new LruMap<>(RETENTION);

    private final ExecutorService sizeLookups = Executors.newCachedThreadPool();

    DirectFiles(MobileApi api) {
        this.api = api;
        this.legacyResourceList = new LegacyResourceList(api);
        this.userUploads = new UserUploads(api);
        this.websiteFiles = new WebsiteFiles(api);
    }

    void stopServingWebsiteFiles() {
        this.websiteFiles.stopServing();
    }

    WebsiteFile lookUpWebsiteFile(String subjectId, int season, int episode, String fileName) throws IOException {
        return this.websiteFiles.lookUpFile(subjectId, season, episode, fileName);
    }

    String knownUrl(String resourceId) {
        if (resourceId == null) {
            return null;
        }
        synchronized (this.urls) {
            return this.urls.get(resourceId);
        }
    }

    String resolveUrl(String subjectId, String resourceId, String origin) {
        String known = knownUrl(resourceId);
        if (known != null) {
            return known;
        }
        if (origin == null || resourceId == null) {
            return null;
        }
        String url;
        long length;
        try {
            url = fetchUrl(subjectId, resourceId, origin);
            length = url.isEmpty() ? -1 : RemoteFile.probeLength(url);
        } catch (IOException | JSONException | NumberFormatException ex) {
            Logs.warn("direct file " + resourceId + " not checked", ex);
            return null;
        }
        Log.i(Logs.TAG, "direct file " + resourceId + ": "
                + (url.isEmpty() ? "none" : Uri.parse(url).getHost() + ", " + length + " bytes"));
        if (length <= 0 || url.equals(origin)) {
            return null;
        }
        remember(resourceId, url);
        return url;
    }

    String playInfoFor(String playInfo, String subjectId, int season, int episode) {
        return playInfoFor(playInfo, subjectId, season, episode, ANY_DURATION, ANY_HEIGHT);
    }

    String playInfoLongerThanPreview(String playInfo, String subjectId, int season, int episode) {
        int previewSeconds = previewSeconds(playInfo);
        if (previewSeconds <= 0) {
            return null;
        }
        Log.i(Logs.TAG, "play-info " + subjectId + "/" + season + "/" + episode + ": " + previewSeconds
                + " s preview, looking for a longer direct file");
        return playInfoFor(playInfo, subjectId, season, episode, previewSeconds, ANY_HEIGHT);
    }

    String playInfoTallerThanLowStream(String playInfo, String subjectId, int season, int episode) {
        int lowHeight = lowStreamHeight(playInfo);
        if (lowHeight <= 0) {
            return null;
        }
        Log.i(Logs.TAG, "play-info " + subjectId + "/" + season + "/" + episode + ": only a " + lowHeight
                + "p stream, looking for taller direct files");
        return playInfoFor(playInfo, subjectId, season, episode, ANY_DURATION, lowHeight);
    }

    @SuppressWarnings("ComparatorCombinators")
    private String playInfoFor(String playInfo, String subjectId, int season, int episode, int longerThanSeconds,
            int tallerThanHeight) {
        if (subjectId == null || season < 0 || episode < 0) {
            return null;
        }
        String key = SignedResource.key(subjectId, season, episode);
        Future<List<JSONObject>> websiteLookup = this.sizeLookups
            .submit(() -> this.websiteFiles.streamsOf(subjectId, season, episode));
        try {
            JSONObject root = new JSONObject(playInfo);
            JSONObject data = root.getJSONObject("data");
            List<JSONObject> rows = rowsLongerThan(fetchEpisodeRows(subjectId, season, episode), longerThanSeconds);
            List<JSONObject> streams = (tallerThanHeight == ANY_HEIGHT
                    || ResourceRows.hasHeightAbove(rows, "resolution", tallerThanHeight))
                            ? directStreams(subjectId, rows, key) : new ArrayList<>();
            List<JSONObject> websiteStreams = ResourceRows.addMissingHeights(streams,
                    rowsLongerThan(awaitWebsiteStreams(key, websiteLookup), longerThanSeconds));
            if (!websiteStreams.isEmpty()) {
                Log.i(Logs.TAG, "play-info " + key + ": website files at " + joinResolutions(websiteStreams) + "p");
            }
            if (!ResourceRows.hasHeightAbove(streams, "resolutions", tallerThanHeight)) {
                Log.w(Logs.TAG, "play-info " + key + ": no direct file"
                        + ((tallerThanHeight != ANY_HEIGHT) ? " above " + tallerThanHeight + "p" : ""));
                return null;
            }
            Collections.sort(streams, (a, b) -> Integer.compare(a.optInt("resolutions"), b.optInt("resolutions")));
            String resolutions = joinResolutions(streams);
            data.put("streams", new JSONArray(streams));
            data.put("displayResolutions", resolutions);
            String hosts = joinHosts(streams);
            Log.i(Logs.TAG, "play-info " + key + ": direct files at " + resolutions + "p"
                    + (hosts.isEmpty() ? "" : " on " + hosts));
            return root.toString();
        } catch (IOException | JSONException ex) {
            Logs.warn("play-info " + key + ": direct files not resolved", ex);
            return null;
        } finally {
            websiteLookup.cancel(true);
        }
    }

    String withSizes(String resourceList) {
        try {
            JSONObject root = new JSONObject(resourceList);
            JSONObject data = root.optJSONObject("data");
            String subjectId = (data != null) ? data.optString("subjectId", "") : "";
            JSONArray list = (data != null) ? data.optJSONArray("list") : null;
            if (subjectId.isEmpty() || list == null) {
                return resourceList;
            }
            List<JSONObject> rows = rowsOf(list);
            Map<JSONObject, LinkSource> sources = new IdentityHashMap<>();
            for (JSONObject row : rows) {
                if (ResourceRows.hasLink(row)) {
                    sources.put(row, LinkSource.APP);
                }
            }
            int appLinks = sources.size();
            long websiteDeadline = System.currentTimeMillis() + WEBSITE_LOOKUP_TIMEOUT_MS;
            Map<String, Future<List<JSONObject>>> websiteLookups = submitWebsiteLookups(subjectId, rows);
            List<Callable<Boolean>> lookups = sizeLookupsFor(subjectId, list);
            int sized = countSized(subjectId,
                    this.sizeLookups.invokeAll(lookups, SIZE_LOOKUP_TIMEOUT_MS, TimeUnit.MILLISECONDS));
            Log.i(Logs.TAG, "resource list " + subjectId + ": sized " + sized + " of " + lookups.size() + " items");
            List<JSONObject> rowsWithoutLink = recordResourcePositionLinks(rows, sources);
            fillMissingLinks(subjectId, rowsWithoutLink, sources);
            Map<String, List<JSONObject>> websiteStreams = awaitWebsiteStreams(websiteLookups, websiteDeadline);
            for (JSONObject row : ResourceRows.fillLinksFromWebsite(subjectId, rowsWithoutLink, websiteStreams)) {
                recordLink(row, LinkSource.WEBSITE, sources);
            }
            List<JSONObject> addedRows = ResourceRows.addWebsiteHeights(subjectId, data, rows, websiteStreams);
            for (JSONObject row : addedRows) {
                sources.put(row, LinkSource.WEBSITE_ADDED);
            }
            int addedTabs = ResourceRows.addWebsiteTabs(data, websiteStreams);
            if (!addedRows.isEmpty() || addedTabs > 0) {
                Log.i(Logs.TAG, "resource list " + subjectId + ": added " + addedRows.size() + " items and " + addedTabs
                        + " qualities from the website");
            }
            if (sized == 0 && addedRows.isEmpty() && addedTabs == 0 && sources.size() == appLinks) {
                return resourceList;
            }
            Log.i(Logs.TAG, "resource list " + subjectId + " links: " + describeSources(data, sources));
            return root.toString();
        } catch (JSONException | InterruptedException ex) {
            Logs.warn("resource list sizes not read", ex);
            return resourceList;
        }
    }

    static boolean isPreview(String url) {
        return hasPathPrefix(url, PREVIEW_PATH_PREFIX);
    }

    private static int previewSeconds(String playInfo) {
        return firstStreamInt(playInfo, PREVIEW_PATH_PREFIX, "duration");
    }

    private static int lowStreamHeight(String playInfo) {
        String url = firstStreamUrl(playInfo, LOW_PATH_PREFIX);
        if (url == null) {
            return ANY_HEIGHT;
        }
        Matcher tier = LOW_TIER.matcher(Uri.parse(url).getPath());
        return tier.lookingAt() ? Integer.parseInt(tier.group(1)) : ANY_HEIGHT;
    }

    private static String firstStreamUrl(String playInfo, String pathPrefix) {
        try {
            JSONArray streams = new JSONObject(playInfo).getJSONObject("data").getJSONArray("streams");
            for (int i = 0; i < streams.length(); i++) {
                JSONObject stream = streams.optJSONObject(i);
                if (stream != null && hasPathPrefix(stream.optString("url"), pathPrefix)) {
                    return stream.optString("url");
                }
            }
            return null;
        } catch (JSONException ex) {
            return null;
        }
    }

    private static int firstStreamInt(String playInfo, String pathPrefix, String field) {
        try {
            JSONArray streams = new JSONObject(playInfo).getJSONObject("data").getJSONArray("streams");
            for (int i = 0; i < streams.length(); i++) {
                JSONObject stream = streams.optJSONObject(i);
                if (stream != null && hasPathPrefix(stream.optString("url"), pathPrefix)) {
                    return stream.optInt(field);
                }
            }
            return 0;
        } catch (JSONException ex) {
            return 0;
        }
    }

    private static boolean hasPathPrefix(String url, String prefix) {
        String path = Uri.parse(url).getPath();
        return path != null && path.startsWith(prefix);
    }

    private static List<JSONObject> rowsLongerThan(List<JSONObject> rows, int seconds) {
        List<JSONObject> longer = new ArrayList<>();
        for (JSONObject row : rows) {
            if (seconds == ANY_DURATION || row.optInt("duration") > seconds) {
                longer.add(row);
            }
        }
        return longer;
    }

    private static List<JSONObject> awaitWebsiteStreams(String key, Future<List<JSONObject>> lookup) {
        try {
            return lookup.get(WEBSITE_LOOKUP_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (TimeoutException ex) {
            lookup.cancel(true);
            Log.w(Logs.TAG, "play-info " + key + ": no website answer in " + WEBSITE_LOOKUP_TIMEOUT_MS + " ms");
        } catch (ExecutionException ex) {
            Logs.warn("play-info " + key + ": website files not resolved", ex.getCause());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
        return Collections.emptyList();
    }

    private List<JSONObject> directStreams(String subjectId, List<JSONObject> rows, String key) {
        List<JSONObject> streams = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            try {
                JSONObject row = rows.get(i);
                String resourceId = row.getString("resourceId");
                String url = fetchUrl(subjectId, resourceId, row.optString("resourceLink"));
                if (!url.isEmpty()) {
                    streams.add(streamOf(row, resourceId, url));
                }
            } catch (IOException | JSONException ex) {
                Logs.warn("play-info " + key + ": direct file row " + i + " not resolved", ex);
            }
        }
        return streams;
    }

    private static JSONObject streamOf(JSONObject row, String resourceId, String url) throws JSONException {
        return new JSONObject().put("format", "MP4")
            .put("id", resourceId)
            .put("url", url)
            .put("resolutions", String.valueOf(row.getInt("resolution")))
            .put("size", row.optString("size"))
            .put("duration", row.optInt("duration"))
            .put("codecName", row.optString("codecName"))
            .put("signCookie", "")
            .put("idType", "");
    }

    private static String joinHosts(List<JSONObject> streams) throws JSONException {
        Set<String> hosts = new LinkedHashSet<>();
        for (JSONObject stream : streams) {
            String url = stream.getString("url");
            if (!DashServer.isLoopbackUrl(url)) {
                hosts.add(Uri.parse(url).getHost());
            }
        }
        return TextUtils.join(", ", hosts);
    }

    @SuppressWarnings("SizeReplaceableByIsEmpty")
    private static String joinResolutions(List<JSONObject> streams) throws JSONException {
        StringBuilder resolutions = new StringBuilder();
        for (JSONObject stream : streams) {
            if (resolutions.length() > 0) {
                resolutions.append(',');
            }
            resolutions.append(stream.getString("resolutions"));
        }
        return resolutions.toString();
    }

    private List<JSONObject> fetchEpisodeRows(String subjectId, int season, int episode)
            throws IOException, JSONException {
        JSONObject listing = fetchResourceListing(subjectId, season, episode, 0);
        List<JSONObject> rows = new ArrayList<>();
        addEpisodeRows(rows, listing.getJSONArray("list"), season, episode, 0);
        addMissingResolutions(rows, listing.optJSONArray("collectionResolutions"), subjectId, season, episode);
        fillMissingLinks(subjectId, rowsWithoutResource(rows), new IdentityHashMap<>());
        return rowsWithResource(rows);
    }

    private void addMissingResolutions(List<JSONObject> rows, JSONArray collectionResolutions, String subjectId,
            int season, int episode) throws JSONException {
        if (collectionResolutions == null) {
            return;
        }
        for (int i = 0; i < collectionResolutions.length(); i++) {
            int resolution = collectionResolutions.getJSONObject(i).optInt("resolution");
            if (resolution > 0 && !ResourceRows.hasHeight(rows, "resolution", resolution)) {
                addResolutionRows(rows, subjectId, season, episode, resolution);
            }
        }
    }

    private static List<JSONObject> rowsWithResource(List<JSONObject> rows) {
        return rowsWhereResourceIdPresentIs(rows, true);
    }

    private static List<JSONObject> rowsWithoutResource(List<JSONObject> rows) {
        return rowsWhereResourceIdPresentIs(rows, false);
    }

    private static List<JSONObject> rowsWhereResourceIdPresentIs(List<JSONObject> rows, boolean present) {
        List<JSONObject> matching = new ArrayList<>();
        for (JSONObject row : rows) {
            if (ResourceListRewriter.hasResourceId(row) == present) {
                matching.add(row);
            }
        }
        return matching;
    }

    private void addResolutionRows(List<JSONObject> rows, String subjectId, int season, int episode, int resolution) {
        try {
            JSONArray list = fetchResourceListing(subjectId, season, episode, resolution).getJSONArray("list");
            addEpisodeRows(rows, list, season, episode, resolution);
        } catch (IOException | JSONException ex) {
            Logs.warn("resource list " + SignedResource.key(subjectId, season, episode) + " at " + resolution
                    + "p not read", ex);
        }
    }

    private JSONObject fetchResourceListing(String subjectId, int season, int episode, int resolution)
            throws IOException, JSONException {
        String query = "?subjectId=" + subjectId + "&page=1&perPage=8&all=0&startPosition=1&endPosition=1"
                + "&pagerMode=2&resolution=" + resolution + "&se=" + season + "&epFrom=" + episode + "&epTo=" + episode;
        return new JSONObject(this.api.get(this.api.url(Endpoints.RESOURCE_LIST_V2 + query))).getJSONObject("data");
    }

    private static void addEpisodeRows(List<JSONObject> rows, JSONArray list, int season, int episode, int resolution)
            throws JSONException {
        for (int i = 0; i < list.length(); i++) {
            JSONObject row = list.getJSONObject(i);
            boolean sameEpisode = row.optInt("se", -1) == season && row.optInt("ep", -1) == episode;
            if (sameEpisode && (resolution <= 0 || row.optInt("resolution") == resolution)) {
                rows.add(row);
            }
        }
    }

    private String fetchUrl(String subjectId, String resourceId, String origin) throws IOException, JSONException {
        String known = knownUrl(resourceId);
        if (known != null) {
            return known;
        }
        JSONObject directFile = fetchFile(subjectId, resourceId, origin);
        return (directFile != null) ? directFile.optString("resourceLink", "") : "";
    }

    private JSONObject fetchFile(String subjectId, String resourceId, String origin) throws IOException, JSONException {
        String query = "?subjectId=" + subjectId + "&resourceId=" + resourceId + "&failUrl=" + Uri.encode(origin)
                + "&failCode=404&resourceNum=0";
        JSONObject directFile = fetchFirstPosition(Endpoints.RESOURCE_POSITION_V2 + query);
        return (directFile != null) ? directFile : fetchFirstPosition(Endpoints.RESOURCE_POSITION + query);
    }

    private JSONObject fetchFirstPosition(String pathAndQuery) throws IOException, JSONException {
        JSONArray list = new JSONObject(this.api.get(this.api.url(pathAndQuery))).getJSONObject("data")
            .optJSONArray("list");
        if (list == null || list.length() == 0) {
            return null;
        }
        JSONObject first = list.getJSONObject(0);
        if (Endpoints.carriesUpgradeNotice(first.optString("resourceLink", ""))) {
            Log.w(Logs.TAG, "direct file lookup answered the upgrade notice");
            return null;
        }
        return first;
    }

    private List<Callable<Boolean>> sizeLookupsFor(String subjectId, JSONArray list) {
        List<Callable<Boolean>> lookups = new ArrayList<>();
        for (int i = 0; i < list.length(); i++) {
            JSONObject item = list.optJSONObject(i);
            if (item != null && ResourceListRewriter.hasResourceId(item)) {
                lookups.add(() -> resolveSize(subjectId, item));
            }
        }
        return lookups;
    }

    private static int countSized(String subjectId, List<Future<Boolean>> results) throws InterruptedException {
        int sized = 0;
        for (Future<Boolean> result : results) {
            try {
                if (!result.isCancelled() && result.get()) {
                    sized++;
                }
            } catch (ExecutionException ex) {
                Logs.warn("resource list " + subjectId + ": direct file size not read", ex.getCause());
            }
        }
        return sized;
    }

    private boolean resolveSize(String subjectId, JSONObject item) throws IOException, JSONException {
        String resourceId = item.getString("resourceId");
        Long size = (knownUrl(resourceId) != null) ? cachedSize(resourceId) : null;
        if (size == null) {
            size = lookUpSize(subjectId, resourceId, item.optString("resourceLink", ""));
            if (size == null) {
                return false;
            }
        }
        item.put("size", String.valueOf(size));
        return true;
    }

    private Long cachedSize(String resourceId) {
        synchronized (this.sizes) {
            return this.sizes.get(resourceId);
        }
    }

    private Long lookUpSize(String subjectId, String resourceId, String origin) throws IOException, JSONException {
        JSONObject directFile = fetchFile(subjectId, resourceId, origin);
        String url = (directFile != null) ? directFile.optString("resourceLink", "") : "";
        long length = (directFile != null) ? directFile.optLong("size", 0) : 0;
        if (url.isEmpty() || url.equals(origin) || length <= 0) {
            return null;
        }
        remember(resourceId, url, length);
        return length;
    }

    private List<JSONObject> recordResourcePositionLinks(List<JSONObject> rows, Map<JSONObject, LinkSource> sources) {
        List<JSONObject> rowsWithoutLink = new ArrayList<>();
        for (JSONObject row : rows) {
            if (sources.containsKey(row)) {
                continue;
            }
            if (ResourceListRewriter.hasResourceId(row) && knownUrl(row.optString("resourceId")) != null) {
                sources.put(row, LinkSource.RESOURCE_POSITION);
            } else {
                rowsWithoutLink.add(row);
            }
        }
        return rowsWithoutLink;
    }

    private void fillMissingLinks(String subjectId, List<JSONObject> rowsWithoutLink,
            Map<JSONObject, LinkSource> sources) {
        try {
            this.legacyResourceList.fillMissingLinks(subjectId, rowsWithoutLink);
        } catch (IOException | JSONException ex) {
            Logs.warn("legacy resource list of " + subjectId + " not read", ex);
        }
        recordLinkedRows(rowsWithoutLink, LinkSource.LEGACY_LIST, sources);
        try {
            this.userUploads.fillMissingLinks(subjectId, rowsWithoutLink);
        } catch (IOException | JSONException ex) {
            Logs.warn("user uploads of " + subjectId + " not read", ex);
        }
        recordLinkedRows(rowsWithoutLink, LinkSource.USER_UPLOAD, sources);
    }

    private void recordLinkedRows(List<JSONObject> rows, LinkSource source, Map<JSONObject, LinkSource> sources) {
        for (Iterator<JSONObject> remaining = rows.iterator(); remaining.hasNext();) {
            JSONObject row = remaining.next();
            if (ResourceRows.hasLink(row)) {
                recordLink(row, source, sources);
                remaining.remove();
            }
        }
    }

    private void recordLink(JSONObject row, LinkSource source, Map<JSONObject, LinkSource> sources) {
        sources.put(row, source);
        remember(row.optString("resourceId"), row.optString("resourceLink"), row.optLong("size"));
    }

    private Map<String, Future<List<JSONObject>>> submitWebsiteLookups(String subjectId, List<JSONObject> rows) {
        Map<String, Future<List<JSONObject>>> lookups = new LinkedHashMap<>();
        if (rows.isEmpty() || !hasWebsitePage(subjectId)) {
            return lookups;
        }
        for (JSONObject row : rows) {
            int season = row.optInt("se");
            int episode = row.optInt("ep");
            String key = SignedResource.key(subjectId, season, episode);
            if (!lookups.containsKey(key)) {
                lookups.put(key,
                        this.sizeLookups.submit(() -> this.websiteFiles.streamsOf(subjectId, season, episode)));
            }
        }
        return lookups;
    }

    private boolean hasWebsitePage(String subjectId) {
        try {
            return !this.websiteFiles.lookUpDetailUrl(subjectId).isEmpty();
        } catch (IOException | JSONException ex) {
            Logs.warn("website page of " + subjectId + " not read", ex);
            return false;
        }
    }

    private static Map<String, List<JSONObject>> awaitWebsiteStreams(Map<String, Future<List<JSONObject>>> lookups,
            long deadline) throws InterruptedException {
        Map<String, List<JSONObject>> streams = new LinkedHashMap<>();
        for (Map.Entry<String, Future<List<JSONObject>>> lookup : lookups.entrySet()) {
            try {
                streams.put(lookup.getKey(), lookup.getValue()
                    .get(Math.max(0, deadline - System.currentTimeMillis()), TimeUnit.MILLISECONDS));
            } catch (TimeoutException ex) {
                lookup.getValue().cancel(true);
                Log.w(Logs.TAG,
                        "website files " + lookup.getKey() + ": no answer in " + WEBSITE_LOOKUP_TIMEOUT_MS + " ms");
            } catch (ExecutionException ex) {
                Logs.warn("website files " + lookup.getKey() + " not read", ex.getCause());
            }
        }
        return streams;
    }

    private static String describeSources(JSONObject data, Map<JSONObject, LinkSource> sources) {
        JSONArray list = data.optJSONArray("list");
        StringBuilder description = new StringBuilder();
        for (int i = 0; list != null && i < list.length(); i++) {
            JSONObject row = list.optJSONObject(i);
            if (row == null) {
                continue;
            }
            LinkSource source = sources.get(row);
            description.append((i > 0) ? ", " : "")
                .append(row.optInt("se"))
                .append('/')
                .append(row.optInt("ep"))
                .append(' ')
                .append(row.optInt("resolution"))
                .append("p ")
                .append(((source != null) ? source : LinkSource.NONE).label);
        }
        return description.toString();
    }

    private static List<JSONObject> rowsOf(JSONArray list) {
        List<JSONObject> rows = new ArrayList<>();
        for (int i = 0; i < list.length(); i++) {
            JSONObject row = list.optJSONObject(i);
            if (row != null) {
                rows.add(row);
            }
        }
        return rows;
    }

    private void remember(String resourceId, String url, long size) {
        synchronized (this.sizes) {
            this.sizes.put(resourceId, size);
        }
        remember(resourceId, url);
    }

    private void remember(String resourceId, String url) {
        synchronized (this.urls) {
            this.urls.put(resourceId, url);
        }
    }

}
