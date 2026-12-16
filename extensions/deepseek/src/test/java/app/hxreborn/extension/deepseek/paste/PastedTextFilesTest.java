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
package app.hxreborn.extension.deepseek.paste;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashSet;

import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public final class PastedTextFilesTest {

    private static final long NOW = 1_800_000_000_000L;

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void convertTextOfTenThousandCharactersOrMore() {
        Assert.assertFalse(PastedTextFiles.isLong(9999));
        Assert.assertTrue(PastedTextFiles.isLong(10000));
    }

    @Test
    public void nameTheFileWithTheTimestampAndTxtSuffix() {
        String name = PastedTextFiles.name(NOW);

        Assert.assertTrue(name.matches("pasted-text-\\d{8}-\\d{6}-\\d{3}\\.txt"));
    }

    @Test
    public void recognizeOnlyOwnFileNames() {
        Assert.assertTrue(PastedTextFiles.isOwn(PastedTextFiles.name(NOW)));
        Assert.assertFalse(PastedTextFiles.isOwn("photo.jpg"));
        Assert.assertFalse(PastedTextFiles.isOwn("pasted-text-1.png"));
    }

    @Test
    public void expireFilesOlderThanOneDay() {
        Assert.assertFalse(PastedTextFiles.isExpired(NOW - PastedTextFiles.MAX_AGE_MS, NOW));
        Assert.assertTrue(PastedTextFiles.isExpired(NOW - PastedTextFiles.MAX_AGE_MS - 1, NOW));
    }

    @Test
    public void writeTheTextAsUtf8() throws IOException {
        File directory = new File(folder.getRoot(), "images");

        File file = PastedTextFiles.write(directory, "café 中", NOW);

        Assert.assertEquals(directory, file.getParentFile());
        Assert.assertEquals("café 中", new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
    }

    @Test
    public void pruneOnlyExpiredOwnFiles() throws IOException {
        File directory = folder.newFolder("images");
        File expired = new File(directory, PastedTextFiles.name(NOW - 2 * PastedTextFiles.MAX_AGE_MS));
        File fresh = new File(directory, PastedTextFiles.name(NOW - 1000));
        File foreign = new File(directory, "old-photo.jpg");
        for (File file : Arrays.asList(expired, fresh, foreign)) {
            Assert.assertTrue(file.createNewFile());
        }
        Assert.assertTrue(expired.setLastModified(NOW - 2 * PastedTextFiles.MAX_AGE_MS));
        Assert.assertTrue(fresh.setLastModified(NOW - 1000));
        Assert.assertTrue(foreign.setLastModified(NOW - 2 * PastedTextFiles.MAX_AGE_MS));

        PastedTextFiles.pruneExpired(directory, NOW);

        Assert.assertEquals(new HashSet<>(Arrays.asList(fresh.getName(), foreign.getName())),
                new HashSet<>(Arrays.asList(directory.list())));
    }

    @Test
    public void ignoreAMissingDirectoryWhilePruning() {
        PastedTextFiles.pruneExpired(new File(folder.getRoot(), "absent"), NOW);
    }

}
