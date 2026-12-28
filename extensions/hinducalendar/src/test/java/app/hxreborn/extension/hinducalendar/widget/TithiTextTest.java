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
package app.hxreborn.extension.hinducalendar.widget;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public final class TithiTextTest {

    @Test
    public void singleTithiShowsNameAndMonth() {
        TithiText text = new TithiText("Panchami", null, "Adhik Jyestha");

        assertEquals(Collections.singletonList("Panchami"), text.names());
        assertEquals(Arrays.asList("Adhik", "Jyestha"), text.month());
    }

    @Test
    public void twoTithisShowBothNamesWithoutMonth() {
        TithiText text = new TithiText("Chaturdashi", "Purnima", "Margashirsha");

        assertEquals(Arrays.asList("Chaturdashi/", "Purnima"), text.names());
        assertTrue(text.month().isEmpty());
    }

    @Test
    public void localNameInParenthesesIsLeftOut() {
        TithiText text = new TithiText("પૂર્ણિમા (પૂનમ)", null, "કાર્તિક (કારતક)");

        assertEquals(Collections.singletonList("પૂર્ણિમા"), text.names());
        assertEquals(Collections.singletonList("કાર્તિક"), text.month());
    }

}
