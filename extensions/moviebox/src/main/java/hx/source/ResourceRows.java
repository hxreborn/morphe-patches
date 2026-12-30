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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import hx.loopback.DashServer;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class ResourceRows {

    private static final long LOWEST_BITRATE_OF_720P = 400_000L;

    private static final int LOWEST_SIZE_PERCENT_OF_720P = 150;

    private static final int BITS_PER_BYTE = 8;

    private static final int WHOLE_PERCENT = 100;

    private ResourceRows() {
    }

    static List<JSONObject> fillLinksFromWebsite(String subjectId, List<JSONObject> rows,
            Map<String, List<JSONObject>> websiteStreams) throws JSONException {
        Map<String, List<JSONObject>> unusedStreams = new LinkedHashMap<>();
        List<JSONObject> filled = new ArrayList<>();
        for (JSONObject row : rows) {
            String key = SignedResource.key(subjectId, row.optInt("se"), row.optInt("ep"));
            List<JSONObject> unused = unusedStreams.get(key);
            if (unused == null) {
                unused = new ArrayList<>(groupOf(websiteStreams, key));
                unusedStreams.put(key, unused);
            }
            JSONObject stream = websiteStreamFor(row, unused);
            if (stream != null) {
                unused.remove(stream);
                filled.add(copyStreamInto(stream, row));
            }
        }
        return filled;
    }

    static List<JSONObject> addWebsiteHeights(String subjectId, JSONObject data, List<JSONObject> rows,
            Map<String, List<JSONObject>> websiteStreams) throws JSONException {
        int listHeight = data.optInt("resolution");
        Map<String, List<JSONObject>> rowsByEpisode = new LinkedHashMap<>();
        for (JSONObject row : rows) {
            addToGroup(rowsByEpisode, SignedResource.key(subjectId, row.optInt("se"), row.optInt("ep")), row);
        }
        Map<String, List<JSONObject>> addedByEpisode = new LinkedHashMap<>();
        List<JSONObject> added = new ArrayList<>();
        for (Map.Entry<String, List<JSONObject>> episode : rowsByEpisode.entrySet()) {
            List<JSONObject> episodeRows = episode.getValue();
            List<JSONObject> episodeStreams = groupOf(websiteStreams, episode.getKey());
            for (JSONObject stream : (listHeight == 0) ? withoutRepeatedFiles(episodeStreams) : episodeStreams) {
                int height = stream.optInt("resolutions");
                if ((listHeight == 0 || height == listHeight) && !hasHeight(episodeRows, "resolution", height)
                        && !hasHeight(groupOf(addedByEpisode, episode.getKey()), "resolution", height)) {
                    JSONObject row = copyStreamInto(stream, new JSONObject(episodeRows.get(0).toString()));
                    row.put("resolution", height);
                    addToGroup(addedByEpisode, episode.getKey(), row);
                    added.add(row);
                }
            }
        }
        if (!added.isEmpty()) {
            data.put("list", withAddedRows(rowsByEpisode, addedByEpisode));
        }
        return added;
    }

    static int addWebsiteTabs(JSONObject data, Map<String, List<JSONObject>> websiteStreams) throws JSONException {
        JSONArray listed = data.optJSONArray("collectionResolutions");
        if (listed == null || listed.length() == 0) {
            return 0;
        }
        Map<Integer, List<JSONObject>> websiteHeights = new TreeMap<>();
        for (List<JSONObject> streams : websiteStreams.values()) {
            for (JSONObject stream : withoutRepeatedFiles(streams)) {
                addToGroup(websiteHeights, stream.optInt("resolutions"), stream);
            }
        }
        Map<Integer, JSONObject> byHeight = new TreeMap<>();
        for (int i = 0; i < listed.length(); i++) {
            JSONObject entry = listed.getJSONObject(i);
            byHeight.put(entry.optInt("resolution"), entry);
        }
        int added = 0;
        for (Map.Entry<Integer, List<JSONObject>> height : websiteHeights.entrySet()) {
            if (!byHeight.containsKey(height.getKey())) {
                byHeight.put(height.getKey(),
                        new JSONObject().put("resolution", height.getKey())
                            .put("averageSize", height.getValue().get(0).optString("size"))
                            .put("epNum", height.getValue().size())
                            .put("requireMemberType", 0)
                            .put("memberIcon", ""));
                added++;
            }
        }
        if (added > 0) {
            data.put("collectionResolutions", new JSONArray(byHeight.values()));
        }
        return added;
    }

    static List<JSONObject> addMissingHeights(List<JSONObject> streams, List<JSONObject> candidates) {
        List<JSONObject> added = new ArrayList<>();
        for (JSONObject candidate : candidates) {
            if (!hasHeight(streams, "resolutions", candidate.optInt("resolutions"))) {
                removeSameFile(streams, candidate);
                streams.add(candidate);
                added.add(candidate);
            }
        }
        return added;
    }

    static List<JSONObject> withoutRepeatedFiles(List<JSONObject> streams) {
        Map<Object, JSONObject> byFile = new LinkedHashMap<>();
        for (JSONObject stream : streams) {
            long size = stream.optLong("size");
            Object file = (size > 0) ? (Object) size : stream;
            JSONObject sameFile = byFile.get(file);
            if (sameFile == null || hasFittingHeight(stream, sameFile, streams)) {
                byFile.put(file, stream);
            }
        }
        return new ArrayList<>(byFile.values());
    }

    private static boolean hasFittingHeight(JSONObject stream, JSONObject sameFile, List<JSONObject> streams) {
        boolean taller = stream.optInt("resolutions") > sameFile.optInt("resolutions");
        return taller == isLargeEnoughFor720p(stream, streams);
    }

    private static boolean isLargeEnoughFor720p(JSONObject file, List<JSONObject> streams) {
        long size = file.optLong("size");
        long seconds = file.optLong("duration");
        if (seconds > 0 && size * BITS_PER_BYTE / seconds >= LOWEST_BITRATE_OF_720P) {
            return true;
        }
        long smallest = size;
        for (JSONObject stream : streams) {
            long streamSize = stream.optLong("size");
            if (streamSize > 0 && stream.optString("codecName").equals(file.optString("codecName"))) {
                smallest = Math.min(smallest, streamSize);
            }
        }
        return size * WHOLE_PERCENT >= smallest * LOWEST_SIZE_PERCENT_OF_720P;
    }

    private static void removeSameFile(List<JSONObject> streams, JSONObject candidate) {
        long size = candidate.optLong("size");
        for (Iterator<JSONObject> remaining = streams.iterator(); size > 0 && remaining.hasNext();) {
            if (remaining.next().optLong("size") == size) {
                remaining.remove();
            }
        }
    }

    static boolean hasHeightAbove(List<JSONObject> items, String heightField, int height) {
        for (JSONObject item : items) {
            if (item.optInt(heightField) > height) {
                return true;
            }
        }
        return false;
    }

    static boolean hasLink(JSONObject row) {
        return !row.optString("resourceLink", "").isEmpty();
    }

    static boolean hasHeight(List<JSONObject> items, String heightField, int height) {
        for (JSONObject item : items) {
            if (item.optInt(heightField) == height) {
                return true;
            }
        }
        return false;
    }

    private static <K> void addToGroup(Map<K, List<JSONObject>> groups, K key, JSONObject item) {
        List<JSONObject> group = groups.get(key);
        if (group == null) {
            group = new ArrayList<>();
            groups.put(key, group);
        }
        group.add(item);
    }

    private static List<JSONObject> groupOf(Map<String, List<JSONObject>> groups, String key) {
        List<JSONObject> group = groups.get(key);
        return (group != null) ? group : Collections.<JSONObject>emptyList();
    }

    @SuppressWarnings("ComparatorCombinators")
    private static JSONArray withAddedRows(Map<String, List<JSONObject>> rowsByEpisode,
            Map<String, List<JSONObject>> addedByEpisode) {
        JSONArray merged = new JSONArray();
        for (Map.Entry<String, List<JSONObject>> episode : rowsByEpisode.entrySet()) {
            List<JSONObject> added = new ArrayList<>(groupOf(addedByEpisode, episode.getKey()));
            Collections.sort(added, (a, b) -> Integer.compare(a.optInt("resolution"), b.optInt("resolution")));
            int next = 0;
            for (JSONObject row : episode.getValue()) {
                while (next < added.size() && added.get(next).optInt("resolution") < row.optInt("resolution")) {
                    merged.put(added.get(next++));
                }
                merged.put(row);
            }
            while (next < added.size()) {
                merged.put(added.get(next++));
            }
        }
        return merged;
    }

    private static JSONObject copyStreamInto(JSONObject stream, JSONObject row) throws JSONException {
        return row.put("resourceId", stream.getString("id"))
            .put("resourceLink", DashServer.asDownload(stream.getString("url")))
            .put("size", stream.optString("size"))
            .put("codecName", stream.optString("codecName"))
            .put("duration", stream.optInt("duration"));
    }

    private static JSONObject websiteStreamFor(JSONObject row, List<JSONObject> streams) {
        JSONObject sameHeight = null;
        for (JSONObject stream : streams) {
            if (stream.optInt("resolutions") != row.optInt("resolution")) {
                continue;
            }
            if (stream.optLong("size") == row.optLong("size")) {
                return stream;
            }
            if (sameHeight == null) {
                sameHeight = stream;
            }
        }
        return sameHeight;
    }

}
