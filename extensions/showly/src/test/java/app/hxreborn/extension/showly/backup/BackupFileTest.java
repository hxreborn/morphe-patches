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

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import android.content.Context;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class BackupFileTest {

    private static final int TRUNCATION_STEP = 97;

    private static final String OFFICIAL = "{\"version\":%d,\"platform\":\"android\","
            + "\"createdAt\":\"2026-01-02T03:04:05Z\",\"shows\":{},\"movies\":{},\"lists\":{}}";

    private Context context;

    private String backup;

    @Before
    public void setUp() throws IOException {
        this.context = RuntimeEnvironment.getApplication();
        SampleLibrary.createFilled(this.context);
        this.backup = SampleLibrary.export(this.context);
    }

    @After
    public void tearDown() {
        SampleLibrary.delete(this.context);
    }

    private static InvalidBackupException reject(String text) {
        return Assert.assertThrows(InvalidBackupException.class, () -> SampleLibrary.parse(text));
    }

    @Test
    public void truncatedBackupIsRejectedAtEveryLength() {
        for (int length = 0; length < this.backup.length(); length += TRUNCATION_STEP) {
            Assert.assertFalse(reject(this.backup.substring(0, length)).isNewer());
        }
        Assert.assertFalse(reject(this.backup.substring(0, this.backup.length() - 1)).isNewer());
    }

    @Test
    public void contentAfterTheEndIsRejected() {
        Assert.assertFalse(reject(this.backup + "{}").isNewer());
    }

    @Test
    public void libraryOfANewerFormatIsLeftOut() throws IOException {
        assertOnlyOfficialPartIsUsed(this.backup.replace("\"formatVersion\":1,\"database\":38",
                "\"formatVersion\":2,\"compressed\":{\"a\":[1]}"));
    }

    @Test
    public void libraryOfANewerDatabaseIsLeftOut() throws IOException {
        assertOnlyOfficialPartIsUsed(this.backup.replace("\"database\":38", "\"database\":39"));
    }

    @Test
    public void libraryWithoutATableIsLeftOut() throws IOException {
        assertOnlyOfficialPartIsUsed(
                this.backup.replace("\"custom_images\":{\"columns\"", "\"replaced\":{\"columns\""));
    }

    private void assertOnlyOfficialPartIsUsed(String text) throws IOException {
        Assert.assertNotEquals(this.backup, text);
        BackupFile file = SampleLibrary.parse(text);
        Assert.assertNull(file.library);
        Assert.assertTrue(file.fromThisApp);
        Assert.assertEquals(new LibraryStore(this.context).summary().describe(), file.official.summary().describe());
    }

    @Test
    public void unknownFieldsAreIgnored() throws IOException {
        String extended = this.backup.replaceFirst("\\{", "{\"flags\":{\"a\":[true,null,1.5]},")
            .replace("\"shows\":{\"cH\":",
                    "\"shows\":{\"count\":3,\"note\":\"a\",\"extra\":{\"b\":1},\"tags\":[\"c\",1.5,[2]],\"cH\":")
            .replace("\"tmId\":", "\"added\":[{\"x\":1},\"d\",[3]],\"extra\":{\"y\":[]},\"on\":true,\"tmId\":");
        Assert.assertEquals(SampleLibrary.parse(this.backup).official.summary().describe(),
                SampleLibrary.parse(extended).official.summary().describe());
    }

    @Test
    public void otherFilesAreRejected() {
        for (String text : new String[] { "", "hello", "[]", "{}", "null", "{\"name\":\"value\"}",
                "{\"version\":2}" }) {
            Assert.assertFalse(reject(text).isNewer());
        }
    }

    @Test
    public void versionComesFirstBecauseShowlySearchesForIt() {
        Assert
            .assertTrue(this.backup.startsWith("{\"version\":2,\"platform\":\"android\",\"createdAt\":\"2023-11-14T"));
    }

    @Test
    public void officialBackupIsRead() throws IOException {
        BackupFile file = SampleLibrary.parse(String.format(OFFICIAL, 2));

        Assert.assertNull(file.library);
        Assert.assertFalse(file.fromThisApp);
        Assert.assertEquals(IsoTime.parse("2026-01-02T03:04:05Z"), file.official.createdAt());
    }

    @Test
    public void newerOfficialBackupIsReportedAsNewer() {
        Assert.assertTrue(reject(String.format(OFFICIAL, 3)).isNewer());
    }

}
