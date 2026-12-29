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
package app.hxreborn.extension.protonvpn.country.map.world;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.util.List;

import org.junit.Test;

public final class OutlineReaderTest {

    @Test
    public void readsPackedRelativeAndAbsoluteCommands() {
        final List<float[]> outlines = new OutlineReader("M10,20l-.5-1.5.25.5h0H4v-2V7Z").read();

        assertEquals(1, outlines.size());
        assertArrayEquals(new float[] { 10f, 20f, 9.5f, 18.5f, 9.75f, 19f, 9.75f, 19f, 4f, 19f, 4f, 17f, 4f, 7f },
                outlines.get(0), 0.001f);
    }

    @Test
    public void startsARelativeOutlineAtTheClosedPoint() {
        final List<float[]> outlines = new OutlineReader("M10,20l5,5Zm1,1l2,0Z").read();

        assertArrayEquals(new float[] { 11f, 21f, 13f, 21f }, outlines.get(1), 0.001f);
    }

    @Test
    public void rejectsCurves() {
        assertThrows(IllegalArgumentException.class, () -> new OutlineReader("M0,0C1,1 2,2 3,3").read());
    }

}
