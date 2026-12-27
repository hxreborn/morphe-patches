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
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class LibraryMerge {

    private static final String ID = "id";

    private static final String TRAKT_ID = "id_trakt";

    private static final String SHOW_ID = "id_show_trakt";

    private static final String SEASON_NUMBER = "season_number";

    private static final String EPISODE_NUMBER = "episode_number";

    private static final String IS_WATCHED = "is_watched";

    private static final String LAST_WATCHED_AT = "last_watched_at";

    private final Map<LibraryTable, TableRows> library;

    private final Map<LibraryTable, TableRows> backup;

    LibraryMerge(Map<LibraryTable, TableRows> library, Map<LibraryTable, TableRows> backup) {
        this.library = new EnumMap<>(library);
        this.backup = backup;
    }

    Map<LibraryTable, TableRows> merge() {
        this.library.remove(LibraryTable.SETTINGS);
        addMissing(LibraryTable.SHOWS, TRAKT_ID);
        addMissing(LibraryTable.MOVIES, TRAKT_ID);
        addMissing(LibraryTable.CUSTOM_IMAGES, TRAKT_ID, "family", "type");
        addMissing(LibraryTable.RATINGS, TRAKT_ID, "type");
        addEpisodes(addSeasons());
        addCollections(LibraryTable.MY_SHOWS, LibraryTable.WATCHLIST_SHOWS, LibraryTable.HIDDEN_SHOWS);
        addCollections(LibraryTable.MY_MOVIES, LibraryTable.WATCHLIST_MOVIES, LibraryTable.HIDDEN_MOVIES);
        addListItems(addLists());
        return this.library;
    }

    private void addMissing(LibraryTable table, String... keyColumns) {
        TableRows rows = this.library.get(table);
        Set<List<Object>> known = new HashSet<>();
        for (TableRow row : rows) {
            known.add(key(row, keyColumns));
        }
        long nextId = nextId(rows);
        for (TableRow row : backup(table)) {
            if (known.add(key(row, keyColumns))) {
                if (row.has(ID)) {
                    row.set(ID, nextId++);
                }
                rows.add(row.values());
            }
        }
    }

    private Map<Long, Long> addSeasons() {
        TableRows seasons = this.library.get(LibraryTable.SEASONS);
        Set<Long> knownIds = new HashSet<>();
        Map<List<Object>, Long> byNumber = new HashMap<>();
        for (TableRow season : seasons) {
            knownIds.add(season.number(TRAKT_ID));
            byNumber.put(key(season, SHOW_ID, SEASON_NUMBER), season.number(TRAKT_ID));
        }
        Map<Long, Long> librarySeasons = new HashMap<>();
        for (TableRow season : backup(LibraryTable.SEASONS)) {
            Long id = season.number(TRAKT_ID);
            Long known = knownIds.contains(id) ? id : byNumber.get(key(season, SHOW_ID, SEASON_NUMBER));
            if (known == null) {
                seasons.add(season.values());
            }
            librarySeasons.put(id, (known != null) ? known : id);
        }
        return librarySeasons;
    }

    private void addEpisodes(Map<Long, Long> librarySeasons) {
        TableRows episodes = this.library.get(LibraryTable.EPISODES);
        Map<Long, TableRow> byId = new HashMap<>();
        Map<List<Object>, TableRow> byNumber = new HashMap<>();
        for (TableRow episode : episodes) {
            byId.put(episode.number(TRAKT_ID), episode);
            byNumber.put(key(episode, SHOW_ID, SEASON_NUMBER, EPISODE_NUMBER), episode);
        }
        Set<Long> changedSeasons = new HashSet<>();
        for (TableRow episode : backup(LibraryTable.EPISODES)) {
            TableRow known = byId.get(episode.number(TRAKT_ID));
            if (known == null) {
                known = byNumber.get(key(episode, SHOW_ID, SEASON_NUMBER, EPISODE_NUMBER));
            }
            if (known == null) {
                episode.set("id_season", librarySeasons.get(episode.number("id_season")));
                episodes.add(episode.values());
                changedSeasons.add(episode.number("id_season"));
            } else if (episode.isSet(IS_WATCHED) && !known.isSet(IS_WATCHED)) {
                known.set(IS_WATCHED, episode.value(IS_WATCHED));
                known.set(LAST_WATCHED_AT, episode.value(LAST_WATCHED_AT));
                changedSeasons.add(known.number("id_season"));
            }
        }
        updateSeasons(changedSeasons);
    }

    private void updateSeasons(Set<Long> changedSeasons) {
        Map<Long, Long> watchedEpisodes = new HashMap<>();
        for (TableRow episode : this.library.get(LibraryTable.EPISODES)) {
            if (episode.isSet(IS_WATCHED)) {
                Long season = episode.number("id_season");
                Long count = watchedEpisodes.get(season);
                watchedEpisodes.put(season, (count != null) ? count + 1 : 1);
            }
        }
        for (TableRow season : this.library.get(LibraryTable.SEASONS)) {
            Long id = season.number(TRAKT_ID);
            if (changedSeasons.contains(id) && season.number("episodes_count").equals(watchedEpisodes.get(id))) {
                season.set(IS_WATCHED, 1L);
            }
        }
    }

    private void addCollections(LibraryTable mine, LibraryTable watchlist, LibraryTable hidden) {
        Map<Long, TableRow> myTitles = new HashMap<>();
        for (TableRow title : this.library.get(mine)) {
            myTitles.put(title.number(TRAKT_ID), title);
        }
        Set<Long> placed = new HashSet<>(myTitles.keySet());
        for (TableRow title : this.library.get(hidden)) {
            placed.add(title.number(TRAKT_ID));
        }
        Set<Long> started = new HashSet<>();
        for (TableRow title : backup(mine)) {
            Long id = title.number(TRAKT_ID);
            if (myTitles.containsKey(id)) {
                keepLatestWatch(myTitles.get(id), title);
            } else if (!placed.contains(id)) {
                started.add(id);
            }
        }
        addTitles(mine, placed);
        this.library.get(watchlist).removeAll(TRAKT_ID, started);
        for (TableRow title : this.library.get(watchlist)) {
            placed.add(title.number(TRAKT_ID));
        }
        addTitles(watchlist, placed);
        addTitles(hidden, placed);
    }

    private static void keepLatestWatch(TableRow title, TableRow other) {
        Long watchedAt = title.number(LAST_WATCHED_AT);
        Long otherWatchedAt = other.number(LAST_WATCHED_AT);
        if (otherWatchedAt != null && (watchedAt == null || otherWatchedAt > watchedAt)) {
            title.set(LAST_WATCHED_AT, otherWatchedAt);
        }
    }

    private void addTitles(LibraryTable table, Set<Long> placed) {
        TableRows rows = this.library.get(table);
        long nextId = nextId(rows);
        for (TableRow title : backup(table)) {
            if (placed.add(title.number(TRAKT_ID))) {
                title.set(ID, nextId++);
                rows.add(title.values());
            }
        }
    }

    private Map<Long, Long> addLists() {
        TableRows lists = this.library.get(LibraryTable.CUSTOM_LISTS);
        List<TableRow> unmatched = new ArrayList<>();
        for (TableRow list : lists) {
            unmatched.add(list);
        }
        Map<Long, Long> libraryLists = new HashMap<>();
        long nextId = nextId(lists);
        for (TableRow list : backup(LibraryTable.CUSTOM_LISTS)) {
            TableRow known = matchList(unmatched, list);
            Long id = list.number(ID);
            if (known != null) {
                unmatched.remove(known);
                libraryLists.put(id, known.number(ID));
            } else {
                libraryLists.put(id, nextId);
                list.set(ID, nextId++);
                lists.add(list.values());
            }
        }
        return libraryLists;
    }

    private static TableRow matchList(List<TableRow> candidates, TableRow list) {
        for (String column : Arrays.asList(TRAKT_ID, "name")) {
            for (TableRow candidate : candidates) {
                if (list.value(column) != null && list.value(column).equals(candidate.value(column))) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private void addListItems(Map<Long, Long> libraryLists) {
        TableRows items = this.library.get(LibraryTable.CUSTOM_LIST_ITEMS);
        Set<List<Object>> known = new HashSet<>();
        Map<Long, Long> itemCounts = new HashMap<>();
        Map<Long, Long> lastRanks = new HashMap<>();
        for (TableRow item : items) {
            known.add(key(item, "id_list", TRAKT_ID, "type"));
            countItem(item, itemCounts, lastRanks);
        }
        Set<Long> filledLists = new HashSet<>(itemCounts.keySet());
        Set<Long> changedLists = new HashSet<>();
        long nextId = nextId(items);
        for (TableRow item : backup(LibraryTable.CUSTOM_LIST_ITEMS)) {
            Long list = libraryLists.get(item.number("id_list"));
            item.set("id_list", list);
            if (known.add(key(item, "id_list", TRAKT_ID, "type"))) {
                item.set(ID, nextId++);
                if (filledLists.contains(list)) {
                    item.set("rank", lastRanks.get(list) + 1);
                }
                items.add(item.values());
                countItem(item, itemCounts, lastRanks);
                changedLists.add(list);
            }
        }
        for (TableRow list : this.library.get(LibraryTable.CUSTOM_LISTS)) {
            if (changedLists.contains(list.number(ID))) {
                list.set("item_count", itemCounts.get(list.number(ID)));
            }
        }
    }

    private static void countItem(TableRow item, Map<Long, Long> itemCounts, Map<Long, Long> lastRanks) {
        Long list = item.number("id_list");
        Long count = itemCounts.get(list);
        itemCounts.put(list, (count != null) ? count + 1 : 1);
        Long lastRank = lastRanks.get(list);
        lastRanks.put(list, (lastRank != null) ? Math.max(lastRank, item.number("rank")) : item.number("rank"));
    }

    private Iterable<TableRow> backup(LibraryTable table) {
        TableRows rows = this.backup.get(table);
        return (rows != null) ? rows : Collections.<TableRow>emptyList();
    }

    private static List<Object> key(TableRow row, String... columns) {
        Object[] key = new Object[columns.length];
        for (int index = 0; index < key.length; index++) {
            key[index] = row.value(columns[index]);
        }
        return Arrays.asList(key);
    }

    private static long nextId(TableRows rows) {
        long last = 0;
        for (TableRow row : rows) {
            if (row.has(ID)) {
                last = Math.max(last, row.number(ID));
            }
        }
        return last + 1;
    }

}
