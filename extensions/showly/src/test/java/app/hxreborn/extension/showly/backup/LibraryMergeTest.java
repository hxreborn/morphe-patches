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
import java.util.Collections;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import android.content.Context;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class LibraryMergeTest {

    private Context context;

    private LibraryBackup backup;

    @Before
    public void setUp() throws IOException {
        this.context = RuntimeEnvironment.getApplication();
        SampleLibrary.createFilled(this.context);
        this.backup = SampleLibrary.parse(SampleLibrary.export(this.context)).library;
    }

    @After
    public void tearDown() {
        SampleLibrary.delete(this.context);
    }

    private void addAfter(String... changes) throws IOException {
        SampleLibrary.execute(this.context, changes);
        new LibraryStore(this.context).restore(this.backup, ImportMode.ADD);
    }

    private void assertRows(int expected, String table, String condition) {
        Assert.assertEquals(table + condition, expected,
                SampleLibrary.rows(this.context, Collections.singletonList(table), condition).get(table).size());
    }

    @Test
    public void titlesOfBothSidesAreKept() throws IOException {
        addAfter("DELETE FROM shows_my_shows", "INSERT INTO shows_my_shows VALUES (7, 5, 1, 1, 1)");
        assertRows(2, "shows_my_shows", "");
        assertRows(1, "shows_my_shows", " WHERE id = 7 AND id_trakt = 5");
        assertRows(1, "shows_my_shows", " WHERE id = 8 AND id_trakt = 1 AND created_at = 1600000000001");
    }

    @Test
    public void startedShowLeavesTheWatchlist() throws IOException {
        addAfter("DELETE FROM shows_my_shows", "INSERT INTO shows_see_later VALUES (9, 1, 1, 1)");
        assertRows(1, "shows_my_shows", " WHERE id_trakt = 1");
        assertRows(0, "shows_see_later", " WHERE id_trakt = 1");
    }

    @Test
    public void titleHiddenOnThisDeviceStaysHidden() throws IOException {
        addAfter("DELETE FROM shows_my_shows", "INSERT INTO shows_archive VALUES (9, 1, 1, 1)");
        assertRows(0, "shows_my_shows", "");
        assertRows(1, "shows_archive", " WHERE id_trakt = 1");
    }

    @Test
    public void watchedMovieIsNotMovedBackToTheWatchlist() throws IOException {
        addAfter("DELETE FROM movies_see_later", "INSERT INTO movies_my_movies VALUES (9, 12, 1, 1)");
        assertRows(0, "movies_see_later", "");
        assertRows(1, "movies_my_movies", " WHERE id_trakt = 12");
    }

    @Test
    public void watchedEpisodesAreCombined() throws IOException {
        addAfter("UPDATE episodes SET is_watched = 0, last_watched_at = NULL",
                "UPDATE episodes SET is_watched = 1, last_watched_at = 5 WHERE id_trakt = 1001",
                "UPDATE seasons SET is_watched = 0");
        assertRows(3, "episodes", " WHERE is_watched = 1");
        assertRows(1, "episodes", " WHERE id_trakt = 1000 AND last_watched_at = 1600000000123");
        assertRows(1, "episodes", " WHERE id_trakt = 1001 AND last_watched_at = 5");
        assertRows(2, "seasons", " WHERE is_watched = 1");
    }

    @Test
    public void episodeWatchedOnBothSidesKeepsTheDateOfThisDevice() throws IOException {
        addAfter("UPDATE episodes SET last_watched_at = 5 WHERE id_trakt = 1000");
        assertRows(1, "episodes", " WHERE id_trakt = 1000 AND last_watched_at = 5");
    }

    @Test
    public void episodesWithNewTraktIdsAreNotDuplicated() throws IOException {
        addAfter("DELETE FROM episodes", "DELETE FROM seasons",
                "INSERT INTO seasons VALUES (900, 1, 1, 'Season 1', '', NULL, 2, 2, 8.5, 0)",
                "INSERT INTO episodes VALUES (9000, 900, 1, 1, '', 1, 1, 1, NULL, '', 'Pilot', NULL, 0, 0, 50, 0, 0, NULL)");
        assertRows(2, "seasons", "");
        assertRows(1, "episodes", " WHERE id_trakt = 9000 AND is_watched = 1 AND last_watched_at = 1600000000123");
        assertRows(1, "episodes", " WHERE id_trakt = 1001 AND id_season = 900");
        assertRows(0, "episodes", " WHERE id_trakt = 1000");
    }

    @Test
    public void latestWatchDateIsKept() throws IOException {
        addAfter("UPDATE shows_my_shows SET last_watched_at = 5");
        assertRows(1, "shows_my_shows", " WHERE last_watched_at = 1600000000003");
        addAfter("UPDATE shows_my_shows SET last_watched_at = 1900000000000");
        assertRows(1, "shows_my_shows", " WHERE last_watched_at = 1900000000000");
    }

    @Test
    public void ratingOfThisDeviceIsKept() throws IOException {
        addAfter("UPDATE ratings SET rating = 3 WHERE id_trakt = 1", "DELETE FROM ratings WHERE id_trakt = 11");
        assertRows(1, "ratings", " WHERE id_trakt = 1 AND rating = 3");
        assertRows(1, "ratings", " WHERE id_trakt = 11 AND rating = 8");
    }

    @Test
    public void listWithTheSameNameIsExtended() throws IOException {
        addAfter("DELETE FROM custom_list_item", "DELETE FROM custom_lists",
                "INSERT INTO custom_lists VALUES (40, NULL, 'best', 'Best', NULL, 'private', 0, 1, 'rank', 'asc',"
                        + " 'rank', 'asc', 'show,movie', 2, 0, 0, 1, 2)",
                "INSERT INTO custom_list_item VALUES (1, 40, 12, 'movie', 5, 1, 1, 2), (2, 40, 11, 'movie', 6, 1, 1, 2)");
        assertRows(1, "custom_lists", " WHERE id = 40 AND item_count = 3");
        assertRows(1, "custom_lists", "");
        assertRows(3, "custom_list_item", " WHERE id_list = 40");
        assertRows(1, "custom_list_item", " WHERE id_trakt = 4 AND rank = 7");
    }

    @Test
    public void listWithAnotherNameIsAddedUnderANewId() throws IOException {
        addAfter("UPDATE custom_lists SET name = 'Other'");
        assertRows(1, "custom_lists", " WHERE id = 2 AND name = 'Other'");
        assertRows(1, "custom_lists", " WHERE id = 3 AND name = 'Best' AND item_count = 2");
        assertRows(2, "custom_list_item", " WHERE id_list = 3");
    }

    @Test
    public void addingTwiceIsTheSameAsAddingOnce() throws IOException {
        addAfter("UPDATE custom_lists SET name = 'Other'", "DELETE FROM shows_my_shows", "DELETE FROM seasons");
        String once = SampleLibrary.export(this.context);
        new LibraryStore(this.context).restore(SampleLibrary.parse(once).library, ImportMode.ADD);
        addAfter();
        Assert.assertEquals(once, SampleLibrary.export(this.context));
    }

}
