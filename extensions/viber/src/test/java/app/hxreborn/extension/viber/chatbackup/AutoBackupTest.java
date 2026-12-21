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
package app.hxreborn.extension.viber.chatbackup;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import org.junit.Assert;
import org.junit.Test;

public final class AutoBackupTest {

    private static final long HOUR_MS = 3_600_000L;

    private static final long NOW = 1_800_000_000_000L;

    private static final String OLDEST = "viber-chats-2026-12-01-0900.zip";

    private static final String MIDDLE = "viber-chats-2026-12-10-1830.zip";

    private static final String NEWEST = "viber-chats-2026-12-20-0001.zip";

    @Test
    public void staysIdleWhileIntervalIsOff() {
        Assert.assertFalse(AutoBackupPolicy.isDue(NOW, 0L, 0));
    }

    @Test
    public void runsFirstBackupAsSoonAsFolderAndIntervalAreSet() {
        Assert.assertTrue(AutoBackupPolicy.isDue(NOW, 0L, 24));
    }

    @Test
    public void waitsUntilIntervalPasses() {
        Assert.assertFalse(AutoBackupPolicy.isDue(NOW, NOW - 6 * HOUR_MS + 1, 6));
    }

    @Test
    public void runsExactlyAtTheIntervalBoundary() {
        Assert.assertTrue(AutoBackupPolicy.isDue(NOW, NOW - 6 * HOUR_MS, 6));
    }

    @Test
    public void runsAfterTheClockMovedBackwards() {
        Assert.assertTrue(AutoBackupPolicy.isDue(NOW, NOW + HOUR_MS, 1));
    }

    @Test
    public void matchesScheduledNamesOnly() {
        Assert.assertTrue(AutoBackupPolicy.isScheduledName(OLDEST));
        Assert.assertFalse(AutoBackupPolicy.isScheduledName("viber-chats-2026-12-01.zip"));
        Assert.assertFalse(AutoBackupPolicy.isScheduledName("viber-chats-2026-12-01-0900 (1).zip"));
        Assert.assertFalse(AutoBackupPolicy.isScheduledName("holiday-2026-12-01-0900.zip"));
        Assert.assertFalse(AutoBackupPolicy.isScheduledName(null));
    }

    @Test
    public void generatesNamesTheScheduledPatternAccepts() {
        SimpleDateFormat format = new SimpleDateFormat(AutoBackupPolicy.FILE_NAME_FORMAT, Locale.ROOT);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));

        String name = format.format(new Date(NOW));

        Assert.assertEquals("viber-chats-2027-01-15-0800.zip", name);
        Assert.assertTrue(AutoBackupPolicy.isScheduledName(name));
    }

    @Test
    public void deletesOldestBackupsBeyondTheMaximum() {
        List<String> names = Arrays.asList(NEWEST, OLDEST, MIDDLE);

        List<String> expired = AutoBackupPolicy.expired(names, 2, NEWEST);

        Assert.assertEquals(Collections.singletonList(OLDEST), expired);
    }

    @Test
    public void deletesNothingWhileUnderTheMaximum() {
        List<String> names = Arrays.asList(OLDEST, MIDDLE, NEWEST);

        Assert.assertTrue(AutoBackupPolicy.expired(names, 3, NEWEST).isEmpty());
    }

    @Test
    public void deletesNothingWhenUnlimited() {
        List<String> names = Arrays.asList(OLDEST, MIDDLE, NEWEST);

        Assert.assertTrue(AutoBackupPolicy.expired(names, BackupKeep.UNLIMITED, NEWEST).isEmpty());
    }

    @Test
    public void ordersExpiredNamesOldestFirst() {
        List<String> names = Arrays.asList(MIDDLE, NEWEST, OLDEST);

        List<String> expired = AutoBackupPolicy.expired(names, 1, NEWEST);

        Assert.assertEquals(Arrays.asList(OLDEST, MIDDLE), expired);
    }

    @Test
    public void keepsTheNewBackupEvenWhenItSortsFirst() {
        List<String> names = Arrays.asList(OLDEST, MIDDLE, NEWEST);

        List<String> expired = AutoBackupPolicy.expired(names, 1, OLDEST);

        Assert.assertEquals(Arrays.asList(MIDDLE, NEWEST), expired);
    }

    @Test
    public void ignoresFilesThatAreNotScheduledBackups() {
        List<String> names = Arrays.asList("notes.txt", "viber-chats-2026-12-01.zip", OLDEST, NEWEST);

        List<String> expired = AutoBackupPolicy.expired(names, 1, NEWEST);

        Assert.assertEquals(Collections.singletonList(OLDEST), expired);
    }

    @Test
    public void usageCountsOnlyScheduledBackupsAndNamesNewestSize() {
        Map<String, Long> sizes = new LinkedHashMap<>();
        sizes.put(OLDEST, 1_000L);
        sizes.put(NEWEST, 3_000L);
        sizes.put(MIDDLE, 2_000L);
        sizes.put("holiday-photos.zip", 90_000L);

        BackupFolderUsage usage = AutoBackupPolicy.usage(sizes);

        Assert.assertEquals(3, usage.count());
        Assert.assertEquals(6_000L, usage.totalBytes());
        Assert.assertEquals(3_000L, usage.newestBytes());
    }

    @Test
    public void usageOfEmptyFolderIsZero() {
        BackupFolderUsage usage = AutoBackupPolicy.usage(Collections.<String, Long>emptyMap());

        Assert.assertEquals(0, usage.count());
        Assert.assertEquals(0L, usage.totalBytes());
        Assert.assertEquals(0L, usage.newestBytes());
    }

}
