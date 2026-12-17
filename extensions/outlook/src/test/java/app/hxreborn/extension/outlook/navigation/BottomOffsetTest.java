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
package app.hxreborn.extension.outlook.navigation;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public final class BottomOffsetTest {

    private static final int BASE_PADDING = 12;

    private static final int RESERVE = 96;

    private static final int HOST_PADDING = 40;

    @Test
    public void firstReservationAddsToTheHostValue() {
        BottomOffset offset = new BottomOffset();

        assertEquals(BASE_PADDING + RESERVE, offset.next(BASE_PADDING, RESERVE));
    }

    @Test
    public void releasingTheReservationRestoresTheHostValue() {
        BottomOffset offset = new BottomOffset();
        int reserved = offset.next(BASE_PADDING, RESERVE);

        assertEquals(BASE_PADDING, offset.next(reserved, 0));
    }

    @Test
    public void changingTheReservationKeepsTheHostValue() {
        BottomOffset offset = new BottomOffset();
        int reserved = offset.next(BASE_PADDING, RESERVE);

        assertEquals(BASE_PADDING + 2 * RESERVE, offset.next(reserved, 2 * RESERVE));
    }

    @Test
    public void aValueTheHostSetsInTheMeantimeBecomesTheNewBase() {
        BottomOffset offset = new BottomOffset();
        offset.next(BASE_PADDING, RESERVE);

        assertEquals(HOST_PADDING + RESERVE, offset.next(HOST_PADDING, RESERVE));
    }

}
