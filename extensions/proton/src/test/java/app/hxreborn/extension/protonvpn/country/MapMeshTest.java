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
package app.hxreborn.extension.protonvpn.country;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public final class MapMeshTest {

    @Test
    public void facesTheTiltedLatitudeAtTheGlobeCenter() {
        final float[] center = MapMesh.globePoint(0, 0, 20f);

        assertEquals(0f, center[2], 0.01f);
        assertEquals(20f, center[3], 0.01f);
    }

    @Test
    public void showsAQuarterTurnAtTheGlobeEdge() {
        final float[] east = MapMesh.globePoint(1, 0, 20f);
        final float[] north = MapMesh.globePoint(1, Math.PI / 2, 0f);

        assertEquals(90f, east[2], 0.01f);
        assertEquals(0f, east[3], 0.01f);
        assertEquals(-1f, north[1], 0.01f);
        assertEquals(90f, north[3], 0.01f);
    }

    @Test
    public void picksTheShorterWayAroundTheWorld() {
        assertEquals(190f, MapMesh.nearest(-170f, 175f), 0.01f);
        assertEquals(-170f, MapMesh.nearest(-170f, -100f), 0.01f);
    }

}
