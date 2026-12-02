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

package app.hxreborn.extension.shared.patchesmenu.update;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.content.Context;
import android.content.SharedPreferences;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public final class ChangelogHistoryCacheTest {

    private static final String KEY = "main";

    private static final String SHA = "0123456789abcdef0123456789abcdef01234567";

    private final SharedPreferences preferences = RuntimeEnvironment.getApplication()
        .getSharedPreferences("changelog-cache-test", Context.MODE_PRIVATE);

    private final ChangelogHistoryCache cache = new ChangelogHistoryCache(this.preferences);

    @Test
    public void roundTripKeepsTheCommitOfEachEntry() {
        List<ChangeEntry> changes = Arrays.asList(new ChangeEntry(ChangeType.FIX, "Menu", "Fade", SHA),
                new ChangeEntry(ChangeType.NEW, null, "Add", null));
        ChangelogRelease release = new ChangelogRelease("1.2.0", "2026-01-01", false, changes);

        this.cache.writeSuccess(KEY, null, Collections.singletonList(release), 1L, 1L);
        List<ChangelogRelease> read = this.cache.read(KEY).releases;

        Assert.assertEquals(changes, read.get(0).changes);
        Assert.assertEquals(SHA, read.get(0).changes.get(0).sha);
        Assert.assertNull(read.get(0).changes.get(1).sha);
    }

    @Test
    public void roundTripKeepsTheScopeAndDecodesAnAbsentScopeToNull() {
        List<ChangeEntry> changes = Arrays.asList(new ChangeEntry(ChangeType.FIX, "Menu", "Fade", null),
                new ChangeEntry(ChangeType.BUMP, null, "Pepper 8.23.01", null));
        ChangelogRelease release = new ChangelogRelease("1.2.0", "2026-01-01", false, changes);

        this.cache.writeSuccess(KEY, null, Collections.singletonList(release), 1L, 1L);
        List<ChangelogRelease> read = this.cache.read(KEY).releases;

        Assert.assertEquals("Menu", read.get(0).changes.get(0).scope);
        Assert.assertNull(read.get(0).changes.get(1).scope);
    }

    @Test
    public void releasesStoredUnderTheOldKeyAreIgnoredAndTheirEtagUnused() {
        this.preferences.edit()
            .putString("changelog_key", KEY)
            .putString("changelog_etag", "\"old\"")
            .putString("changelog_releases",
                    "[{\"b\":\"1.2.0\",\"h\":[\"1.2.0\"],\"c\":[{\"k\":\"FIX\",\"t\":\"Menu: fade\"}]}]")
            .commit();

        Assert.assertNull(this.cache.read(KEY).releases);
    }

    @Test
    public void writingSuccessRemovesTheOldReleasesKey() {
        this.preferences.edit().putString("changelog_releases", "[]").commit();

        this.cache.writeSuccess(KEY, null, Collections.<ChangelogRelease>emptyList(), 1L, 1L);

        Assert.assertFalse(this.preferences.contains("changelog_releases"));
    }

    @Test
    public void storedEntriesWithoutACommitDecodeWithANullCommit() {
        this.preferences.edit()
            .putString("changelog_key", KEY)
            .putString("changelog_releases_v2",
                    "[{\"b\":\"1.2.0\",\"h\":[\"1.2.0\"],\"c\":[{\"k\":\"FIX\",\"t\":\"Menu: fade\"}]}]")
            .commit();

        List<ChangelogRelease> read = this.cache.read(KEY).releases;

        Assert.assertEquals("Menu: fade", read.get(0).changes.get(0).text);
        Assert.assertNull(read.get(0).changes.get(0).scope);
        Assert.assertNull(read.get(0).changes.get(0).sha);
    }

}
