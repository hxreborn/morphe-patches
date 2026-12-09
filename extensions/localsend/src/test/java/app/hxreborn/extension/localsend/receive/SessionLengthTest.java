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
package app.hxreborn.extension.localsend.receive;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SessionLengthTest {

    private static final long NOW_MS = 5_000L;

    private static final int TEN_MINUTES = 10;

    @Test
    public void initialEndIsTenMinutesAway() {
        assertEquals(NOW_MS + 600_000L, SessionLength.initialEnd(NOW_MS, TEN_MINUTES));
    }

    @Test
    public void initialEndFollowsTheChosenLength() {
        assertEquals(NOW_MS + 300_000L, SessionLength.initialEnd(NOW_MS, 5));
    }

    @Test
    public void extensionAddsTheChosenLengthToTheCurrentEnd() {
        long end = SessionLength.initialEnd(NOW_MS, TEN_MINUTES);

        assertEquals(end + 600_000L, SessionLength.extendedEnd(end, NOW_MS, TEN_MINUTES));
    }

    @Test
    public void extensionNeverReachesPastOneHourFromNow() {
        long end = NOW_MS;
        for (int press = 0; press < 20; press++) {
            end = SessionLength.extendedEnd(end, NOW_MS, TEN_MINUTES);
        }

        assertEquals(NOW_MS + 3_600_000L, end);
    }

}
