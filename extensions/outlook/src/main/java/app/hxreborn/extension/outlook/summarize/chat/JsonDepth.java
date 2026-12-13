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
package app.hxreborn.extension.outlook.summarize.chat;

final class JsonDepth {

    static final int MAX_DEPTH = 64;

    private static final String VALUE_STARTS = "{[,:;=";

    private JsonDepth() {
    }

    static boolean isWithinLimit(String text) {
        int depth = 0;
        boolean insideString = false;
        for (int index = 0; index < text.length(); index++) {
            char current = text.charAt(index);
            if (insideString) {
                if (current == '\\') {
                    index++;
                } else if (current == '"') {
                    insideString = false;
                }
                continue;
            }
            switch (current) {
                case '"':
                    if (!opensString(text, index)) {
                        return false;
                    }
                    insideString = true;
                    break;
                case '[':
                case '{':
                    depth++;
                    if (depth > MAX_DEPTH) {
                        return false;
                    }
                    break;
                case ']':
                case '}':
                    depth--;
                    if (depth < 0) {
                        return false;
                    }
                    break;
                case '\'':
                case '/':
                case '#':
                    return false;
                default:
                    break;
            }
        }
        return true;
    }

    private static boolean opensString(String text, int quote) {
        int previous = quote - 1;
        while (previous >= 0 && isWhitespace(text.charAt(previous))) {
            previous--;
        }
        if (previous < 0) {
            return true;
        }
        char before = text.charAt(previous);
        if (before == '>') {
            return previous > 0 && (text.charAt(previous - 1) == ':' || text.charAt(previous - 1) == '=');
        }
        return VALUE_STARTS.indexOf(before) >= 0;
    }

    private static boolean isWhitespace(char character) {
        return character == ' ' || character == '\t' || character == '\n' || character == '\r';
    }

}
