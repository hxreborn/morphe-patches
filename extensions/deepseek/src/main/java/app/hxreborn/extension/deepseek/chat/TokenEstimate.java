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
package app.hxreborn.extension.deepseek.chat;

public final class TokenEstimate {

    public static final int UNITS_PER_TOKEN = 100;

    public static final int FIRST_MESSAGE_MAX_TOKENS = 32000;

    private static final int LETTER_UNITS = 22;

    private static final int WESTERN_ACCENT_UNITS = 180;

    private static final int OTHER_ACCENT_UNITS = 250;

    private static final int VIETNAMESE_ACCENT_UNITS = 60;

    private static final int GREEK_OR_CYRILLIC_UNITS = 35;

    private static final int ARABIC_OR_HEBREW_UNITS = 45;

    private static final int SURROGATE_UNITS = 100;

    private static final int SYMBOL_UNITS = 60;

    private static final int OTHER_CHARACTER_UNITS = 70;

    private TokenEstimate() {
    }

    public static int tokens(CharSequence text) {
        return (int) ((units(text) + UNITS_PER_TOKEN - 1) / UNITS_PER_TOKEN);
    }

    public static long units(CharSequence text) {
        long units = 0;
        for (int index = 0; index < text.length(); index++) {
            units += units(text.charAt(index));
        }
        return units;
    }

    public static int units(char character) {
        if (character == ' ' || (character >= 'a' && character <= 'z') || (character >= 'A' && character <= 'Z')) {
            return LETTER_UNITS;
        }
        if (character < '\u00c0') {
            return SYMBOL_UNITS;
        }
        if (character < '\u0100') {
            return WESTERN_ACCENT_UNITS;
        }
        if (character < '\u0370') {
            return OTHER_ACCENT_UNITS;
        }
        if (character < '\u0530') {
            return GREEK_OR_CYRILLIC_UNITS;
        }
        if (character < '\u0780') {
            return ARABIC_OR_HEBREW_UNITS;
        }
        if (character >= '\u1e00' && character < '\u1f00') {
            return VIETNAMESE_ACCENT_UNITS;
        }
        return Character.isSurrogate(character) ? SURROGATE_UNITS : OTHER_CHARACTER_UNITS;
    }

}
