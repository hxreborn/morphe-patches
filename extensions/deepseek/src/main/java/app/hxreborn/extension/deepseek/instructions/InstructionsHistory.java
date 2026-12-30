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
package app.hxreborn.extension.deepseek.instructions;

import app.hxreborn.extension.deepseek.PatchSettings;

final class InstructionsHistory {

    private static final String ENTRY_SEPARATOR = ",";

    private static final String HASH_SEPARATOR = ":";

    private InstructionsHistory() {
    }

    static String including(String... texts) {
        StringBuilder history = new StringBuilder(PatchSettings.text(PatchSettings.CUSTOM_INSTRUCTIONS_HISTORY));
        for (String text : texts) {
            String entry = entry(text);
            if (!text.isEmpty() && !contains(history.toString(), entry)) {
                history.append((history.length() == 0) ? "" : ENTRY_SEPARATOR).append(entry);
            }
        }
        return history.toString();
    }

    static int lengthAtStartOf(String message) {
        int longest = 0;
        for (String entry : including(CustomInstructions.saved()).split(ENTRY_SEPARATOR)) {
            int length = entry.isEmpty() ? 0 : Integer.parseInt(entry.substring(0, entry.indexOf(HASH_SEPARATOR)));
            if (length > longest && endsAt(message, length) && entry.equals(entry(message.substring(0, length)))) {
                longest = length;
            }
        }
        return longest;
    }

    private static boolean endsAt(String message, int length) {
        return message.length() == length || message.startsWith(CustomInstructions.SEPARATOR, length);
    }

    private static boolean contains(String history, String entry) {
        return (ENTRY_SEPARATOR + history + ENTRY_SEPARATOR).contains(ENTRY_SEPARATOR + entry + ENTRY_SEPARATOR);
    }

    private static String entry(String text) {
        return text.length() + HASH_SEPARATOR + text.hashCode();
    }

}
