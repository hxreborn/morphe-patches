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
package app.hxreborn.extension.showly.backup;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONObject;

final class WatchedEpisodes {

    private final Map<Long, JsonEntry> byId = new HashMap<>();

    private final Map<List<Long>, JsonEntry> byNumber = new HashMap<>();

    private final Set<JsonEntry> matched = new HashSet<>();

    void add(JsonEntry episode) throws InvalidBackupException {
        this.byId.put(episode.number("id"), episode);
        this.byNumber.put(List.of(episode.number("sN"), episode.number("eN")), episode);
    }

    Map<Long, JsonEntry> match(JSONArray seasons) throws InvalidBackupException {
        List<JSONObject> episodes = new ArrayList<>();
        Set<Long> knownIds = new HashSet<>();
        for (int season = 0; season < seasons.length(); season++) {
            JSONArray listed = seasons.optJSONObject(season).optJSONArray("episodes");
            for (int index = 0; listed != null && index < listed.length(); index++) {
                JSONObject episode = listed.optJSONObject(index);
                episodes.add(episode);
                knownIds.add(TraktRows.id(episode));
            }
        }
        Map<Long, JsonEntry> watched = new HashMap<>();
        for (JSONObject episode : episodes) {
            long id = TraktRows.id(episode);
            JsonEntry entry = this.byId.get(id);
            if (entry == null) {
                entry = this.byNumber.get(List.of(episode.optLong("season"), episode.optLong("number")));
                if (entry != null && knownIds.contains(entry.number("id"))) {
                    entry = null;
                }
            }
            if (entry != null) {
                watched.put(id, entry);
                this.matched.add(entry);
            }
        }
        return watched;
    }

    int unmatched() {
        return this.byId.size() - this.matched.size();
    }

}
