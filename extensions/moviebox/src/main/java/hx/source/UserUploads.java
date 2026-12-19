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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import android.util.Log;
import hx.playback.ResourceListRewriter;
import hx.util.Logs;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class UserUploads {

    private static final int PAGE_SIZE = 50;

    private static final int SUBJECT_RETENTION = 64;

    private static final Pattern EPISODE_TITLE = Pattern.compile("S(\\d+)EP(\\d+)");

    private static final long EPISODES_PER_SEASON = 1_000_000L;

    private static final long NO_EPISODE = -1L;

    private final MobileApi api;

    private final Map<String, JSONObject> uploadsBySubject = new LruMap<>(SUBJECT_RETENTION);

    UserUploads(MobileApi api) {
        this.api = api;
    }

    List<JSONObject> fillMissingLinks(String subjectId, List<JSONObject> rows) throws IOException, JSONException {
        List<JSONObject> rowsWithoutLink = rowsWithoutLink(rows);
        if (rowsWithoutLink.isEmpty()) {
            return Collections.emptyList();
        }
        JSONObject upload = uploadOf(subjectId);
        if (upload == null) {
            Log.w(Logs.TAG,
                    "user upload " + subjectId + ": none for " + rowsWithoutLink.size() + " items without a link");
            return Collections.emptyList();
        }
        JSONObject collection = upload.optJSONObject("belongToCollection");
        List<JSONObject> filled = (collection != null)
                ? fillFromCollection(collection.getString("collectionId"), rowsWithoutLink)
                : fillFromSingleUpload(upload.getString("ugcVideoId"), rowsWithoutLink);
        Log.i(Logs.TAG, "user upload " + subjectId + ": filled " + filled.size() + " of " + rowsWithoutLink.size()
                + " items without a link");
        return filled;
    }

    private JSONObject uploadOf(String subjectId) throws IOException, JSONException {
        synchronized (this.uploadsBySubject) {
            JSONObject known = this.uploadsBySubject.get(subjectId);
            if (known != null) {
                return known;
            }
        }
        JSONObject upload = fetchData(Endpoints.UPLOAD_OF_SUBJECT + "?subjectId=" + subjectId);
        if (upload == null || upload.optString("ugcVideoId", "").isEmpty()) {
            return null;
        }
        synchronized (this.uploadsBySubject) {
            this.uploadsBySubject.put(subjectId, upload);
        }
        return upload;
    }

    static List<JSONObject> rowsWithoutLink(List<JSONObject> rows) {
        List<JSONObject> rowsWithoutLink = new ArrayList<>();
        for (JSONObject row : rows) {
            if (isMissingLink(row)) {
                rowsWithoutLink.add(row);
            }
        }
        return rowsWithoutLink;
    }

    private static boolean isMissingLink(JSONObject row) {
        return row.optString("resourceLink", "").isEmpty() && !ResourceListRewriter.hasResourceId(row)
                && row.optLong("size") > 0;
    }

    private List<JSONObject> fillFromSingleUpload(String uploadId, List<JSONObject> rowsWithoutLink)
            throws IOException, JSONException {
        JSONObject data = fetchData(Endpoints.UPLOAD_DOWNLOADS + "?ugcVideoId=" + uploadId);
        JSONArray items = (data != null) ? data.getJSONArray("items") : new JSONArray();
        List<JSONObject> filled = new ArrayList<>();
        for (JSONObject row : rowsWithoutLink) {
            if (fillFromAny(row, items)) {
                filled.add(row);
            }
        }
        return filled;
    }

    private List<JSONObject> fillFromCollection(String collectionId, List<JSONObject> rowsWithoutLink)
            throws IOException, JSONException {
        Map<Integer, JSONArray> pages = new HashMap<>();
        JSONObject firstPage = fetchCollectionPage(collectionId, 1);
        pages.put(1, firstPage.getJSONArray("items"));
        int pageCount = Math.max(1,
                (firstPage.getJSONObject("pager").optInt("totalCount") + PAGE_SIZE - 1) / PAGE_SIZE);
        List<JSONObject> filled = new ArrayList<>();
        for (JSONObject row : rowsWithoutLink) {
            long key = episodeKey(row.optInt("se"), row.optInt("ep"));
            JSONObject episode = findEpisode(collectionId, key, pageCount, pages);
            if (episode != null && fillFrom(row, episode)) {
                filled.add(row);
            }
        }
        return filled;
    }

    private JSONObject findEpisode(String collectionId, long key, int pageCount, Map<Integer, JSONArray> pages)
            throws IOException, JSONException {
        int low = 1;
        int high = pageCount;
        while (low <= high) {
            int page = (low + high) >>> 1;
            JSONArray items = collectionPage(collectionId, page, pages);
            if (items.length() == 0) {
                return null;
            }
            long first = episodeKey(items.getJSONObject(0));
            long last = episodeKey(items.getJSONObject(items.length() - 1));
            if (first == NO_EPISODE || last == NO_EPISODE) {
                return null;
            }
            if (key < first) {
                high = page - 1;
            } else if (key > last) {
                low = page + 1;
            } else {
                return episodeOf(items, key);
            }
        }
        return null;
    }

    private static JSONObject episodeOf(JSONArray items, long key) throws JSONException {
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            if (episodeKey(item) == key) {
                return item;
            }
        }
        return null;
    }

    private static boolean fillFromAny(JSONObject row, JSONArray uploads) throws JSONException {
        for (int i = 0; i < uploads.length(); i++) {
            if (fillFrom(row, uploads.getJSONObject(i))) {
                return true;
            }
        }
        return false;
    }

    private static boolean fillFrom(JSONObject row, JSONObject upload) throws JSONException {
        int resolution = row.getInt("resolution");
        long size = row.getLong("size");
        JSONArray resources = upload.optJSONArray("resources");
        for (int i = 0; resources != null && i < resources.length(); i++) {
            JSONObject resource = resources.getJSONObject(i);
            String id = resource.optString("id", "");
            String url = resource.optString("url", "");
            if (resource.optInt("resolutions") == resolution && resource.optLong("size") == size && !id.isEmpty()
                    && !url.isEmpty()) {
                row.put("resourceId", id).put("resourceLink", url);
                return true;
            }
        }
        return false;
    }

    private JSONArray collectionPage(String collectionId, int page, Map<Integer, JSONArray> pages)
            throws IOException, JSONException {
        JSONArray cached = pages.get(page);
        if (cached != null) {
            return cached;
        }
        JSONArray items = fetchCollectionPage(collectionId, page).getJSONArray("items");
        pages.put(page, items);
        return items;
    }

    private JSONObject fetchCollectionPage(String collectionId, int page) throws IOException, JSONException {
        JSONObject data = fetchData(Endpoints.UPLOAD_COLLECTION_DOWNLOADS + "?collectionId=" + collectionId + "&page="
                + page + "&perPage=" + PAGE_SIZE);
        if (data == null) {
            throw new JSONException("user upload collection page " + page + " has no data");
        }
        return data;
    }

    private JSONObject fetchData(String pathAndQuery) throws IOException, JSONException {
        return new JSONObject(this.api.get(this.api.url(pathAndQuery))).optJSONObject("data");
    }

    private static long episodeKey(JSONObject item) {
        Matcher title = EPISODE_TITLE.matcher(item.optString("epTitle", ""));
        return title.matches() ? episodeKey(Integer.parseInt(title.group(1)), Integer.parseInt(title.group(2)))
                : NO_EPISODE;
    }

    private static long episodeKey(int season, int episode) {
        return season * EPISODES_PER_SEASON + episode;
    }

}
