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
package app.hxreborn.extension.hiddensettings.theme;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;

import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public final class AmoledLibraryTest {

    private static final byte[] ORIGINAL = { 12, 34, 56, 78 };

    private static final String LIBRARY_PATH = "/data/code_cache/hx_hiddensettings_amoled_1.so";

    @Rule
    public TemporaryFolder temporary = new TemporaryFolder();

    @Test
    public void editReplacesOnlyMatchedBytes() throws IOException {
        File file = library();
        try (RandomAccessFile library = new RandomAccessFile(file, "rw")) {
            LibraryEdits.apply(new ByteArrayInputStream(table(1, new byte[] { 34, 56 }, new byte[] { 0, -64 })),
                    library);
        }
        Assert.assertArrayEquals(new byte[] { 12, 0, -64, 78 }, Files.readAllBytes(file.toPath()));
    }

    @Test
    public void editRejectsChangedLibraryBytes() throws IOException {
        File file = library();
        try (RandomAccessFile library = new RandomAccessFile(file, "rw")) {
            Assert.assertThrows(IOException.class, () -> LibraryEdits
                .apply(new ByteArrayInputStream(table(1, new byte[] { 35 }, new byte[] { 0 })), library));
        }
        Assert.assertArrayEquals(ORIGINAL, Files.readAllBytes(file.toPath()));
    }

    @Test
    public void editRejectsRangeBeyondLibrary() throws IOException {
        File file = library();
        try (RandomAccessFile library = new RandomAccessFile(file, "rw")) {
            Assert.assertThrows(IOException.class, () -> LibraryEdits
                .apply(new ByteArrayInputStream(table(3, new byte[] { 78, 0 }, new byte[] { 0, 0 })), library));
        }
    }

    @Test
    public void libraryArgumentsPointAtTheEditedCopy() throws IOException {
        String[] arguments = { "--aot-shared-library-name=libapp.so", "--icu-data-file-path=icudtl.dat",
                "--aot-shared-library-name=/data/app/lib/arm64/libapp.so" };

        String[] result = AmoledLibrary.replaceLibraryArgument(arguments, LIBRARY_PATH);

        Assert.assertArrayEquals(new String[] { "--aot-shared-library-name=" + LIBRARY_PATH,
                "--icu-data-file-path=icudtl.dat", "--aot-shared-library-name=" + LIBRARY_PATH }, result);
        Assert.assertEquals("--aot-shared-library-name=libapp.so", arguments[0]);
    }

    @Test
    public void missingLibraryArgumentIsRejected() {
        Assert.assertThrows(IOException.class, () -> AmoledLibrary
            .replaceLibraryArgument(new String[] { "--icu-data-file-path=icudtl.dat" }, LIBRARY_PATH));
    }

    @Test
    public void unknownSurfacesKeyFallsBackToBlack() {
        Assert.assertEquals(AmoledSurfaces.DIMMED, AmoledSurfaces.fromKey("dimmed"));
        Assert.assertEquals(AmoledSurfaces.BLACK, AmoledSurfaces.fromKey(null));
        Assert.assertEquals(AmoledSurfaces.BLACK, AmoledSurfaces.fromKey("grey"));
    }

    private File library() throws IOException {
        File file = this.temporary.newFile();
        Files.write(file.toPath(), ORIGINAL);
        return file;
    }

    private static byte[] table(int offset, byte[] before, byte[] after) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (DataOutputStream output = new DataOutputStream(buffer)) {
            output.writeInt(1);
            output.writeInt(offset);
            output.writeInt(before.length);
            output.write(before);
            output.write(after);
        }
        return buffer.toByteArray();
    }

}
