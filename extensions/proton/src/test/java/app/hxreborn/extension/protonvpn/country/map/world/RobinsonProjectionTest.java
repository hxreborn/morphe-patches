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

public final class RobinsonProjectionTest {

    @Test
    public void findsTheCoastlinesOfTheAppMap() {
        assertCoastline(-24.53f, 65.5f, 624.57f, 69.69f);
        assertCoastline(50.48f, -15.4f, 918.76f, 471.95f);
        assertCoastline(-34.79f, -7.15f, 540.25f, 431.02f);
    }

    @Test
    public void restoresTheProjectedPosition() {
        for (float latitude = -55f; latitude <= 83f; latitude += 6f) {
            final float x = RobinsonProjection.CENTRAL_X + RobinsonProjection.xOffset(-70f, latitude);
            final float restored = RobinsonProjection.latitude(RobinsonProjection.y(latitude));

            assertEquals(latitude, restored, 0.01f);
            assertEquals(RobinsonProjection.CENTRAL_LONGITUDE - 70f, RobinsonProjection.longitude(x, restored), 0.01f);
        }
    }

    private static void assertCoastline(float longitude, float latitude, float x, float y) {
        final float offset = RobinsonProjection.xOffset(longitude - RobinsonProjection.CENTRAL_LONGITUDE, latitude);
        assertEquals(x, RobinsonProjection.CENTRAL_X + offset, 2f);
        assertEquals(y, RobinsonProjection.y(latitude), 4f);
    }

}
