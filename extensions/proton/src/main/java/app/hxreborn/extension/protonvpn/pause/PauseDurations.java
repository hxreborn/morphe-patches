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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class PauseDurations {

    static final List<Integer> PRESET_MINUTES = Collections.unmodifiableList(Arrays.asList(5, 15, 30, 60));

    static final int DEFAULT_MINUTES = 15;

    static final int MAX_MINUTES = 24 * 60;

    private PauseDurations() {

    }

    static int parseCustomMinutes(CharSequence text) {
        if (text == null || text.length() == 0 || text.length() > String.valueOf(MAX_MINUTES).length()) {
            return 0;
        }
        int minutes = 0;
        for (int index = 0; index < text.length(); index++) {
            final char digit = text.charAt(index);
            if (digit < '0' || digit > '9') {
                return 0;
            }
            minutes = minutes * 10 + (digit - '0');
        }
        return (minutes > MAX_MINUTES) ? 0 : minutes;
    }

    static boolean isValid(int minutes) {
        return minutes > 0 && minutes <= MAX_MINUTES;
    }

}
