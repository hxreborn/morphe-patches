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

import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

public final class EpisodeLengths {

    private static final int RETENTION = 512;

    private static final int FULL_LENGTH_PERCENT = 75;

    private static final int WHOLE_PERCENT = 100;

    private final Map<String, Integer> longestSeconds = new LruMap<>(RETENTION);

    public void recordRows(String subjectId, JSONArray rows) {
        for (int i = 0; rows != null && i < rows.length(); i++) {
            JSONObject row = rows.optJSONObject(i);
            if (row != null && row.has("se") && row.has("ep")) {
                record(SignedResource.key(subjectId, row.optInt("se"), row.optInt("ep")), row.optInt("duration"));
            }
        }
    }

    private void record(String key, int seconds) {
        synchronized (this.longestSeconds) {
            this.longestSeconds.put(key, Math.max(seconds, longestOf(key)));
        }
    }

    int longestOf(String key) {
        synchronized (this.longestSeconds) {
            Integer seconds = this.longestSeconds.get(key);
            return (seconds != null) ? seconds : 0;
        }
    }

    boolean isShortened(String key, int seconds) {
        return isShortened(seconds, longestOf(key));
    }

    public boolean hasFullLengthStreams(String key, JSONObject playInfoData) {
        JSONArray streams = Endpoints.streamsOf(playInfoData);
        return streams.length() > 0 && !Endpoints.hasPreviewStream(playInfoData)
                && !isShortened(key, Endpoints.longestSeconds(streams));
    }

    boolean isEpisodeLength(String key, int seconds) {
        int longest = longestOf(key);
        return longest > 0 && !isShortened(seconds, longest) && !isShortened(longest, seconds);
    }

    static int shortestFullLength(int episodeSeconds) {
        return episodeSeconds * FULL_LENGTH_PERCENT / WHOLE_PERCENT;
    }

    static boolean isShortened(int seconds, int episodeSeconds) {
        return seconds > 0 && (long) seconds * WHOLE_PERCENT < (long) episodeSeconds * FULL_LENGTH_PERCENT;
    }

}
