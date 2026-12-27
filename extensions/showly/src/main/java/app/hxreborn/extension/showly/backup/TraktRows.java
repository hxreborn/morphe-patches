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
import java.util.List;

import android.text.TextUtils;
import org.json.JSONArray;
import org.json.JSONObject;

final class TraktRows {

    static final List<String> SHOW_COLUMNS = Collections
        .unmodifiableList(Arrays.asList("id_trakt", "id_tvdb", "id_tmdb", "id_imdb", "id_slug", "id_tvrage", "title",
                "year", "overview", "first_aired", "runtime", "airtime_day", "airtime_time", "airtime_timezone",
                "certification", "network", "country", "trailer", "homepage", "status", "rating", "votes",
                "comment_count", "genres", "aired_episodes", "created_at", "updated_at"));

    static final List<String> MOVIE_COLUMNS = Collections.unmodifiableList(Arrays.asList("id_trakt", "id_tmdb",
            "id_imdb", "id_slug", "title", "year", "overview", "released", "runtime", "country", "trailer", "language",
            "homepage", "status", "rating", "votes", "comment_count", "genres", "updated_at", "created_at"));

    static final List<String> SEASON_COLUMNS = Collections
        .unmodifiableList(Arrays.asList("id_trakt", "id_show_trakt", "season_number", "season_title", "season_overview",
                "season_first_aired", "episodes_count", "episodes_aired_count", "rating", "is_watched"));

    static final List<String> EPISODE_COLUMNS = Collections.unmodifiableList(Arrays.asList("id_trakt", "id_season",
            "id_show_trakt", "id_show_tvdb", "id_show_imdb", "id_show_tmdb", "season_number", "episode_number",
            "episode_number_abs", "episode_overview", "episode_title", "first_aired", "comments_count", "rating",
            "runtime", "votes_count", "is_watched", "last_watched_at"));

    private static final long UNKNOWN = -1;

    private static final String UNKNOWN_STATUS = "unknown";

    private TraktRows() {
    }

    static Object[] show(long id, JSONObject show, long now) {
        JSONObject ids = object(show, "ids");
        JSONObject airs = object(show, "airs");
        return new Object[] { id, ids.optLong("tvdb", UNKNOWN), ids.optLong("tmdb", UNKNOWN), text(ids, "imdb"),
                text(ids, "slug"), ids.optLong("tvrage", UNKNOWN), text(show, "title"), show.optLong("year", UNKNOWN),
                text(show, "overview"), text(show, "first_aired"), show.optLong("runtime", UNKNOWN), text(airs, "day"),
                text(airs, "time"), text(airs, "timezone"), text(show, "certification"), text(show, "network"),
                text(show, "country"), text(show, "trailer"), text(show, "homepage"), status(show),
                show.optDouble("rating", UNKNOWN), show.optLong("votes", UNKNOWN),
                show.optLong("comment_count", UNKNOWN), genres(show), show.optLong("aired_episodes", UNKNOWN), now,
                now };
    }

    static Object[] movie(long id, JSONObject movie, long now) {
        JSONObject ids = object(movie, "ids");
        return new Object[] { id, ids.optLong("tmdb", UNKNOWN), text(ids, "imdb"), text(ids, "slug"),
                text(movie, "title"), movie.optLong("year", UNKNOWN), text(movie, "overview"), text(movie, "released"),
                movie.optLong("runtime", UNKNOWN), text(movie, "country"), text(movie, "trailer"),
                text(movie, "language"), text(movie, "homepage"), status(movie), movie.optDouble("rating", UNKNOWN),
                movie.optLong("votes", UNKNOWN), movie.optLong("comment_count", UNKNOWN), genres(movie), now, now };
    }

    static Object[] season(long showId, JSONObject season, boolean watched) {
        return new Object[] { id(season), showId, season.optLong("number", UNKNOWN), text(season, "title"),
                text(season, "overview"), time(season, "first_aired"), season.optLong("episode_count", UNKNOWN),
                season.optLong("aired_episodes", UNKNOWN), season.optDouble("rating", UNKNOWN), watched ? 1L : 0L };
    }

    static Object[] episode(long showId, JSONObject season, JSONObject episode, boolean watched, Long watchedAt) {
        JSONObject ids = object(episode, "ids");
        return new Object[] { id(episode), id(season), showId, ids.optLong("tvdb", UNKNOWN), text(ids, "imdb"),
                ids.optLong("tmdb", UNKNOWN), season.optLong("number", UNKNOWN), episode.optLong("number", UNKNOWN),
                episode.isNull("number_abs") ? null : (Long) episode.optLong("number_abs"), text(episode, "overview"),
                text(episode, "title"), time(episode, "first_aired"), episode.optLong("comment_count"),
                episode.optDouble("rating", 0), episode.optLong("runtime", UNKNOWN), episode.optLong("votes"),
                watched ? 1L : 0L, watchedAt };
    }

    static long id(JSONObject item) {
        return object(item, "ids").optLong("trakt", UNKNOWN);
    }

    private static JSONObject object(JSONObject parent, String name) {
        JSONObject child = parent.optJSONObject(name);
        return (child != null) ? child : new JSONObject();
    }

    private static String text(JSONObject item, String name) {
        return item.isNull(name) ? "" : item.optString(name);
    }

    private static Long time(JSONObject item, String name) {
        return IsoTime.parse(text(item, name));
    }

    private static String status(JSONObject title) {
        String status = text(title, "status");
        return status.isEmpty() ? UNKNOWN_STATUS : status;
    }

    private static String genres(JSONObject title) {
        JSONArray names = title.optJSONArray("genres");
        List<String> genres = new ArrayList<>();
        for (int index = 0; names != null && index < names.length(); index++) {
            genres.add(names.optString(index));
        }
        return TextUtils.join(",", genres);
    }

}
