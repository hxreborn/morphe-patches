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
package app.hxreborn.extension.simkl.links;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import android.content.Intent;
import android.net.Uri;

@SuppressWarnings("unused")
public final class TitleLinkIntent {

    private static final Set<String> WEB_SCHEMES = Collections
        .unmodifiableSet(new HashSet<>(Arrays.asList("http", "https")));

    private static final Set<String> IMDB_HOSTS = Collections
        .unmodifiableSet(new HashSet<>(Arrays.asList("imdb.com", "www.imdb.com", "m.imdb.com")));

    private static final Set<String> TMDB_HOSTS = Collections
        .unmodifiableSet(new HashSet<>(Arrays.asList("themoviedb.org", "www.themoviedb.org")));

    private static final String IMDB_TITLE_PREFIX = "/title/";

    private static final String TMDB_MOVIE_PREFIX = "/movie";

    private static final String TMDB_TV_PREFIX = "/tv";

    private TitleLinkIntent() {

    }

    public static Intent asSharedText(Intent intent) {
        if (!Intent.ACTION_VIEW.equals(intent.getAction())) {
            return intent;
        }
        Uri link = intent.getData();
        if (!isTitleLink(link)) {
            return intent;
        }
        return new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, link.toString());
    }

    private static boolean isTitleLink(Uri link) {
        if (link == null || !WEB_SCHEMES.contains(link.getScheme())) {
            return false;
        }
        String host = link.getHost();
        String path = link.getPath();
        if (host == null || path == null) {
            return false;
        }
        if (IMDB_HOSTS.contains(host)) {
            return path.startsWith(IMDB_TITLE_PREFIX);
        }
        return TMDB_HOSTS.contains(host) && (path.startsWith(TMDB_MOVIE_PREFIX) || path.startsWith(TMDB_TV_PREFIX));
    }

}
