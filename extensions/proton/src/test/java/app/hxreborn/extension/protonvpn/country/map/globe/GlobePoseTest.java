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

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import android.graphics.RectF;

import app.hxreborn.extension.protonvpn.country.map.world.MapTarget;

@RunWith(RobolectricTestRunner.class)
public final class GlobePoseTest {

    private static final GlobePose GLOBE = new GlobePose(30f, 20f, 500f, 540f, 900f, 0f);

    @Test
    public void readsTheCountryUnderTheFinger() {
        final float[] position = new float[2];
        GLOBE.place(55f, -10f, position);

        final float[] coordinates = GLOBE.coordinatesAt(540f + 500f * position[0], 900f + 500f * position[1]);

        assertArrayEquals(new float[] { 55f, -10f }, coordinates, 0.05f);
        assertArrayEquals(new float[] { 30f, 20f }, GLOBE.coordinatesAt(540f, 900f), 0.05f);
    }

    @Test
    public void ignoresTouchesOutsideTheGlobe() {
        assertNull(GLOBE.coordinatesAt(1050f, 900f));
    }

    @Test
    public void hidesPointsBehindTheGlobe() {
        assertTrue(GLOBE.place(30f, 20f, new float[2]) > 0f);
        assertTrue(GLOBE.place(210f, -20f, new float[2]) < 0f);
    }

    @Test
    public void landsFlatWithThePinWhereTheAppDrawsIt() {
        final MapTarget target = new MapTarget(new RectF(0.4f, 0.1f, 0.6f, 0.5f), new RectF(0.5f, 0.2f, 0.5f, 0.2f));

        final GlobePose landed = GlobePose.between(GLOBE, GlobePose.over(target, 1000f), 1f, 0.25f);

        assertEquals(500f, landed.centerX, 0.1f);
        assertEquals(500f, landed.centerY, 0.1f);
        assertEquals(1f, landed.flatness, 0f);
        assertEquals(target.longitude, landed.longitude, 0.01f);
    }

}
