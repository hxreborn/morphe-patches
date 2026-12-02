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
public final class CheckCacheTest {

    private static final String KEY = "dev";

    private final SharedPreferences preferences = RuntimeEnvironment.getApplication()
        .getSharedPreferences("check-cache-test", Context.MODE_PRIVATE);

    private final CheckCache cache = new CheckCache(this.preferences);

    @Test
    public void roundTripKeepsTheScopeAndDecodesAnAbsentScopeToNull() {
        List<ChangeEntry> changes = Arrays.asList(new ChangeEntry(ChangeType.FIX, "Menu", "Fade", null),
                new ChangeEntry(ChangeType.BUMP, null, "Pepper 8.23.01", null));

        this.cache.writeSuccess(KEY, "\"etag\"", new CheckResult(UpdateStatus.AVAILABLE, "1.2.0", changes, true), 1L,
                1L);
        CachedCheck read = this.cache.read(KEY);

        Assert.assertEquals(changes, read.result.changes);
        Assert.assertEquals("Menu", read.result.changes.get(0).scope);
        Assert.assertNull(read.result.changes.get(1).scope);
        Assert.assertEquals("\"etag\"", read.etag);
    }

    @Test
    public void changesStoredUnderTheOldKeyAreIgnored() {
        this.preferences.edit()
            .putString("key", KEY)
            .putString("etag", "\"old\"")
            .putString("status", "AVAILABLE")
            .putString("live", "1.2.0")
            .putString("changes", "[{\"k\":\"FIX\",\"t\":\"Menu: fade\"}]")
            .commit();

        Assert.assertNull(this.cache.read(KEY).result);
    }

    @Test
    public void writingSuccessRemovesTheOldChangesKey() {
        this.preferences.edit().putString("changes", "[]").commit();

        this.cache.writeSuccess(KEY, null,
                new CheckResult(UpdateStatus.UP_TO_DATE, "1.2.0", Collections.<ChangeEntry>emptyList(), true), 1L, 1L);

        Assert.assertFalse(this.preferences.contains("changes"));
    }

}
