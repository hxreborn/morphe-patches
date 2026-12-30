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

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import android.text.TextUtils;

import app.hxreborn.extension.deepseek.PatchSettings;

final class InstructionsHistory {

    private static final String ENTRY_SEPARATOR = ",";

    private static final String HASH_SEPARATOR = ":";

    private InstructionsHistory() {
    }

    static String including(String... texts) {
        return TextUtils.join(ENTRY_SEPARATOR, entries(texts));
    }

    static int lengthAtStartOf(String message) {
        int longest = 0;
        for (String entry : entries(CustomInstructions.saved())) {
            int length = Integer.parseInt(entry.substring(0, entry.indexOf(HASH_SEPARATOR)));
            if (length > longest && endsAt(message, length) && entry.equals(entry(message.substring(0, length)))) {
                longest = length;
            }
        }
        return longest;
    }

    private static boolean endsAt(String message, int length) {
        return message.length() == length || message.startsWith(CustomInstructions.SEPARATOR, length);
    }

    private static Set<String> entries(String... texts) {
        String history = PatchSettings.text(PatchSettings.CUSTOM_INSTRUCTIONS_HISTORY);
        Set<String> entries = new LinkedHashSet<>(List.of(history.split(ENTRY_SEPARATOR)));
        entries.remove("");
        for (String text : texts) {
            if (!text.isEmpty()) {
                entries.add(entry(text));
            }
        }
        return entries;
    }

    private static String entry(String text) {
        return text.length() + HASH_SEPARATOR + text.hashCode();
    }

}
