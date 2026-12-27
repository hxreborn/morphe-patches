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
import java.util.HashMap;
import java.util.Map;

import android.util.JsonWriter;

final class OfficialBackupWriter {

    private static final String PLATFORM = "android";

    private static final String EPISODE = "episode";

    private static final long UNKNOWN = -1;

    private final JsonWriter writer;

    private final LibraryBackup library;

    private final Map<Long, TableRow> shows;

    private final Map<Long, TableRow> movies;

    private final Map<Long, TableRow> seasons;

    private final Map<Long, TableRow> episodes;

    OfficialBackupWriter(JsonWriter writer, LibraryBackup library) {
        this.writer = writer;
        this.library = library;
        this.shows = byTraktId(LibraryTable.SHOWS);
        this.movies = byTraktId(LibraryTable.MOVIES);
        this.seasons = byTraktId(LibraryTable.SEASONS);
        this.episodes = byTraktId(LibraryTable.EPISODES);
    }

    private Map<Long, TableRow> byTraktId(LibraryTable table) {
        Map<Long, TableRow> rows = new HashMap<>();
        for (TableRow row : this.library.rows(table)) {
            rows.put(row.number("id_trakt"), row);
        }
        return rows;
    }

    void write(long createdAt) throws IOException {
        this.writer.name(OfficialBackup.VERSION).value(OfficialBackup.NEWEST_VERSION);
        this.writer.name("platform").value(PLATFORM);
        this.writer.name(OfficialBackup.CREATED_AT).value(IsoTime.format(createdAt));
        this.writer.name(OfficialBackup.SHOWS).beginObject();
        writeShows();
        this.writer.endObject();
        this.writer.name(OfficialBackup.MOVIES).beginObject();
        writeMovies();
        this.writer.endObject();
        this.writer.name(OfficialBackup.LISTS).beginObject();
        writeLists();
        this.writer.endObject();
    }

    private void writeShows() throws IOException {
        writeTitles(OfficialBackup.MY_TITLES, this.shows, LibraryTable.MY_SHOWS, "created_at", "last_watched_at");
        writeTitles(OfficialBackup.WATCHLIST, this.shows, LibraryTable.WATCHLIST_SHOWS, "created_at", "updated_at");
        writeTitles(OfficialBackup.HIDDEN, this.shows, LibraryTable.HIDDEN_SHOWS, "created_at", "updated_at");
        writeWatchedEpisodes();
        writeWatchedSeasons();
        writeIds(OfficialBackup.PINNED, StoredPreferences.PINNED_SHOWS);
        writeIds(OfficialBackup.ON_HOLD, StoredPreferences.ON_HOLD_SHOWS);
        writeTitleRatings(OfficialBackup.SHOW_RATINGS, "show", this.shows);
        writePartRatings(OfficialBackup.SEASON_RATINGS, "season", this.seasons);
        writePartRatings(OfficialBackup.EPISODE_RATINGS, EPISODE, this.episodes);
    }

    private void writeMovies() throws IOException {
        writeTitles(OfficialBackup.MY_TITLES, this.movies, LibraryTable.MY_MOVIES, "updated_at", null);
        writeTitles(OfficialBackup.WATCHLIST, this.movies, LibraryTable.WATCHLIST_MOVIES, "created_at", null);
        writeTitles(OfficialBackup.HIDDEN, this.movies, LibraryTable.HIDDEN_MOVIES, "created_at", null);
        writeIds(OfficialBackup.PINNED, StoredPreferences.PINNED_MOVIES);
        writeTitleRatings(OfficialBackup.MOVIE_RATINGS, "movie", this.movies);
    }

    private void writeTitles(String name, Map<Long, TableRow> titles, LibraryTable table, String addedColumn,
            String updatedColumn) throws IOException {
        this.writer.name(name).beginArray();
        for (TableRow row : this.library.rows(table)) {
            long id = row.number("id_trakt");
            this.writer.beginObject();
            this.writer.name("id").value(id);
            this.writer.name("tmId").value(tmdbId(titles, id));
            this.writer.name("t").value(titles.get(id).text("title"));
            writeTime("a", row.number(addedColumn));
            if (updatedColumn != null) {
                Long updatedAt = row.number(updatedColumn);
                writeTime("u", (updatedAt != null) ? updatedAt : row.number("updated_at"));
            }
            this.writer.endObject();
        }
        this.writer.endArray();
    }

    private void writeWatchedEpisodes() throws IOException {
        this.writer.name(OfficialBackup.WATCHED_EPISODES).beginArray();
        for (TableRow episode : this.library.rows(LibraryTable.EPISODES)) {
            if (episode.isSet("is_watched")) {
                this.writer.beginObject();
                this.writer.name("id").value(episode.number("id_trakt"));
                writeShowOf(episode);
                this.writer.name("eN").value(episode.number("episode_number"));
                this.writer.name("sN").value(episode.number("season_number"));
                if (episode.number("last_watched_at") != null) {
                    writeTime("a", episode.number("last_watched_at"));
                }
                this.writer.endObject();
            }
        }
        this.writer.endArray();
    }

    private void writeWatchedSeasons() throws IOException {
        this.writer.name(OfficialBackup.WATCHED_SEASONS).beginArray();
        for (TableRow season : this.library.rows(LibraryTable.SEASONS)) {
            if (season.isSet("is_watched")) {
                this.writer.beginObject();
                this.writer.name("id").value(season.number("id_trakt"));
                writeShowOf(season);
                this.writer.name("sN").value(season.number("season_number"));
                this.writer.endObject();
            }
        }
        this.writer.endArray();
    }

    private void writePartRatings(String name, String type, Map<Long, TableRow> parts) throws IOException {
        this.writer.name(name).beginArray();
        for (TableRow rating : this.library.rows(LibraryTable.RATINGS)) {
            if (type.equals(rating.text("type"))) {
                long id = rating.number("id_trakt");
                this.writer.beginObject();
                this.writer.name("id").value(id);
                writeShowOf(parts.get(id));
                this.writer.name("sN").value(known(rating.number("season_number")));
                if (EPISODE.equals(type)) {
                    this.writer.name("eN").value(known(rating.number("episode_number")));
                }
                writeRating(rating);
                this.writer.endObject();
            }
        }
        this.writer.endArray();
    }

    private void writeTitleRatings(String name, String type, Map<Long, TableRow> titles) throws IOException {
        this.writer.name(name).beginArray();
        for (TableRow rating : this.library.rows(LibraryTable.RATINGS)) {
            if (type.equals(rating.text("type"))) {
                long id = rating.number("id_trakt");
                this.writer.beginObject();
                this.writer.name("id").value(id);
                this.writer.name("tmId").value(tmdbId(titles, id));
                writeRating(rating);
                this.writer.endObject();
            }
        }
        this.writer.endArray();
    }

    private void writeRating(TableRow rating) throws IOException {
        this.writer.name("r").value(rating.number("rating"));
        writeTime("rA", rating.number("rated_at"));
    }

    private void writeShowOf(TableRow part) throws IOException {
        long showId = (part != null) ? part.number("id_show_trakt") : UNKNOWN;
        this.writer.name("sId").value(showId);
        this.writer.name("stmId").value(tmdbId(this.shows, showId));
    }

    private void writeIds(String name, String file) throws IOException {
        this.writer.name(name).beginArray();
        for (Object id : this.library.preferences().get(file).values()) {
            this.writer.value((Number) id);
        }
        this.writer.endArray();
    }

    private void writeLists() throws IOException {
        this.writer.name(OfficialBackup.LIST_ENTRIES).beginArray();
        for (TableRow list : this.library.rows(LibraryTable.CUSTOM_LISTS)) {
            this.writer.beginObject();
            this.writer.name("id").value(list.number("id"));
            if (list.number("id_trakt") != null) {
                this.writer.name("tId").value(list.number("id_trakt"));
            }
            this.writer.name("sId").value(list.text("id_slug"));
            this.writer.name("n").value(list.text("name"));
            if (list.text("description") != null) {
                this.writer.name("d").value(list.text("description"));
            }
            this.writer.name("p").value(list.text("privacy"));
            this.writer.name("ic").value(list.number("item_count"));
            writeTime("c", list.number("created_at"));
            writeTime("u", list.number("updated_at"));
            this.writer.name("it").beginArray();
            writeListItems(list.number("id"));
            this.writer.endArray();
            this.writer.endObject();
        }
        this.writer.endArray();
    }

    private void writeListItems(Long listId) throws IOException {
        for (TableRow item : this.library.rows(LibraryTable.CUSTOM_LIST_ITEMS)) {
            if (listId.equals(item.number("id_list"))) {
                long id = item.number("id_trakt");
                Map<Long, TableRow> titles = "show".equals(item.text("type")) ? this.shows : this.movies;
                this.writer.beginObject();
                this.writer.name("id").value(item.number("id"));
                this.writer.name("lId").value(listId);
                this.writer.name("tId").value(id);
                this.writer.name("tmId").value(tmdbId(titles, id));
                this.writer.name("t").value(item.text("type"));
                this.writer.name("r").value(item.number("rank"));
                writeTime("l", item.number("listed_at"));
                writeTime("c", item.number("created_at"));
                writeTime("u", item.number("updated_at"));
                this.writer.endObject();
            }
        }
    }

    private void writeTime(String name, long millis) throws IOException {
        this.writer.name(name).value(IsoTime.format(millis));
    }

    private static long tmdbId(Map<Long, TableRow> titles, long id) {
        TableRow title = titles.get(id);
        return (title != null) ? title.number("id_tmdb") : UNKNOWN;
    }

    private static long known(Long number) {
        return (number != null) ? number : UNKNOWN;
    }

}
