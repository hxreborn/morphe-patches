/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.protonvpn.pause;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class PauseDurationsTest {

    @Test
    public void parsesWholeMinutes() {
        assertEquals(45, PauseDurations.parseCustomMinutes("45"));
    }

    @Test
    public void rejectsEmptyAndNonDigitText() {
        assertEquals(0, PauseDurations.parseCustomMinutes(""));
        assertEquals(0, PauseDurations.parseCustomMinutes(null));
        assertEquals(0, PauseDurations.parseCustomMinutes("1x"));
        assertEquals(0, PauseDurations.parseCustomMinutes("-5"));
    }

    @Test
    public void rejectsZeroAndMoreThanADay() {
        assertEquals(0, PauseDurations.parseCustomMinutes("0"));
        assertEquals(PauseDurations.MAX_MINUTES, PauseDurations.parseCustomMinutes("1440"));
        assertEquals(0, PauseDurations.parseCustomMinutes("1441"));
        assertEquals(0, PauseDurations.parseCustomMinutes("99999999999"));
    }

    @Test
    public void acceptsMinutesFromOneToADay() {
        assertTrue(PauseDurations.isValid(1));
        assertTrue(PauseDurations.isValid(PauseDurations.MAX_MINUTES));
        assertFalse(PauseDurations.isValid(0));
        assertFalse(PauseDurations.isValid(PauseDurations.MAX_MINUTES + 1));
    }

}
