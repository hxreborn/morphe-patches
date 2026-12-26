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
package app.hxreborn.extension.shared.patchesmenu;

import java.util.ArrayList;
import java.util.List;

final class SettingsSearch {

    private SettingsSearch() {
    }

    static List<SearchMatch> find(String query, List<SearchEntry> entries) {
        List<String> words = new SearchText(query).words();
        List<SearchMatch> matches = new ArrayList<>();
        if (words.isEmpty()) {
            return matches;
        }
        for (MatchPrecision precision : MatchPrecision.values()) {
            matches = matchesByText(words, precision, entries);
            if (matches.isEmpty() && precision != MatchPrecision.INSIDE) {
                matches = matchesByGroup(words, precision, entries);
            }
            if (!matches.isEmpty()) {
                return matches;
            }
        }
        return matches;
    }

    static boolean isBlank(String query) {
        return new SearchText(query).words().isEmpty();
    }

    private static List<SearchMatch> matchesByText(List<String> words, MatchPrecision precision,
            List<SearchEntry> entries) {
        List<SearchMatch> matches = new ArrayList<>();
        for (SearchEntry entry : entries) {
            SearchMatch match = entry.match(words, precision);
            if (match != null) {
                matches.add(match);
            } else if (entry.isInGroupNamed(words)) {
                matches.add(SearchMatch.ofGroup(entry));
            }
        }
        return matches;
    }

    private static List<SearchMatch> matchesByGroup(List<String> words, MatchPrecision precision,
            List<SearchEntry> entries) {
        List<SearchMatch> matches = new ArrayList<>();
        for (SearchEntry entry : entries) {
            if (entry.isInGroupMatching(words, precision)) {
                matches.add(SearchMatch.ofGroup(entry));
            }
        }
        return matches;
    }

}
