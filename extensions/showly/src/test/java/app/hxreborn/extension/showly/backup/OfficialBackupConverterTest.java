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
import java.io.InterruptedIOException;
import java.util.Collections;
import java.util.List;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class OfficialBackupConverterTest {

    private static final long NOW = 1700000000000L;

    private static final String SHOWS = "{\"cH\":[" + title(1, "Dark") + "],\"cW\":[" + title(2, "Lost") + ","
            + title(1, "Dark") + "],\"cHid\":[" + title(3, "Gone") + "],\"pEp\":["
            + "{\"id\":111,\"sId\":1,\"stmId\":1,\"eN\":1,\"sN\":1,\"a\":\"2025-01-02T03:04:05Z\"},"
            + "{\"id\":999,\"sId\":1,\"stmId\":1,\"eN\":2,\"sN\":1}],\"pSe\":[],\"pP\":[1],\"pOH\":[1],"
            + "\"rS\":[{\"id\":1,\"tmId\":1,\"r\":9,\"rA\":\"2025-01-02T03:04:05Z\"}],\"rSe\":[],"
            + "\"rEp\":[{\"id\":111,\"sId\":1,\"stmId\":1,\"sN\":1,\"eN\":1,\"r\":7,"
            + "\"rA\":\"2025-01-02T03:04:05Z\"}]}";

    private static final String MOVIES = "{\"cH\":[" + title(11, "Heat") + "],\"cW\":[],\"cHid\":[],\"pP\":[11],"
            + "\"rM\":[{\"id\":11,\"tmId\":1,\"r\":8,\"rA\":\"2025-01-02T03:04:05Z\"}]}";

    private static final String LISTS = "{\"l\":[{\"id\":5,\"sId\":\"best\",\"n\":\"Best\",\"p\":\"private\","
            + "\"ic\":2,\"c\":\"2025-01-02T03:04:05Z\",\"u\":\"2025-01-02T03:04:05Z\",\"it\":[" + item(11, "movie")
            + "," + item(4, "show") + "]}]}";

    private Context context;

    @Before
    public void setUp() throws IOException {
        this.context = RuntimeEnvironment.getApplication();
        SampleLibrary.createFilled(this.context);
    }

    @After
    public void tearDown() {
        SampleLibrary.delete(this.context);
    }

    private static String title(long id, String name) {
        return "{\"id\":" + id + ",\"tmId\":1,\"t\":\"" + name
                + "\",\"a\":\"2025-01-02T03:04:05Z\",\"u\":\"2025-01-03T03:04:05Z\"}";
    }

    private static String item(long id, String type) {
        return "{\"id\":1,\"lId\":5,\"tId\":" + id + ",\"tmId\":1,\"t\":\"" + type + "\",\"r\":1,"
                + "\"l\":\"2025-01-02T03:04:05Z\",\"c\":\"2025-01-02T03:04:05Z\",\"u\":\"2025-01-02T03:04:05Z\"}";
    }

    private static OfficialBackup backup() throws IOException {
        return SampleLibrary
            .parse("{\"version\":2,\"platform\":\"android\",\"createdAt\":\"2025-01-02T03:04:05Z\",\"shows\":" + SHOWS
                    + ",\"movies\":" + MOVIES + ",\"lists\":" + LISTS + "}").official;
    }

    private static ConvertedBackup convert(TitleSource titles) throws IOException, JSONException {
        return new OfficialBackupConverter(backup(), titles, (position, total) -> {
        }, NOW).convert();
    }

    private List<String> rows(String table, String condition) {
        return SampleLibrary.rows(this.context, Collections.singletonList(table), condition).get(table);
    }

    @Test
    public void convertedBackupReplacesTheLibrary() throws IOException, JSONException {
        ConvertedBackup converted = convert(new FakeTitles());

        new LibraryStore(this.context).restore(converted.library, ImportMode.REPLACE);

        Assert.assertTrue(converted.isComplete());
        Assert.assertEquals(1, rows("shows_my_shows", " WHERE id_trakt = 1 AND created_at = 1735787045000"
                + " AND updated_at = 1735787045000 AND last_watched_at = 1735873445000")
            .size());
        Assert.assertEquals(1, rows("shows_my_shows", "").size());
        Assert.assertEquals(1, rows("shows_see_later", "").size());
        Assert.assertEquals(1, rows("shows_archive", " WHERE id_trakt = 3").size());
        Assert.assertEquals(1, rows("movies_my_movies", " WHERE id_trakt = 11").size());
        Assert.assertEquals(0, rows("movies_see_later", "").size());
        Assert.assertEquals(3, rows("ratings", "").size());
        Assert.assertEquals(1, rows("custom_lists", " WHERE id = 5 AND item_count = 2").size());
        Assert.assertEquals(2, rows("custom_list_item", " WHERE id_list = 5").size());
    }

    @Test
    public void watchedEpisodesKeepTheirDates() throws IOException, JSONException {
        new LibraryStore(this.context).restore(convert(new FakeTitles()).library, ImportMode.REPLACE);

        Assert.assertEquals(3, rows("episodes", "").size());
        Assert.assertEquals(1,
                rows("episodes", " WHERE id_trakt = 111 AND is_watched = 1 AND last_watched_at = 1735787045000")
                    .size());
        Assert.assertEquals(1,
                rows("episodes", " WHERE id_trakt = 112 AND is_watched = 1 AND last_watched_at IS NULL").size());
        Assert.assertEquals(1, rows("episodes", " WHERE id_trakt = 121 AND is_watched = 0").size());
        Assert.assertEquals(1, rows("seasons", " WHERE season_number = 1 AND is_watched = 1").size());
        Assert.assertEquals(1, rows("seasons", " WHERE season_number = 2 AND is_watched = 0").size());
    }

    @Test
    public void pinnedAndOnHoldTitlesAreConverted() throws IOException, JSONException {
        LibraryBackup library = convert(new FakeTitles()).library;

        Assert.assertEquals(Collections.singletonMap("1", 1L), library.preferences().get("PREFERENCES_WATCHLIST"));
        Assert.assertEquals(Collections.singletonMap("1", 1L),
                library.preferences().get("PREFERENCES_PROGRESS_SHOWS_ON_HOLD"));
        Assert.assertEquals(Collections.singletonMap("11", 11L),
                library.preferences().get("PREFERENCES_PROGRESS_MOVIES"));
    }

    @Test
    public void titlesMissingOnTraktAreReported() throws IOException, JSONException {
        ConvertedBackup converted = convert(new FakeTitles() {
            @Override
            public JSONObject show(long id) throws JSONException {
                return (id == 3) ? null : super.show(id);
            }
        });

        new LibraryStore(this.context).restore(converted.library, ImportMode.REPLACE);

        Assert.assertFalse(converted.isComplete());
        Assert.assertEquals(Collections.singletonList("Gone"), converted.missingTitles);
        Assert.assertEquals(0, rows("shows_archive", "").size());
    }

    @Test
    public void episodesMissingOnTraktAreCounted() throws IOException, JSONException {
        ConvertedBackup converted = convert(new FakeTitles() {
            @Override
            public JSONArray seasons(long showId) {
                return null;
            }
        });

        Assert.assertEquals(2, converted.missingEpisodes);
    }

    @Test
    public void networkFailureStopsTheConversion() {
        Assert.assertThrows(IOException.class, () -> convert(new FakeTitles() {
            @Override
            public JSONObject movie(long id) throws IOException {
                throw new IOException("No connection");
            }
        }));
    }

    @Test
    public void cancellationStopsBeforeTheNextTitle() {
        Assert.assertThrows(InterruptedIOException.class,
                () -> new OfficialBackupConverter(backup(), new FakeTitles(), (position, total) -> {
                    if (position == 2) {
                        throw new InterruptedIOException("cancelled");
                    }
                }, NOW).convert());
    }

    @Test
    public void progressCoversEveryTitleOnce() throws IOException, JSONException {
        StringBuilder steps = new StringBuilder();
        new OfficialBackupConverter(backup(), new FakeTitles(),
                (position, total) -> steps.append(position).append('/').append(total).append(' '), NOW)
            .convert();

        Assert.assertEquals("1/5 2/5 3/5 4/5 5/5 ", steps.toString());
    }

}
