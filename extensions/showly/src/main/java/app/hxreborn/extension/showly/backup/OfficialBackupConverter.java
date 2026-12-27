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

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class OfficialBackupConverter {

    private static final String SHOW = "show";

    private static final String MOVIE = "movie";

    private static final List<String> COLLECTION_COLUMNS = Arrays.asList("id", "id_trakt", "created_at", "updated_at");

    private static final List<String> MY_SHOWS_COLUMNS = Arrays.asList("id", "id_trakt", "created_at", "updated_at",
            "last_watched_at");

    private static final List<String> RATING_COLUMNS = Arrays.asList("id_trakt", "type", "rating", "season_number",
            "episode_number", "rated_at", "created_at", "updated_at");

    private static final List<String> LIST_COLUMNS = Arrays.asList("id", "id_trakt", "id_slug", "name", "description",
            "privacy", "display_numbers", "allow_comments", "sort_by", "sort_how", "sort_by_local", "sort_how_local",
            "filter_type_local", "item_count", "comment_count", "likes", "created_at", "updated_at");

    private static final List<String> LIST_ITEM_COLUMNS = Arrays.asList("id", "id_list", "id_trakt", "type", "rank",
            "listed_at", "created_at", "updated_at");

    private final OfficialBackup backup;

    private final TitleSource titles;

    private final ConversionProgress progress;

    private final long now;

    private final Map<LibraryTable, TableRows> tables = new EnumMap<>(LibraryTable.class);

    private final Map<Long, String> shows = new LinkedHashMap<>();

    private final Map<Long, String> movies = new LinkedHashMap<>();

    private final List<String> missingTitles = new ArrayList<>();

    private int missingEpisodes;

    private int position;

    OfficialBackupConverter(OfficialBackup backup, TitleSource titles, ConversionProgress progress, long now) {
        this.backup = backup;
        this.titles = titles;
        this.progress = progress;
        this.now = now;
        this.tables.put(LibraryTable.SHOWS, new TableRows(TraktRows.SHOW_COLUMNS));
        this.tables.put(LibraryTable.MOVIES, new TableRows(TraktRows.MOVIE_COLUMNS));
        this.tables.put(LibraryTable.SEASONS, new TableRows(TraktRows.SEASON_COLUMNS));
        this.tables.put(LibraryTable.EPISODES, new TableRows(TraktRows.EPISODE_COLUMNS));
        this.tables.put(LibraryTable.MY_SHOWS, new TableRows(MY_SHOWS_COLUMNS));
        this.tables.put(LibraryTable.WATCHLIST_SHOWS, new TableRows(COLLECTION_COLUMNS));
        this.tables.put(LibraryTable.HIDDEN_SHOWS, new TableRows(COLLECTION_COLUMNS));
        this.tables.put(LibraryTable.MY_MOVIES, new TableRows(COLLECTION_COLUMNS));
        this.tables.put(LibraryTable.WATCHLIST_MOVIES, new TableRows(COLLECTION_COLUMNS));
        this.tables.put(LibraryTable.HIDDEN_MOVIES, new TableRows(COLLECTION_COLUMNS));
        this.tables.put(LibraryTable.RATINGS, new TableRows(RATING_COLUMNS));
        this.tables.put(LibraryTable.CUSTOM_LISTS, new TableRows(LIST_COLUMNS));
        this.tables.put(LibraryTable.CUSTOM_LIST_ITEMS, new TableRows(LIST_ITEM_COLUMNS));
        this.tables.put(LibraryTable.SHOWS_SYNC_LOG, new TableRows(Arrays.asList("id_show_trakt", "synced_at")));
        this.tables.put(LibraryTable.MOVIES_SYNC_LOG, new TableRows(Arrays.asList("id_movie_trakt", "synced_at")));
    }

    ConvertedBackup convert() throws IOException, JSONException {
        collectTitles(this.shows, this.backup.shows(), SHOW);
        collectTitles(this.movies, this.backup.movies(), MOVIE);
        for (JsonEntry episode : this.backup.shows().entries(OfficialBackup.WATCHED_EPISODES)) {
            addUntitled(this.shows, episode.number("sId"), SHOW);
        }
        loadShows();
        loadMovies();
        addCollections();
        addRatings();
        addLists();
        Map<String, Map<String, Object>> preferences = new LinkedHashMap<>();
        preferences.put(StoredPreferences.PINNED_SHOWS, idPreferences(this.backup.shows().ids(OfficialBackup.PINNED)));
        preferences.put(StoredPreferences.ON_HOLD_SHOWS,
                idPreferences(this.backup.shows().ids(OfficialBackup.ON_HOLD)));
        preferences.put(StoredPreferences.PINNED_MOVIES,
                idPreferences(this.backup.movies().ids(OfficialBackup.PINNED)));
        return new ConvertedBackup(new LibraryBackup(this.tables, preferences),
                Collections.unmodifiableList(this.missingTitles), this.missingEpisodes);
    }

    private void collectTitles(Map<Long, String> found, OfficialSection section, String type)
            throws InvalidBackupException {
        for (String collection : Arrays.asList(OfficialBackup.MY_TITLES, OfficialBackup.WATCHLIST,
                OfficialBackup.HIDDEN)) {
            for (JsonEntry title : section.entries(collection)) {
                found.put(title.number("id"), title.text("t"));
            }
        }
        for (JsonEntry list : this.backup.lists().entries(OfficialBackup.LIST_ENTRIES)) {
            for (JsonEntry item : list.children("it")) {
                if (type.equals(item.text("t"))) {
                    addUntitled(found, item.number("tId"), type);
                }
            }
        }
    }

    private static void addUntitled(Map<Long, String> found, long id, String type) {
        if (!found.containsKey(id)) {
            found.put(id, "Trakt " + type + " " + id);
        }
    }

    private void loadShows() throws IOException, JSONException {
        Set<Long> myShows = new HashSet<>();
        for (JsonEntry show : this.backup.shows().entries(OfficialBackup.MY_TITLES)) {
            myShows.add(show.number("id"));
        }
        Map<Long, WatchedEpisodes> watched = watchedEpisodesByShow();
        for (Map.Entry<Long, String> title : new ArrayList<>(this.shows.entrySet())) {
            long id = title.getKey();
            startTitle();
            JSONObject show = this.titles.show(id);
            if (show == null) {
                this.shows.remove(id);
                this.missingTitles.add(title.getValue());
                continue;
            }
            rows(LibraryTable.SHOWS).add(TraktRows.show(id, show, this.now));
            rows(LibraryTable.SHOWS_SYNC_LOG).add(id, this.now);
            WatchedEpisodes episodes = watched.get(id);
            if (episodes != null || myShows.contains(id)) {
                addSeasons(id, (episodes != null) ? episodes : new WatchedEpisodes(), myShows.contains(id));
            }
        }
    }

    private Map<Long, WatchedEpisodes> watchedEpisodesByShow() throws InvalidBackupException {
        Map<Long, WatchedEpisodes> byShow = new HashMap<>();
        for (JsonEntry episode : this.backup.shows().entries(OfficialBackup.WATCHED_EPISODES)) {
            long showId = episode.number("sId");
            WatchedEpisodes episodes = byShow.get(showId);
            if (episodes == null) {
                episodes = new WatchedEpisodes();
                byShow.put(showId, episodes);
            }
            episodes.add(episode);
        }
        return byShow;
    }

    private void addSeasons(long showId, WatchedEpisodes episodes, boolean keepUnwatched)
            throws IOException, JSONException {
        JSONArray listed = this.titles.seasons(showId);
        JSONArray seasons = (listed != null) ? listed : new JSONArray();
        Map<Long, JsonEntry> watched = episodes.match(seasons);
        this.missingEpisodes += episodes.unmatched();
        for (int index = 0; index < seasons.length(); index++) {
            addSeason(showId, seasons.getJSONObject(index), watched, keepUnwatched);
        }
    }

    private void addSeason(long showId, JSONObject season, Map<Long, JsonEntry> watched, boolean keepUnwatched)
            throws IOException, JSONException {
        JSONArray listed = season.optJSONArray("episodes");
        int total = (listed != null) ? listed.length() : 0;
        int watchedCount = 0;
        for (int index = 0; index < total; index++) {
            JSONObject episode = listed.getJSONObject(index);
            JsonEntry entry = watched.get(TraktRows.id(episode));
            if (entry != null) {
                watchedCount++;
            }
            if (entry != null || keepUnwatched) {
                Long watchedAt = (entry != null) ? entry.optionalTime("a") : null;
                rows(LibraryTable.EPISODES).add(TraktRows.episode(showId, season, episode, entry != null, watchedAt));
            }
        }
        if (watchedCount > 0 || keepUnwatched) {
            rows(LibraryTable.SEASONS).add(TraktRows.season(showId, season, total > 0 && watchedCount == total));
        }
    }

    private void loadMovies() throws IOException, JSONException {
        for (Map.Entry<Long, String> title : new ArrayList<>(this.movies.entrySet())) {
            long id = title.getKey();
            startTitle();
            JSONObject movie = this.titles.movie(id);
            if (movie == null) {
                this.movies.remove(id);
                this.missingTitles.add(title.getValue());
                continue;
            }
            rows(LibraryTable.MOVIES).add(TraktRows.movie(id, movie, this.now));
            rows(LibraryTable.MOVIES_SYNC_LOG).add(id, this.now);
        }
    }

    private void startTitle() throws IOException {
        this.position++;
        this.progress.titleStarted(this.position, this.shows.size() + this.movies.size() + this.missingTitles.size());
    }

    private void addCollections() throws InvalidBackupException {
        Set<Long> placed = new HashSet<>();
        for (JsonEntry show : unplaced(this.backup.shows(), OfficialBackup.MY_TITLES, this.shows, placed)) {
            TableRows rows = rows(LibraryTable.MY_SHOWS);
            long addedAt = show.time("a");
            rows.add(rows.size() + 1L, show.number("id"), addedAt, addedAt, show.time("u"));
        }
        addCollection(LibraryTable.WATCHLIST_SHOWS,
                unplaced(this.backup.shows(), OfficialBackup.WATCHLIST, this.shows, placed));
        addCollection(LibraryTable.HIDDEN_SHOWS,
                unplaced(this.backup.shows(), OfficialBackup.HIDDEN, this.shows, placed));
        placed.clear();
        addCollection(LibraryTable.MY_MOVIES,
                unplaced(this.backup.movies(), OfficialBackup.MY_TITLES, this.movies, placed));
        addCollection(LibraryTable.WATCHLIST_MOVIES,
                unplaced(this.backup.movies(), OfficialBackup.WATCHLIST, this.movies, placed));
        addCollection(LibraryTable.HIDDEN_MOVIES,
                unplaced(this.backup.movies(), OfficialBackup.HIDDEN, this.movies, placed));
    }

    private static List<JsonEntry> unplaced(OfficialSection section, String collection, Map<Long, String> loaded,
            Set<Long> placed) throws InvalidBackupException {
        List<JsonEntry> titles = new ArrayList<>();
        for (JsonEntry title : section.entries(collection)) {
            long id = title.number("id");
            if (loaded.containsKey(id) && placed.add(id)) {
                titles.add(title);
            }
        }
        return titles;
    }

    private void addCollection(LibraryTable table, List<JsonEntry> titles) throws InvalidBackupException {
        TableRows rows = rows(table);
        for (JsonEntry title : titles) {
            long addedAt = title.time("a");
            rows.add(rows.size() + 1L, title.number("id"), addedAt, addedAt);
        }
    }

    private void addRatings() throws InvalidBackupException {
        addRatings(this.backup.shows().entries(OfficialBackup.SHOW_RATINGS), SHOW);
        addRatings(this.backup.shows().entries(OfficialBackup.SEASON_RATINGS), "season");
        addRatings(this.backup.shows().entries(OfficialBackup.EPISODE_RATINGS), "episode");
        addRatings(this.backup.movies().entries(OfficialBackup.MOVIE_RATINGS), MOVIE);
    }

    private void addRatings(List<JsonEntry> ratings, String type) throws InvalidBackupException {
        for (JsonEntry rating : ratings) {
            rows(LibraryTable.RATINGS).add(rating.number("id"), type, rating.number("r"), rating.optionalNumber("sN"),
                    rating.optionalNumber("eN"), rating.time("rA"), this.now, this.now);
        }
    }

    private void addLists() throws InvalidBackupException {
        for (JsonEntry list : this.backup.lists().entries(OfficialBackup.LIST_ENTRIES)) {
            long listId = list.number("id");
            Set<List<Object>> added = new LinkedHashSet<>();
            for (JsonEntry item : list.children("it")) {
                long id = item.number("tId");
                String type = item.text("t");
                boolean loaded = (SHOW.equals(type) ? this.shows : this.movies).containsKey(id);
                if (loaded && added.add(List.of(id, type))) {
                    TableRows items = rows(LibraryTable.CUSTOM_LIST_ITEMS);
                    items.add(items.size() + 1L, listId, id, type, item.number("r"), item.time("l"), item.time("c"),
                            item.time("u"));
                }
            }
            rows(LibraryTable.CUSTOM_LISTS).add(listId, list.optionalNumber("tId"), list.text("sId"), list.text("n"),
                    list.optionalText("d"), list.text("p"), 0L, 1L, "rank", "asc", "rank", "asc", SHOW + "," + MOVIE,
                    (long) added.size(), 0L, 0L, list.time("c"), list.time("u"));
        }
    }

    private static Map<String, Object> idPreferences(List<Long> ids) {
        Map<String, Object> preferences = new LinkedHashMap<>();
        for (Long id : ids) {
            preferences.put(id.toString(), id);
        }
        return preferences;
    }

    private TableRows rows(LibraryTable table) {
        return this.tables.get(table);
    }

}
