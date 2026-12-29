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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class PingTest {

    private static final Ping PING = new Ping(10f, 0f, null, 0, 1000L);

    @Test
    public void ringsKeepTheirDistanceFromThePing() {
        final float[] coordinates = new float[2];

        PING.placeRing(Math.toRadians(30), 0, coordinates);
        assertEquals(30f, coordinates[1], 0.01f);

        PING.placeRing(Math.toRadians(30), Math.PI / 2, coordinates);
        assertEquals(40f, coordinates[0], 0.01f);
        assertEquals(0f, coordinates[1], 0.01f);
    }

    @Test
    public void endsAfterItsDuration() {
        assertFalse(PING.isOver(1000L + Ping.DURATION_MS - 1));
        assertTrue(PING.isOver(1000L + Ping.DURATION_MS));
    }

}
