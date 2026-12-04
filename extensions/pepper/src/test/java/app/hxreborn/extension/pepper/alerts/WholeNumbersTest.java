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
package app.hxreborn.extension.pepper.alerts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public final class WholeNumbersTest {

    private static final int MIN = 1;

    private static final int MAX = 24;

    @Test
    public void numberWithinRangeIsAccepted() {
        assertEquals(Integer.valueOf(1), WholeNumbers.parse("1", MIN, MAX));
        assertEquals(Integer.valueOf(24), WholeNumbers.parse(" 24 ", MIN, MAX));
    }

    @Test
    public void emptyTextIsRejected() {
        assertNull(WholeNumbers.parse(" ", MIN, MAX));
    }

    @Test
    public void numberOutsideTheRangeIsRejected() {
        assertNull(WholeNumbers.parse("0", MIN, MAX));
        assertNull(WholeNumbers.parse("25", MIN, MAX));
        assertNull(WholeNumbers.parse("99999999999", MIN, MAX));
    }

    @Test
    public void nonDigitTextIsRejected() {
        assertNull(WholeNumbers.parse("-5", MIN, MAX));
        assertNull(WholeNumbers.parse("1.5", MIN, MAX));
    }

}
