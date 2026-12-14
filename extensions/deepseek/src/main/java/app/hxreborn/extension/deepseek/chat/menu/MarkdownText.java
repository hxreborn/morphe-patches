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
package app.hxreborn.extension.deepseek.chat.menu;

import java.util.regex.Pattern;

final class MarkdownText {

    private static final Pattern CITATION = Pattern.compile("\\[citation:\\d+]");

    private static final Pattern OUTER_NEWLINES = Pattern.compile("^[\\r\\n]+|[\\r\\n]+$");

    private MarkdownText() {
    }

    static String forClipboard(String source) {
        if (source == null) {
            return "";
        }
        String withoutCitations = CITATION.matcher(source).replaceAll("");
        return OUTER_NEWLINES.matcher(withoutCitations).replaceAll("");
    }

}
