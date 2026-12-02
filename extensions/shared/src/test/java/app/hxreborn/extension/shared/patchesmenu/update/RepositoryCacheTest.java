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
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 28, 30 })
public final class RepositoryCacheTest {

    private static final String KEY = "dev|1.95.0-dev.10";

    private static final String OTHER_KEY = "dev|1.95.0-dev.11";

    private static final String ETAG = "\"etag\"";

    private static final String SHA = "0123456789abcdef0123456789abcdef01234567";

    private static final List<ChangeEntry> CHANGES = Arrays.asList(new ChangeEntry(ChangeType.FIX, "Menu", "Fade", SHA),
            new ChangeEntry(ChangeType.BUMP, null, "Pepper 8.23.01", null));

    private final SharedPreferences preferences = RuntimeEnvironment.getApplication()
        .getSharedPreferences("repository-cache-test", Context.MODE_PRIVATE);

    private final RepositoryCache cache = new RepositoryCache(this.preferences);

    @After
    public void tearDown() {
        this.preferences.edit().clear().commit();
    }

    @Test
    public void updateResultRoundTripKeepsScopesAndCommits() {
        CheckResult result = new CheckResult(UpdateStatus.AVAILABLE, "1.2.0", CHANGES, false);

        this.cache.writeSuccess(PublishedFile.BUNDLE, KEY, ETAG, CacheJson.encodeResult(result), 1L, 1L);
        CachedFile read = this.cache.read(PublishedFile.BUNDLE, KEY);

        Assert.assertEquals(result, CacheJson.decodeResult(read.payload));
        Assert.assertEquals(ETAG, read.etag);
        Assert.assertNull(CacheJson.decodeResult(read.payload).changes.get(1).scope);
    }

    @Test
    public void releasesRoundTripKeepsScopesAndCommits() {
        List<ChangelogRelease> releases = Collections
            .singletonList(new ChangelogRelease("1.2.0", "2026-01-01", false, CHANGES));

        this.cache.writeSuccess(PublishedFile.CHANGELOG, KEY, null, CacheJson.encodeReleases(releases), 1L, 1L);
        List<ChangelogRelease> read = CacheJson.decodeReleases(this.cache.read(PublishedFile.CHANGELOG, KEY).payload);

        Assert.assertEquals(CHANGES, read.get(0).changes);
        Assert.assertEquals(SHA, read.get(0).changes.get(0).sha);
        Assert.assertNull(read.get(0).changes.get(1).sha);
        Assert.assertNull(read.get(0).changes.get(1).scope);
    }

    @Test
    public void eachFileKeepsItsOwnEntry() {
        this.cache.writeSuccess(PublishedFile.BUNDLE, KEY, ETAG, "bundle", 1L, 1L);

        this.cache.writeSuccess(PublishedFile.CHANGELOG, KEY, null, "changelog", 2L, 2L);
        this.cache.writeFailure(PublishedFile.CHANGELOG, KEY, 1, 3L, CheckAttempts.NEVER_MS, 3L);

        CachedFile bundle = this.cache.read(PublishedFile.BUNDLE, KEY);
        Assert.assertEquals("bundle", bundle.payload);
        Assert.assertEquals(ETAG, bundle.etag);
        Assert.assertEquals(0, bundle.record.failures);
        CachedFile changelog = this.cache.read(PublishedFile.CHANGELOG, KEY);
        Assert.assertEquals("changelog", changelog.payload);
        Assert.assertEquals(1, changelog.record.failures);
    }

    @Test
    public void otherKeyReadsEmptyAndAFailureUnderItDropsTheOldEntry() {
        this.cache.writeSuccess(PublishedFile.CHANGELOG, KEY, ETAG, "changelog", 1L, 1L);

        Assert.assertNull(this.cache.read(PublishedFile.CHANGELOG, OTHER_KEY).payload);
        this.cache.writeFailure(PublishedFile.CHANGELOG, OTHER_KEY, 1, 2L, 3L, 2L);

        CachedFile read = this.cache.read(PublishedFile.CHANGELOG, OTHER_KEY);
        Assert.assertNull(read.payload);
        Assert.assertNull(read.etag);
        Assert.assertEquals(CheckAttempts.NEVER_MS, read.record.checkedWallMs);
        Assert.assertEquals(3L, read.serverBlockedUntilWallMs);
    }

    @Test
    public void failureIsStoredOverAKeyOfTheWrongType() {
        this.preferences.edit().putInt("changelog.key", 1).commit();

        Assert.assertTrue(this.cache.writeFailure(PublishedFile.CHANGELOG, KEY, 1, 2L, CheckAttempts.NEVER_MS, 2L));

        Assert.assertEquals(1, this.cache.read(PublishedFile.CHANGELOG, KEY).record.failures);
    }

    @Test
    public void successAfterAFailureClearsTheBackoff() {
        this.cache.writeFailure(PublishedFile.BUNDLE, KEY, 2, 5L, 5L, 1L);

        this.cache.writeSuccess(PublishedFile.BUNDLE, KEY, null, "bundle", 6L, 6L);

        CachedFile read = this.cache.read(PublishedFile.BUNDLE, KEY);
        Assert.assertEquals(0, read.record.failures);
        Assert.assertEquals(CheckAttempts.NEVER_MS, read.record.blockedUntilWallMs);
        Assert.assertEquals(CheckAttempts.NEVER_MS, read.serverBlockedUntilWallMs);
        Assert.assertNull(read.etag);
    }

    @Test
    public void writingRemovesKeysOfTheOldLayout() {
        this.preferences.edit()
            .putString("key", KEY)
            .putString("changes_v2", "[]")
            .putString("changelog_releases_v2", "[]")
            .commit();

        Assert.assertNull(this.cache.read(PublishedFile.BUNDLE, KEY).payload);
        this.cache.writeSuccess(PublishedFile.BUNDLE, KEY, null, "bundle", 1L, 1L);

        Assert.assertFalse(this.preferences.contains("key"));
        Assert.assertFalse(this.preferences.contains("changes_v2"));
        Assert.assertFalse(this.preferences.contains("changelog_releases_v2"));
    }

    @Test
    public void unreadablePayloadDecodesToNull() {
        Assert.assertNull(CacheJson.decodeResult("{\"status\":\"UNKNOWN\",\"changes\":[]}"));
        Assert.assertNull(CacheJson.decodeReleases("not json"));
    }

    @Test
    public void storedEntriesWithoutACommitDecodeWithANullCommit() {
        List<ChangelogRelease> read = CacheJson
            .decodeReleases("[{\"b\":\"1.2.0\",\"h\":[\"1.2.0\"],\"c\":[{\"k\":\"FIX\",\"t\":\"Menu: fade\"}]}]");

        Assert.assertEquals("Menu: fade", read.get(0).changes.get(0).text);
        Assert.assertNull(read.get(0).changes.get(0).scope);
        Assert.assertNull(read.get(0).changes.get(0).sha);
    }

}
