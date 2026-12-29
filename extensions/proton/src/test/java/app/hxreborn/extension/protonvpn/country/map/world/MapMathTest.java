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

import org.junit.Test;

public final class MapMathTest {

    @Test
    public void picksTheShorterWayAroundTheWorld() {
        assertEquals(190f, MapMath.nearest(-170f, 175f), 0.01f);
        assertEquals(-170f, MapMath.nearest(-170f, -100f), 0.01f);
    }

    @Test
    public void smoothsOnlyBetweenZeroAndOne() {
        assertEquals(0f, MapMath.smooth(-1f), 0f);
        assertEquals(0.5f, MapMath.smooth(0.5f), 0.001f);
        assertEquals(1f, MapMath.smooth(2f), 0f);
    }

}
