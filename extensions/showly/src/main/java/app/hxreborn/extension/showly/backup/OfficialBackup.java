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

import android.util.JsonReader;

final class OfficialBackup {

    static final String VERSION = "version";

    static final int NEWEST_VERSION = 2;

    static final String CREATED_AT = "createdAt";

    static final String SHOWS = "shows";

    static final String MOVIES = "movies";

    static final String LISTS = "lists";

    static final String MY_TITLES = "cH";

    static final String WATCHLIST = "cW";

    static final String HIDDEN = "cHid";

    static final String WATCHED_EPISODES = "pEp";

    static final String WATCHED_SEASONS = "pSe";

    static final String PINNED = "pP";

    static final String ON_HOLD = "pOH";

    static final String SHOW_RATINGS = "rS";

    static final String SEASON_RATINGS = "rSe";

    static final String EPISODE_RATINGS = "rEp";

    static final String MOVIE_RATINGS = "rM";

    static final String LIST_ENTRIES = "l";

    private Integer version;

    private Long createdAt;

    private OfficialSection shows;

    private OfficialSection movies;

    private OfficialSection lists;

    void read(JsonReader reader, String name) throws IOException {
        switch (name) {
            case VERSION:
                this.version = reader.nextInt();
                break;
            case CREATED_AT:
                this.createdAt = IsoTime.parse(reader.nextString());
                break;
            case SHOWS:
                this.shows = OfficialSection.read(reader);
                break;
            case MOVIES:
                this.movies = OfficialSection.read(reader);
                break;
            case LISTS:
                this.lists = OfficialSection.read(reader);
                break;
            default:
                reader.skipValue();
        }
    }

    void requireReadable() throws InvalidBackupException {
        if (this.version != null && this.version > NEWEST_VERSION) {
            throw InvalidBackupException
                .newer("Backup version " + this.version + " is newer than the supported version " + NEWEST_VERSION);
        }
        if (this.version == null || this.shows == null || this.movies == null || this.lists == null) {
            throw InvalidBackupException.damaged("The file is not a Showly backup");
        }
    }

    Long createdAt() {
        return this.createdAt;
    }

    OfficialSection shows() {
        return this.shows;
    }

    OfficialSection movies() {
        return this.movies;
    }

    OfficialSection lists() {
        return this.lists;
    }

    BackupSummary summary() {
        int ratings = count(this.shows, SHOW_RATINGS, SEASON_RATINGS, EPISODE_RATINGS)
                + count(this.movies, MOVIE_RATINGS);
        return new BackupSummary(count(this.shows, MY_TITLES, WATCHLIST, HIDDEN),
                count(this.movies, MY_TITLES, WATCHLIST, HIDDEN), count(this.shows, WATCHED_EPISODES),
                count(this.lists, LIST_ENTRIES), ratings);
    }

    private static int count(OfficialSection section, String... names) {
        int entries = 0;
        for (String name : names) {
            entries += section.entries(name).size();
        }
        return entries;
    }

}
