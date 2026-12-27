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
import java.util.List;
import java.util.Locale;

import android.text.TextUtils;

final class BackupSummary {

    final int shows;

    final int movies;

    final int watchedEpisodes;

    final int lists;

    final int ratings;

    BackupSummary(int shows, int movies, int watchedEpisodes, int lists, int ratings) {
        this.shows = shows;
        this.movies = movies;
        this.watchedEpisodes = watchedEpisodes;
        this.lists = lists;
        this.ratings = ratings;
    }

    boolean isEmpty() {
        return this.shows + this.movies + this.watchedEpisodes + this.lists + this.ratings == 0;
    }

    String describe() {
        List<String> parts = new ArrayList<>();
        addPart(parts, this.shows, "show");
        addPart(parts, this.movies, "movie");
        addPart(parts, this.watchedEpisodes, "watched episode");
        addPart(parts, this.lists, "list");
        addPart(parts, this.ratings, "rating");
        if (parts.size() < 2) {
            return TextUtils.join("", parts);
        }
        int last = parts.size() - 1;
        return TextUtils.join(", ", parts.subList(0, last)) + " and " + parts.get(last);
    }

    private static void addPart(List<String> parts, int count, String noun) {
        if (count > 0) {
            parts.add(String.format(Locale.ENGLISH, "%,d %s%s", count, noun, (count == 1) ? "" : "s"));
        }
    }

}
