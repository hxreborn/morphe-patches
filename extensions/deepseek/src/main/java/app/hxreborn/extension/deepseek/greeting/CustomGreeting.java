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
package app.hxreborn.extension.deepseek.greeting;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class CustomGreeting {

    static final int MAX_LENGTH = 80;

    private CustomGreeting() {
    }

    public static String replace(String stock) {
        String custom = PatchSettings.activeText(PatchSettings.CUSTOM_GREETING);
        return custom.isEmpty() ? stock : custom;
    }

    public static String saved() {
        return PatchSettings.text(PatchSettings.CUSTOM_GREETING);
    }

    public static boolean save(String typed) {
        return PatchSettings.setText(PatchSettings.CUSTOM_GREETING, normalize(typed));
    }

    static String normalize(String typed) {
        String single = typed.replaceAll("\\s+", " ").trim();
        return (single.length() > MAX_LENGTH) ? single.substring(0, MAX_LENGTH).trim() : single;
    }

}
