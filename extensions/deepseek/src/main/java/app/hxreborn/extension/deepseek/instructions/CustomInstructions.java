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
package app.hxreborn.extension.deepseek.instructions;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class CustomInstructions {

    static final int MAX_LENGTH = 2000;

    private static final String SEPARATOR = "\n\n";

    private CustomInstructions() {
    }

    public static String prefix(String prompt, Integer parentMessageId, String action) {
        if (prompt == null || parentMessageId != null || action != null) {
            return prompt;
        }
        String instructions = PatchSettings.activeText(PatchSettings.CUSTOM_INSTRUCTIONS);
        return instructions.isEmpty() ? prompt : instructions + SEPARATOR + prompt;
    }

    static String saved() {
        return PatchSettings.text(PatchSettings.CUSTOM_INSTRUCTIONS);
    }

    static boolean save(String typed) {
        String previous = saved();
        if (PatchSettings.setText(PatchSettings.CUSTOM_INSTRUCTIONS, normalize(typed))) {
            return true;
        }
        PatchSettings.setText(PatchSettings.CUSTOM_INSTRUCTIONS, previous);
        return false;
    }

    static String normalize(String typed) {
        String trimmed = typed.trim();
        return (trimmed.length() > MAX_LENGTH) ? trimmed.substring(0, MAX_LENGTH).trim() : trimmed;
    }

    static String summary(String saved) {
        return saved.replaceAll("\\s+", " ");
    }

}
