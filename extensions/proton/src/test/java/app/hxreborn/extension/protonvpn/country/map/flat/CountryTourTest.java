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
package app.hxreborn.extension.protonvpn.country.map.flat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

import org.junit.Test;

import app.hxreborn.extension.protonvpn.country.map.world.CountryShape;

public final class CountryTourTest {

    private static final CountryShape WEST = square(-60f, 10f);

    private static final CountryShape EAST = square(40f, 10f);

    private static final CountryShape ISLAND = square(0f, 1f);

    private final CountryTour tour = new CountryTour(Arrays.asList(WEST, ISLAND, EAST), new Random(1));

    @Test
    public void visitsEveryLargeEnoughCountryInTurn() {
        this.tour.moveTo(0);
        final CountryShape first = this.tour.getCountry();
        this.tour.moveTo(CountryTour.STOP_MS);
        final CountryShape second = this.tour.getCountry();
        this.tour.moveTo(2 * CountryTour.STOP_MS);

        assertNotSame(first, second);
        assertNotSame(ISLAND, first);
        assertNotSame(ISLAND, second);
        assertSame(first, this.tour.getCountry());
    }

    @Test
    public void highlightsOnlyWhileTheCountryIsCentered() {
        this.tour.moveTo((CountryTour.STOP_MS - CountryTour.FLIGHT_MS) / 2);
        assertEquals(1f, this.tour.getHighlight(), 0f);
        assertEquals(this.tour.getCountry().longitude, this.tour.getLongitude(), 0.01f);
        assertTrue(this.tour.getStillMs() > 0);

        this.tour.moveTo(CountryTour.STOP_MS - CountryTour.FLIGHT_MS / 2);
        assertEquals(0f, this.tour.getHighlight(), 0f);
        assertEquals(-10f, this.tour.getLongitude(), 0.5f);
        assertEquals(0L, this.tour.getStillMs());
    }

    @Test
    public void jumpsToTheStartOfTheNextFlight() {
        final long next = 1000L + CountryTour.untilNextFlight(1000L);

        assertEquals(CountryTour.STOP_MS - CountryTour.FLIGHT_MS, next);
        assertEquals(CountryTour.STOP_MS, CountryTour.untilNextFlight(next));
    }

    @Test
    public void knowsWhichPointsAreInsideACountry() {
        assertTrue(EAST.contains(42f, 3f));
        assertFalse(EAST.contains(46f, 3f));
        assertFalse(EAST.contains(42f, -6f));
    }

    private static CountryShape square(float center, float size) {
        final float half = size / 2;
        return new CountryShape(Collections.singletonList(
                new float[] { center - half, -half, center + half, -half, center + half, half, center - half, half }));
    }

}
