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

enum LibraryTable {

    SHOWS("shows"), MOVIES("movies"), CUSTOM_IMAGES("custom_images"), SEASONS("seasons"), EPISODES("episodes"),
    MY_SHOWS("shows_my_shows"), WATCHLIST_SHOWS("shows_see_later"), HIDDEN_SHOWS("shows_archive"),
    MY_MOVIES("movies_my_movies"), WATCHLIST_MOVIES("movies_see_later"), HIDDEN_MOVIES("movies_archive"),
    RATINGS("ratings"), CUSTOM_LISTS("custom_lists"), CUSTOM_LIST_ITEMS("custom_list_item"), SETTINGS("settings"),
    SHOWS_SYNC_LOG("sync_episodes_log"), MOVIES_SYNC_LOG("sync_movies_log");

    private final String sqlName;

    LibraryTable(String sqlName) {
        this.sqlName = sqlName;
    }

    static LibraryTable named(String sqlName) {
        for (LibraryTable table : values()) {
            if (table.sqlName.equals(sqlName)) {
                return table;
            }
        }
        return null;
    }

    String sqlName() {
        return this.sqlName;
    }

}
