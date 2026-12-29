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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class WorldShapesTest {

    private static final String SVG = "<svg width=\"1538.434\" height=\"700\"><g transform=\"translate(700 300)\"><g transform=\"translate(41.3)\">"
            + "<path id=\"A\" d=\"M-10,86.3h20v20h-20Z\"/></g></g>"
            + "<g transform=\"translate(1 2)\"><path id=\"B\" d=\"M0,0h1v1Z\"/></g></svg>";

    @Test
    public void addsUpNestedOffsets() throws Exception {
        final List<CountryShape> shapes = WorldShapes
            .read(new ByteArrayInputStream(SVG.getBytes(StandardCharsets.UTF_8)));

        assertEquals(2, shapes.size());
        assertEquals(RobinsonProjection.CENTRAL_LONGITUDE, shapes.get(0).longitude, 0.01f);
        assertEquals(0f, shapes.get(0).latitude, 0.01f);
        assertEquals(20f / RobinsonProjection.xOffset(1f, 0f), shapes.get(0).size, 0.05f);
    }

    @Test
    public void rejectsAMapOfAnotherSize() {
        final byte[] svg = SVG.replace("height=\"700\"", "height=\"800\"").getBytes(StandardCharsets.UTF_8);

        assertThrows(IllegalArgumentException.class, () -> WorldShapes.read(new ByteArrayInputStream(svg)));
    }

}
