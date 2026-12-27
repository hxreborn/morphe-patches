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
package app.hxreborn.extension.redreader.settings;

import app.hxreborn.extension.redreader.filter.FilterField;

enum FilterRow {

    TITLE(FilterField.TITLE, "hx_redreader_ic_title", "Title keywords", "Filters posts with matching title words",
            "Matches ignore case."),
    SUBREDDIT(FilterField.SUBREDDIT, "hx_redreader_ic_forum", "Subreddit filters",
            "Filters posts from matching subreddits", "Matches ignore case. Subreddit names match exactly."),
    FLAIR(FilterField.FLAIR, "hx_redreader_ic_label", "Post flair filters", "Filters posts with matching flair text",
            "Matches ignore case."),
    AUTHOR(FilterField.AUTHOR, "hx_redreader_ic_person", "Author filters", "Filters posts from matching usernames",
            "Matches ignore case. Usernames match exactly, with or without u/."),
    DOMAIN(FilterField.DOMAIN, "hx_redreader_ic_link", "Link domain filters",
            "Filters posts linking to matching domains", "Matches ignore case. A domain also matches its subdomains.");

    final FilterField field;

    final String iconName;

    final String title;

    final String description;

    final String note;

    FilterRow(FilterField field, String iconName, String title, String description, String note) {
        this.field = field;
        this.iconName = iconName;
        this.title = title;
        this.description = description;
        this.note = note;
    }

}
