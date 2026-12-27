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
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import android.content.Context;
import android.content.SharedPreferences;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class LibraryStoreTest {

    private static final List<String> SETTINGS = Collections.singletonList("settings");

    private static final List<String> SHOWS = Collections.singletonList("shows");

    private static final List<String> PREFERENCE_FILES = Arrays.asList("PREFERENCES_MISC", "PREFERENCES_SPOILERS",
            "PREFERENCES_WATCHLIST", "PREFERENCES_PROGRESS_MOVIES", "PREFERENCES_PROGRESS_SHOWS_ON_HOLD",
            "PREFERENCES_NETWORK");

    private Context context;

    @Before
    public void setUp() throws IOException {
        this.context = RuntimeEnvironment.getApplication();
        SampleLibrary.createFilled(this.context);
        preferences("PREFERENCES_MISC").edit()
            .putString("KEY_LANGUAGE", "es")
            .putInt("KEY_THEME", 2)
            .putBoolean("LOCALE_INITIALISED", true)
            .putString("KEY_USER_ID", "first-install")
            .putFloat("RATIO", 1.5f)
            .putStringSet("GENRES", new HashSet<>(Arrays.asList("drama", "crime")))
            .commit();
        preferences("PREFERENCES_WATCHLIST").edit().putLong("1", 1L).commit();
        preferences("PREFERENCES_NETWORK").edit().putString("TRAKT_ACCESS_TOKEN", SampleLibrary.TRAKT_TOKEN).commit();
    }

    @After
    public void tearDown() {
        SampleLibrary.delete(this.context);
        for (String file : PREFERENCE_FILES) {
            preferences(file).edit().clear().commit();
        }
    }

    private SharedPreferences preferences(String file) {
        return this.context.getSharedPreferences(file, Context.MODE_PRIVATE);
    }

    private Map<String, List<String>> library() {
        return SampleLibrary.rows(this.context, SampleLibrary.LIBRARY_TABLES, "");
    }

    private void restore(String backup) throws IOException {
        new LibraryStore(this.context).restore(SampleLibrary.parse(backup).library, ImportMode.REPLACE);
    }

    @Test
    public void restoreIntoEmptyLibraryBringsBackEveryLibraryRow() throws IOException {
        SampleLibrary.execute(this.context, "DELETE FROM shows WHERE id_trakt = 5",
                "DELETE FROM movies WHERE id_trakt = 14");
        Map<String, List<String>> before = library();
        String backup = SampleLibrary.export(this.context);
        SampleLibrary.delete(this.context);
        SampleLibrary.createEmpty(this.context);

        restore(backup);

        Assert.assertEquals(before, library());
    }

    @Test
    public void restoreReplacesTitlesAddedAfterTheBackup() throws IOException {
        Map<String, List<String>> before = library();
        String backup = SampleLibrary.export(this.context);
        SampleLibrary.execute(this.context, "DELETE FROM shows_my_shows", "UPDATE episodes SET is_watched = 0",
                "INSERT INTO movies_my_movies VALUES (50, 14, 1, 1)", "UPDATE custom_lists SET name = 'Renamed'");

        restore(backup);

        Assert.assertEquals(before, library());
    }

    @Test
    public void restoreKeepsDeviceSettings() throws IOException {
        String backup = SampleLibrary.export(this.context);
        SampleLibrary.execute(this.context, "UPDATE settings SET my_shows_recent_amount = 6, quick_rate_enabled = 0,"
                + " trakt_sync_schedule = 'OFF', episodes_notifications_enabled = 0");

        restore(backup);

        Assert.assertEquals(1,
                SampleLibrary
                    .rows(this.context, SETTINGS,
                            " WHERE my_shows_recent_amount = 4 AND quick_rate_enabled = 1"
                                    + " AND trakt_sync_schedule = 'OFF' AND episodes_notifications_enabled = 0")
                    .get("settings")
                    .size());
    }

    @Test
    public void restoreBringsBackPreferencesWithTheirTypes() throws IOException {
        String backup = SampleLibrary.export(this.context);
        for (String file : PREFERENCE_FILES) {
            preferences(file).edit().clear().commit();
        }
        preferences("PREFERENCES_MISC").edit()
            .putString("KEY_USER_ID", "second-install")
            .putBoolean("LOCALE_INITIALISED", true)
            .commit();

        restore(backup);

        SharedPreferences settings = preferences("PREFERENCES_MISC");
        Assert.assertEquals("es", settings.getString("KEY_LANGUAGE", null));
        Assert.assertEquals(2, settings.getInt("KEY_THEME", 0));
        Assert.assertEquals(1.5f, settings.getFloat("RATIO", 0), 0);
        Assert.assertEquals(new HashSet<>(Arrays.asList("drama", "crime")), settings.getStringSet("GENRES", null));
        Assert.assertEquals("second-install", settings.getString("KEY_USER_ID", null));
        Assert.assertFalse(settings.contains("LOCALE_INITIALISED"));
        Assert.assertEquals(1L, preferences("PREFERENCES_WATCHLIST").getLong("1", 0));
    }

    @Test
    public void backupOmitsTraktSignInAndInstallId() throws IOException {
        String backup = SampleLibrary.export(this.context);

        Assert.assertFalse(backup.contains(SampleLibrary.TRAKT_TOKEN));
        Assert.assertFalse(backup.contains("viewer-name"));
        Assert.assertFalse(backup.contains("first-install"));
    }

    @Test
    public void backupOmitsTitlesThatAreOnlyCached() throws IOException {
        String backup = SampleLibrary.export(this.context);

        Assert.assertFalse(backup.contains("Only cached"));
        Assert.assertTrue(backup.contains("Listed show"));
    }

    @Test
    public void failedRestoreKeepsLibraryAndPreferences() throws IOException {
        Map<String, List<String>> before = library();
        String orphaned = SampleLibrary.export(this.context).replace("[7,1,1600000000001", "[7,999,1600000000001");
        preferences("PREFERENCES_MISC").edit().putString("KEY_LANGUAGE", "de").commit();

        Assert.assertThrows(RuntimeException.class, () -> restore(orphaned));

        Assert.assertEquals(before, library());
        Assert.assertEquals("de", preferences("PREFERENCES_MISC").getString("KEY_LANGUAGE", null));
        Assert.assertTrue(preferences("PREFERENCES_MISC").getBoolean("LOCALE_INITIALISED", false));
    }

    @Test
    public void backupWithAnUnknownColumnIsNotAccepted() throws IOException {
        String renamed = SampleLibrary.export(this.context).replace("\"last_watched_at\"", "\"last_seen_at\"");
        Assert.assertFalse(new LibraryStore(this.context).accepts(SampleLibrary.parse(renamed).library));
    }

    @Test
    public void columnsAddedAfterTheBackupGetTheirDefault() throws IOException {
        Map<String, List<String>> before = SampleLibrary.rows(this.context, SHOWS, " WHERE id_trakt < 5");
        String backup = SampleLibrary.export(this.context);
        SampleLibrary.execute(this.context, "ALTER TABLE shows_my_shows ADD COLUMN note TEXT NOT NULL DEFAULT 'none'",
                "ALTER TABLE shows_my_shows ADD COLUMN score REAL NOT NULL DEFAULT -1.5",
                "ALTER TABLE shows_my_shows ADD COLUMN extra INTEGER", "DELETE FROM shows_my_shows");
        Assert.assertTrue(new LibraryStore(this.context).accepts(SampleLibrary.parse(backup).library));
        restore(backup);
        Assert.assertEquals(before, SampleLibrary.rows(this.context, SHOWS, " WHERE id_trakt < 5"));
        Assert.assertEquals(1,
                SampleLibrary
                    .rows(this.context, Collections.singletonList("shows_my_shows"),
                            " WHERE note = 'none' AND score = -1.5 AND extra IS NULL AND id_trakt = 1")
                    .get("shows_my_shows")
                    .size());
    }

    @Test
    public void addingTheSameBackupChangesNothing() throws IOException {
        Map<String, List<String>> before = library();
        String backup = SampleLibrary.export(this.context);
        new LibraryStore(this.context).restore(SampleLibrary.parse(backup).library, ImportMode.ADD);
        Assert.assertEquals(before, library());
        Assert.assertEquals(backup, SampleLibrary.export(this.context));
    }

    @Test
    public void addingKeepsSettingsAndPendingTraktSync() throws IOException {
        String backup = SampleLibrary.export(this.context);
        SampleLibrary.execute(this.context, "UPDATE settings SET my_shows_recent_amount = 6",
                "INSERT INTO trakt_sync_queue VALUES (1, 1, NULL, 'show', 'add', 1, 1)");
        preferences("PREFERENCES_MISC").edit().putString("KEY_LANGUAGE", "de").commit();
        preferences("PREFERENCES_WATCHLIST").edit().clear().putLong("2", 2L).commit();
        new LibraryStore(this.context).restore(SampleLibrary.parse(backup).library, ImportMode.ADD);
        Assert.assertEquals("de", preferences("PREFERENCES_MISC").getString("KEY_LANGUAGE", null));
        Assert.assertEquals(new HashSet<>(Arrays.asList("1", "2")),
                preferences("PREFERENCES_WATCHLIST").getAll().keySet());
        List<String> kept = Arrays.asList("settings", "trakt_sync_queue");
        Assert.assertEquals(1,
                SampleLibrary.rows(this.context, SETTINGS, " WHERE my_shows_recent_amount = 6").get("settings").size());
        Assert.assertEquals(1, SampleLibrary.rows(this.context, kept, "").get("trakt_sync_queue").size());
    }

    @Test
    public void restoreClearsPendingTraktSync() throws IOException {
        String backup = SampleLibrary.export(this.context);
        SampleLibrary.execute(this.context, "INSERT INTO trakt_sync_queue VALUES (1, 1, NULL, 'show', 'add', 1, 1)");

        restore(backup);

        List<String> queue = Collections.singletonList("trakt_sync_queue");
        Assert.assertTrue(SampleLibrary.rows(this.context, queue, "").get("trakt_sync_queue").isEmpty());
    }

    @Test
    public void summaryCountsTheLibrary() throws IOException {
        BackupSummary summary = new LibraryStore(this.context).summary();

        Assert.assertEquals(3, summary.shows);
        Assert.assertEquals(3, summary.movies);
        Assert.assertEquals(1, summary.lists);
        Assert.assertEquals(2, summary.watchedEpisodes);
        Assert.assertEquals(3, summary.ratings);
        BackupSummary exported = SampleLibrary.parse(SampleLibrary.export(this.context)).official.summary();
        Assert.assertEquals(summary.describe(), exported.describe());
    }

}
