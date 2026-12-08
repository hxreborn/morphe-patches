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
package app.hxreborn.extension.overpeak.cutscenes;

import static org.junit.Assert.assertEquals;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

import org.junit.Test;

public final class SkipSignalTest {

    private static final String LIBRARY = "/data/app/~~x/com.rusergames.overpeak-y/lib/arm64/libil2cpp.so";

    private static final String MAPS = "6f00000000-6f00001000 r--p 00000000 fd:2b 101 /system/lib64/libc.so\n"
            + "6000000000-6005990000 r--p 00000000 fd:2b 202 " + LIBRARY + "\n"
            + "6005990000-6005d90000 rw-p 00000000 00:00 0\n"
            + "7a12340000-7a14590000 r--p 00000000 fd:2b 202 " + LIBRARY + "\n"
            + "7a14594000-7a176d1000 r-xp 0224b000 fd:2b 202 " + LIBRARY + "\n"
            + "7a18000000-7a18001000 rw-p 00000000 00:00 0\n";

    @Test
    public void readsTheBaseOfTheMappingThatLoadsTheLibraryCode() throws IOException {
        // when
        long base = SkipSignal.libraryBase(new BufferedReader(new StringReader(MAPS)));

        // then
        assertEquals(0x7a12340000L, base);
    }

    @Test
    public void reportsNotLoadedWhenNoMappingNamesTheLibrary() throws IOException {
        // when
        long base = SkipSignal.libraryBase(new BufferedReader(
                new StringReader("6f00000000-6f00001000 r--p 00000000 fd:2b 101 /system/lib64/libc.so\n")));

        // then
        assertEquals(SkipSignal.LIBRARY_NOT_LOADED, base);
    }

}
