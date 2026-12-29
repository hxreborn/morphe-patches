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
package app.hxreborn.extension.protonvpn.country.map.globe;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class VisibleAreaTest {

    private static final VisibleArea HOME = new VisibleArea(0.434f, 140f, 325f);

    @Test
    public void fillsTheWidthOfAnUprightScreen() {
        assertEquals(432f, HOME.globeRadius(1080f, 2400f, 2.625f), 0.1f);
        assertEquals(2400f * 0.434f, HOME.globeCenterY(432f, 2400f, 2.625f), 0.1f);
        assertEquals(640f, HOME.globeRadius(1600f, 2560f, 2f), 0.1f);
        assertEquals(2560f * 0.434f, HOME.globeCenterY(640f, 2560f, 2f), 0.1f);
    }

    @Test
    public void fitsBetweenHeaderAndCardOnAWideTablet() {
        final float radius = HOME.globeRadius(2560f, 1600f, 2f);
        final float centerY = HOME.globeCenterY(radius, 1600f, 2f);

        assertTrue(centerY - radius >= 140f * 2f);
        assertTrue(centerY + radius <= 1600f - 325f * 2f);
    }

    @Test
    public void keepsAReadableGlobeOnAShortScreen() {
        assertEquals(120f, HOME.globeRadius(360f, 560f, 1f), 0.1f);
    }

    @Test
    public void centersThePreview() {
        final VisibleArea preview = new VisibleArea(0.5f, 0f, 0f);

        assertEquals(152f, preview.globeRadius(900f, 400f, 2f), 0.1f);
        assertEquals(200f, preview.globeCenterY(152f, 400f, 2f), 0.1f);
    }

}
