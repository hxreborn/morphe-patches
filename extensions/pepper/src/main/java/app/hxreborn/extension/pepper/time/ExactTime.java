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

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import android.content.res.Resources;
import android.text.format.DateFormat;

@SuppressWarnings("unused")
public final class ExactTime {

    private static final String THIS_YEAR_SKELETON = "ddMMjmm";

    private static final String OTHER_YEAR_SKELETON = "ddMMyyjmm";

    private ExactTime() {
    }

    @SuppressWarnings("deprecation")
    public static void write(long millis, StringBuilder text) {
        Locale locale = Resources.getSystem().getConfiguration().locale;
        Calendar date = Calendar.getInstance();
        date.setTimeInMillis(millis);
        boolean thisYear = date.get(Calendar.YEAR) == Calendar.getInstance().get(Calendar.YEAR);
        String pattern = DateFormat.getBestDateTimePattern(locale, thisYear ? THIS_YEAR_SKELETON : OTHER_YEAR_SKELETON);
        text.setLength(0);
        text.append(new SimpleDateFormat(pattern, locale).format(date.getTime()));
    }

}
