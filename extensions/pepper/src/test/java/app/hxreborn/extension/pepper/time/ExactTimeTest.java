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
package app.hxreborn.extension.pepper.time;

import static org.junit.Assert.assertEquals;

import java.util.Calendar;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(qualifiers = "es-rES")
public class ExactTimeTest {

    private static final String STALE_TEXT = "hace 3 h";

    @Test
    public void thisYearShowsDayMonthAndTime() {
        Calendar date = Calendar.getInstance();
        date.set(Calendar.MONTH, Calendar.MARCH);
        date.set(Calendar.DAY_OF_MONTH, 9);
        date.set(Calendar.HOUR_OF_DAY, 14);
        date.set(Calendar.MINUTE, 32);
        assertEquals("9/3, 14:32", write(date.getTimeInMillis()));
    }

    @Test
    public void otherYearAddsTheYear() {
        Calendar date = Calendar.getInstance();
        date.set(2024, Calendar.DECEMBER, 9, 7, 5);
        assertEquals("09/12/24, 7:05", write(date.getTimeInMillis()));
    }

    private static String write(long millis) {
        StringBuilder text = new StringBuilder(STALE_TEXT);
        ExactTime.write(millis, text);
        return text.toString();
    }

}
