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
package app.hxreborn.extension.redreader.filter;

import java.util.regex.Pattern;

public enum FilterField {

    TITLE("titles"), SUBREDDIT("subreddits"), FLAIR("flairs"), AUTHOR("authors"), DOMAIN("domains");

    private static final String SUBREDDIT_PREFIX = "^/?r/";

    private static final String USER_PREFIX = "^/?u/";

    private final String key;

    FilterField(String key) {
        this.key = key;
    }

    public String key() {
        return this.key;
    }

    String literalExpression(String literal) {
        switch (this) {
            case SUBREDDIT:
                return "^" + Pattern.quote(literal.replaceFirst("(?i)" + SUBREDDIT_PREFIX, "")) + "$";
            case AUTHOR:
                return "^" + Pattern.quote(literal.replaceFirst("(?i)" + USER_PREFIX, "")) + "$";
            case DOMAIN:
                return "(^|\\.)" + Pattern.quote(literal) + "$";
            default:
                return Pattern.quote(literal);
        }
    }

}
