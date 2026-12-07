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

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

final class SkipSignal {

    static final long LIBRARY_NOT_LOADED = 0;

    private static final String MAPS_PATH = "/proc/self/maps";

    private static final String UNSAFE_CLASS = "sun.misc.Unsafe";

    private static final String UNSAFE_INSTANCE = "theUnsafe";

    private static final String LIBRARY_PATH_SUFFIX = "/libil2cpp.so";

    private static final int MAPS_PATH_FIELD = 5;

    private static final int MAPS_PERMISSIONS_FIELD = 1;

    private static final int MAPS_OFFSET_FIELD = 2;

    private static final int EXECUTABLE_FLAG = 2;

    private static final int HEX_RADIX = 16;

    private static final int WINDOW_OPEN = 0;

    private static final int SKIP_REQUESTED = 1;

    private final Object unsafe;

    private final Method getByte;

    private final Method putByte;

    private final long slotAddress;

    private SkipSignal(Object unsafe, Method getByte, Method putByte, long slotAddress) {
        this.unsafe = unsafe;
        this.getByte = getByte;
        this.putByte = putByte;
        this.slotAddress = slotAddress;
    }

    static SkipSignal locate(long slotOffset) throws IOException, ReflectiveOperationException {
        long base;
        try (BufferedReader maps = new BufferedReader(new FileReader(MAPS_PATH))) {
            base = libraryBase(maps);
        }
        if (base == LIBRARY_NOT_LOADED) {
            return null;
        }
        Class<?> unsafeClass = Class.forName(UNSAFE_CLASS);
        Field instance = unsafeClass.getDeclaredField(UNSAFE_INSTANCE);
        instance.setAccessible(true);
        return new SkipSignal(instance.get(null), unsafeClass.getMethod("getByte", long.class),
                unsafeClass.getMethod("putByte", long.class, byte.class), base + slotOffset);
    }

    static long libraryBase(BufferedReader maps) throws IOException {
        long firstPage = LIBRARY_NOT_LOADED;
        String line;
        while ((line = maps.readLine()) != null) {
            String[] fields = line.trim().split("\\s+");
            if (fields.length <= MAPS_PATH_FIELD || !fields[MAPS_PATH_FIELD].endsWith(LIBRARY_PATH_SUFFIX)) {
                continue;
            }
            if (Long.parseLong(fields[MAPS_OFFSET_FIELD], HEX_RADIX) == 0) {
                firstPage = Long.parseLong(fields[0].substring(0, fields[0].indexOf('-')), HEX_RADIX);
            } else if (fields[MAPS_PERMISSIONS_FIELD].charAt(EXECUTABLE_FLAG) == 'x') {
                return firstPage;
            }
        }
        return LIBRARY_NOT_LOADED;
    }

    boolean takeWindowOpen() throws ReflectiveOperationException {
        boolean open = read(WINDOW_OPEN) != 0;
        if (open) {
            write(WINDOW_OPEN, 0);
        }
        return open;
    }

    void requestSkip() throws ReflectiveOperationException {
        write(WINDOW_OPEN, 0);
        write(SKIP_REQUESTED, 1);
    }

    void cancelSkip() throws ReflectiveOperationException {
        write(SKIP_REQUESTED, 0);
    }

    private int read(int index) throws ReflectiveOperationException {
        return (Byte) this.getByte.invoke(this.unsafe, this.slotAddress + index);
    }

    private void write(int index, int value) throws ReflectiveOperationException {
        this.putByte.invoke(this.unsafe, this.slotAddress + index, (byte) value);
    }

}
