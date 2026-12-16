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
import java.nio.file.Files;

import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public final class StaleFilesTest {

    private static final long NOW = 1_800_000_000_000L;

    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    private static final long OLD = NOW - 10 * DAY_MS;

    private static final long FRESH = NOW - DAY_MS;

    private static final long CUTOFF = NOW - 7 * DAY_MS;

    @Rule
    public TemporaryFolder temporary = new TemporaryFolder();

    @Test
    public void deleteOldFilesInEachNamedFolder() throws IOException {
        File cache = this.temporary.newFolder("cache");
        File image = file(cache, "image_cache/standard/a.0", OLD);
        File coil = file(cache, "coil3_disk_cache/b.1", OLD);
        File mermaid = file(cache, "mermaid_cache/2.10.1_c.png", OLD);

        int deleted = StaleFiles.delete(cache, CUTOFF);

        Assert.assertEquals(3, deleted);
        Assert.assertFalse(image.exists());
        Assert.assertFalse(coil.exists());
        Assert.assertFalse(mermaid.exists());
    }

    @Test
    public void keepFilesYoungerThanTheCutoff() throws IOException {
        File cache = this.temporary.newFolder("cache");
        File fresh = file(cache, "image_cache/standard/a.0", FRESH);

        Assert.assertEquals(0, StaleFiles.delete(cache, CUTOFF));
        Assert.assertTrue(fresh.exists());
    }

    @Test
    public void keepJournalFilesAtEveryDepth() throws IOException {
        File cache = this.temporary.newFolder("cache");
        File root = file(cache, "image_cache/journal", OLD);
        File nested = file(cache, "image_cache/standard/journal.tmp", OLD);
        File backup = file(cache, "coil3_disk_cache/journal.bkp", OLD);

        Assert.assertEquals(0, StaleFiles.delete(cache, CUTOFF));
        Assert.assertTrue(root.exists());
        Assert.assertTrue(nested.exists());
        Assert.assertTrue(backup.exists());
    }

    @Test
    public void deleteEntryFilesNamedLikeJournals() throws IOException {
        File cache = this.temporary.newFolder("cache");
        File entry = file(cache, "image_cache/journal.png", OLD);

        int deleted = StaleFiles.delete(cache, CUTOFF);

        Assert.assertEquals(1, deleted);
        Assert.assertFalse(entry.exists());
    }

    @Test
    public void leaveOtherCacheFoldersAlone() throws IOException {
        File cache = this.temporary.newFolder("cache");
        File images = file(cache, "images/share.png", OLD);
        File captured = file(cache, "captured/photo.jpg", OLD);
        File loose = file(cache, "loose.bin", OLD);

        Assert.assertEquals(0, StaleFiles.delete(cache, CUTOFF));
        Assert.assertTrue(images.exists());
        Assert.assertTrue(captured.exists());
        Assert.assertTrue(loose.exists());
    }

    @Test
    public void doNotFollowASymbolicLinkOutOfTheCache() throws IOException {
        File cache = this.temporary.newFolder("cache");
        File outside = this.temporary.newFolder("outside");
        File victim = file(outside, "keep.txt", OLD);
        new File(cache, "image_cache").mkdirs();
        Files.createSymbolicLink(new File(cache, "image_cache/link").toPath(), outside.toPath());

        Assert.assertEquals(0, StaleFiles.delete(cache, CUTOFF));
        Assert.assertTrue(victim.exists());
    }

    @Test
    public void doNotFollowANamedFolderThatIsALink() throws IOException {
        File cache = this.temporary.newFolder("cache");
        File outside = this.temporary.newFolder("outside");
        File victim = file(outside, "keep.txt", OLD);
        Files.createSymbolicLink(new File(cache, "mermaid_cache").toPath(), outside.toPath());

        Assert.assertEquals(0, StaleFiles.delete(cache, CUTOFF));
        Assert.assertTrue(victim.exists());
    }

    @Test
    public void ignoreAMissingFolder() throws IOException {
        File cache = this.temporary.newFolder("cache");

        Assert.assertEquals(0, StaleFiles.delete(cache, CUTOFF));
    }

    private static File file(File root, String path, long modified) throws IOException {
        File file = new File(root, path);
        Assert.assertTrue(file.getParentFile().isDirectory() || file.getParentFile().mkdirs());
        Assert.assertTrue(file.createNewFile());
        Assert.assertTrue(file.setLastModified(modified));
        return file;
    }

}
