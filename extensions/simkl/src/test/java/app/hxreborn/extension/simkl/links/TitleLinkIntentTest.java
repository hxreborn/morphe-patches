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

import android.content.Intent;
import android.net.Uri;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class TitleLinkIntentTest {

    private static final String IMDB_MOVIE = "https://www.imdb.com/title/tt0468569/";

    private static final String IMDB_MOBILE = "http://m.imdb.com/title/tt0903747/";

    private static final String TMDB_MOVIE = "https://www.themoviedb.org/movie/155-the-dark-knight";

    private static final String TMDB_SHOW = "https://themoviedb.org/tv/1396-breaking-bad";

    private static Intent view(String url) {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(url));
    }

    private static void assertSharedAs(String url) {
        Intent result = TitleLinkIntent.asSharedText(view(url));

        Assert.assertEquals(Intent.ACTION_SEND, result.getAction());
        Assert.assertEquals("text/plain", result.getType());
        Assert.assertEquals(url, result.getStringExtra(Intent.EXTRA_TEXT));
    }

    @Test
    public void imdbTitleLinkBecomesSharedText() {
        assertSharedAs(IMDB_MOVIE);
    }

    @Test
    public void mobileImdbLinkBecomesSharedText() {
        assertSharedAs(IMDB_MOBILE);
    }

    @Test
    public void tmdbMovieLinkBecomesSharedText() {
        assertSharedAs(TMDB_MOVIE);
    }

    @Test
    public void tmdbShowLinkBecomesSharedText() {
        assertSharedAs(TMDB_SHOW);
    }

    @Test
    public void imdbPathOutsideTitlesIsKept() {
        Intent intent = view("https://www.imdb.com/name/nm0000199/");

        Assert.assertSame(intent, TitleLinkIntent.asSharedText(intent));
    }

    @Test
    public void otherHostIsKept() {
        Intent intent = view("https://example.com/title/tt0468569/");

        Assert.assertSame(intent, TitleLinkIntent.asSharedText(intent));
    }

    @Test
    public void appSchemeLinkIsKept() {
        Intent intent = view("simkllists://title/tt0468569");

        Assert.assertSame(intent, TitleLinkIntent.asSharedText(intent));
    }

    @Test
    public void sharedTextIsKept() {
        Intent intent = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, IMDB_MOVIE);

        Assert.assertSame(intent, TitleLinkIntent.asSharedText(intent));
    }

}
