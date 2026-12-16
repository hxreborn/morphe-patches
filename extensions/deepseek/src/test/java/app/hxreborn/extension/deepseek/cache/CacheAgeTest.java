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

import org.junit.Assert;
import org.junit.Test;

public final class CacheAgeTest {

    private static final long NOW = 1_800_000_000_000L;

    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    @Test
    public void offersOffThreeSevenAndThirtyDays() {
        Assert.assertEquals(java.util.Arrays.asList(0, 3, 7, 30), CacheAge.CHOICES);
    }

    @Test
    public void keepASavedChoice() {
        Assert.assertEquals(30, CacheAge.normalize(30));
        Assert.assertEquals(CacheAge.OFF, CacheAge.normalize(CacheAge.OFF));
    }

    @Test
    public void fallBackToSevenDaysForAnUnknownValue() {
        Assert.assertEquals(CacheAge.DEFAULT_DAYS, CacheAge.normalize(5));
        Assert.assertEquals(CacheAge.DEFAULT_DAYS, CacheAge.normalize(-1));
    }

    @Test
    public void runWhenNothingRanBefore() {
        Assert.assertTrue(CacheAge.due(NOW, 0));
    }

    @Test
    public void skipTheCleanupInsideTheInterval() {
        Assert.assertFalse(CacheAge.due(NOW, NOW - DAY_MS + 1));
    }

    @Test
    public void runOnceTheIntervalPassed() {
        Assert.assertTrue(CacheAge.due(NOW, NOW - DAY_MS));
    }

    @Test
    public void runWhenTheStampIsInTheFuture() {
        Assert.assertTrue(CacheAge.due(NOW, NOW + 1));
    }

    @Test
    public void cutoffIsDaysBeforeNow() {
        Assert.assertEquals(NOW - 3 * DAY_MS, CacheAge.cutoff(NOW, 3));
    }

    @Test
    public void expireOnlyFilesOlderThanTheCutoff() {
        long cutoff = CacheAge.cutoff(NOW, 7);

        Assert.assertTrue(CacheAge.expired(cutoff - 1, cutoff));
        Assert.assertFalse(CacheAge.expired(cutoff, cutoff));
        Assert.assertFalse(CacheAge.expired(NOW, cutoff));
    }

    @Test
    public void keepFilesWithAnUnknownModifiedTime() {
        Assert.assertFalse(CacheAge.expired(0, NOW));
    }

}
