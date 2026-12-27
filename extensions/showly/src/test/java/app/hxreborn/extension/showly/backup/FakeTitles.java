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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

class FakeTitles implements TitleSource {

    @Override
    public JSONObject show(long id) throws JSONException {
        return title(id).put("airs", new JSONObject().put("day", "Friday")).put("network", JSONObject.NULL);
    }

    @Override
    public JSONArray seasons(long showId) throws JSONException {
        long base = showId * 100;
        return new JSONArray().put(season(base + 10, 1, 2)).put(season(base + 20, 2, 1));
    }

    @Override
    public JSONObject movie(long id) throws IOException, JSONException {
        return title(id).put("released", "2020-01-01");
    }

    private static JSONObject title(long id) throws JSONException {
        return new JSONObject().put("ids", ids(id))
            .put("title", "Title " + id)
            .put("rating", 7.5)
            .put("genres", new JSONArray().put("drama").put("crime"));
    }

    private static JSONObject season(long id, int number, int episodes) throws JSONException {
        JSONArray listed = new JSONArray();
        for (int episode = 1; episode <= episodes; episode++) {
            listed.put(new JSONObject().put("ids", ids(id + episode))
                .put("season", number)
                .put("number", episode)
                .put("number_abs", JSONObject.NULL)
                .put("first_aired", "2020-01-01T00:00:00.000Z"));
        }
        return new JSONObject().put("ids", ids(id)).put("number", number).put("episodes", listed);
    }

    private static JSONObject ids(long id) throws JSONException {
        return new JSONObject().put("trakt", id).put("imdb", JSONObject.NULL);
    }

}
