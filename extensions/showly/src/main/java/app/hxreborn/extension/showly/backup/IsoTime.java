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
package app.hxreborn.extension.showly.backup;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class IsoTime {

    private static final Pattern INSTANT = Pattern
        .compile("(\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2})(?:\\.(\\d{1,9}))?(Z|[+-]\\d{2}:\\d{2})");

    private static final String OUTPUT_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";

    private static final String SECONDS_FORMAT = "yyyy-MM-dd'T'HH:mm:ssZ";

    private static final int MILLISECOND_DIGITS = 3;

    private IsoTime() {
    }

    static String format(long millis) {
        SimpleDateFormat format = new SimpleDateFormat(OUTPUT_FORMAT, Locale.ROOT);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(new Date(millis));
    }

    static Long parse(String text) {
        Matcher instant = INSTANT.matcher(text);
        if (!instant.matches()) {
            return null;
        }
        String offset = "Z".equals(instant.group(3)) ? "+0000" : instant.group(3).replace(":", "");
        SimpleDateFormat format = new SimpleDateFormat(SECONDS_FORMAT, Locale.ROOT);
        format.setLenient(false);
        try {
            return format.parse(instant.group(1) + offset).getTime() + millisecondsOf(instant.group(2));
        } catch (ParseException ex) {
            return null;
        }
    }

    private static long millisecondsOf(String fraction) {
        if (fraction == null) {
            return 0;
        }
        return Long.parseLong((fraction + "00").substring(0, MILLISECOND_DIGITS));
    }

}
