/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.readera.listsearch;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class RowFilter {

    private String query = "";

    private List<?> filtered;

    void setQuery(CharSequence text) {
        this.query = text.toString().trim().toLowerCase(Locale.ROOT);
    }

    boolean isActive() {
        return !this.query.isEmpty();
    }

    List<?> filter(List<?> rows) {
        if (!isActive()) {
            this.filtered = null;
            return rows;
        }
        List<Object> matches = new ArrayList<>();
        for (Object row : rows) {
            if (matches(ListSearch.searchTexts(row), this.query)) {
                matches.add(row);
            }
        }
        this.filtered = matches;
        return matches;
    }

    List<?> filteredRows(List<?> rows) {
        return (this.filtered != null) ? this.filtered : rows;
    }

    private static boolean containsIgnoringCase(String text, String query) {
        for (int start = 0; start + query.length() <= text.length(); start++) {
            if (text.regionMatches(true, start, query, 0, query.length())) {
                return true;
            }
        }
        return false;
    }

    int positionOf(List<?> rows, Object row) {
        return filter(rows).indexOf(row);
    }

    static boolean matches(String[] texts, String query) {
        for (String text : texts) {
            if (text != null && containsIgnoringCase(text, query)) {
                return true;
            }
        }
        return false;
    }

}
