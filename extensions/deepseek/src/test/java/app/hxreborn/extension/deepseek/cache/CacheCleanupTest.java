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
package app.hxreborn.extension.deepseek.cache;

import java.io.File;
import java.io.IOException;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class CacheCleanupTest {

    private static final long NOW = 1_800_000_000_000L;

    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    @Rule
    public TemporaryFolder temporary = new TemporaryFolder();

    private SharedPreferences preferences;

    @Before
    public void initializePreferences() {
        Context context = RuntimeEnvironment.getApplication();
        PatchSettings.initialize(context);
        PatchSettings.resetToDefaults();
        this.preferences = context.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    @After
    public void resetPreferences() {
        PatchSettings.resetToDefaults();
    }

    @Test
    public void cleanSevenDaysByDefault() throws IOException {
        File cache = this.temporary.newFolder("cache");
        File old = file(cache, "image_cache/a.0", NOW - 8 * DAY_MS);
        File fresh = file(cache, "image_cache/b.0", NOW - 6 * DAY_MS);

        Assert.assertTrue(CacheCleanup.cleanIfDue(this.preferences, cache, NOW));

        Assert.assertFalse(old.exists());
        Assert.assertTrue(fresh.exists());
    }

    @Test
    public void deleteNothingWhenOff() throws IOException {
        PatchSettings.setInteger(PatchSettings.CACHE_CLEANUP_DAYS, CacheAge.OFF);
        File cache = this.temporary.newFolder("cache");
        File old = file(cache, "image_cache/a.0", NOW - 90 * DAY_MS);

        Assert.assertFalse(CacheCleanup.cleanIfDue(this.preferences, cache, NOW));

        Assert.assertTrue(old.exists());
    }

    @Test
    public void stampTheCleanupSoTheNextOneWaits() throws IOException {
        File cache = this.temporary.newFolder("cache");

        Assert.assertTrue(CacheCleanup.cleanIfDue(this.preferences, cache, NOW));

        Assert.assertEquals(NOW, this.preferences.getLong(PatchSettings.CACHE_LAST_CLEANUP, 0));
        Assert.assertFalse(CacheCleanup.cleanIfDue(this.preferences, cache, NOW + 1));
    }

    @Test
    public void keepOldFilesAfterShorteningTheAgeInsideTheInterval() throws IOException {
        PatchSettings.setInteger(PatchSettings.CACHE_CLEANUP_DAYS, 30);
        File cache = this.temporary.newFolder("cache");
        File old = file(cache, "image_cache/a.0", NOW - 5 * DAY_MS);
        Assert.assertTrue(CacheCleanup.cleanIfDue(this.preferences, cache, NOW));
        PatchSettings.setInteger(PatchSettings.CACHE_CLEANUP_DAYS, 3);

        Assert.assertFalse(CacheCleanup.cleanIfDue(this.preferences, cache, NOW + DAY_MS - 1));
        Assert.assertTrue(old.exists());

        Assert.assertTrue(CacheCleanup.cleanIfDue(this.preferences, cache, NOW + DAY_MS));
        Assert.assertFalse(old.exists());
    }

    @Test
    public void readSevenDaysUntilAChoiceIsSaved() {
        Assert.assertEquals(CacheAge.DEFAULT_DAYS, CacheAge.saved());

        Assert.assertTrue(CacheAge.save(30));

        Assert.assertEquals(30, CacheAge.saved());
    }

    @Test
    public void readSevenDaysAfterReset() {
        CacheAge.save(CacheAge.OFF);
        PatchSettings.resetToDefaults();

        Assert.assertEquals(CacheAge.DEFAULT_DAYS, CacheAge.saved());
    }

    private static File file(File root, String path, long modified) throws IOException {
        File file = new File(root, path);
        Assert.assertTrue(file.getParentFile().isDirectory() || file.getParentFile().mkdirs());
        Assert.assertTrue(file.createNewFile());
        Assert.assertTrue(file.setLastModified(modified));
        return file;
    }

}
