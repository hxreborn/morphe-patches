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

import java.util.EnumMap;
import java.util.Map;

import app.hxreborn.extension.redreader.PatchSettings;

@SuppressWarnings("unused")
public final class PostFilter {

    private PostFilter() {
    }

    public static boolean keepPost(Object post, boolean isNewPost) {
        return isNewPost && !PatchSettings.isFiltered(fields(post));
    }

    private static Map<FilterField, String> fields(Object post) {
        Map<FilterField, String> fields = new EnumMap<>(FilterField.class);
        fields.put(FilterField.TITLE, title(post));
        fields.put(FilterField.SUBREDDIT, subreddit(post));
        fields.put(FilterField.FLAIR, flair(post));
        fields.put(FilterField.AUTHOR, author(post));
        fields.put(FilterField.DOMAIN, domain(post));
        return fields;
    }

    private static String title(Object post) {
        return null;
    }

    private static String subreddit(Object post) {
        return null;
    }

    private static String flair(Object post) {
        return null;
    }

    private static String author(Object post) {
        return null;
    }

    private static String domain(Object post) {
        return null;
    }

}
