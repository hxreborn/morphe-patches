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
package app.hxreborn.extension.shared.patchesmenu;

final class RowSummary {

    private static final char PERIOD = '.';

    private static final char IDEOGRAPHIC_PERIOD = '\u3002';

    private RowSummary() {
    }

    static String of(String description) {
        if (description == null) {
            return null;
        }
        for (int index = 0; index < description.length(); index++) {
            if (endsSentence(description, index)) {
                return description.substring(0, index);
            }
        }
        return description;
    }

    static String withoutPeriod(String description) {
        int last = description.length() - 1;
        return (last >= 0 && endsSentence(description, last)) ? description.substring(0, last) : description;
    }

    private static boolean endsSentence(String text, int index) {
        char character = text.charAt(index);
        if (character == IDEOGRAPHIC_PERIOD) {
            return true;
        }
        if (character != PERIOD || (index > 0 && text.charAt(index - 1) == PERIOD)) {
            return false;
        }
        int next = index + 1;
        return next == text.length() || (next + 1 < text.length() && Character.isWhitespace(text.charAt(next))
                && !Character.isLowerCase(text.charAt(next + 1)));
    }

}
