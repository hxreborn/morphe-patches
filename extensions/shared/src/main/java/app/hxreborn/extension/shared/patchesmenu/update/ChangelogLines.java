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

package app.hxreborn.extension.shared.patchesmenu.update;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ChangelogLines {

    private static final Pattern VERSION_HEADING = Pattern.compile("^#{1,2} \\[([^\\]]+)\\]");

    private static final Pattern HEADING_DATE = Pattern.compile("\\((\\d{4}-\\d{2}-\\d{2})\\)\\s*$");

    private static final Pattern COMMIT_LINK = Pattern
        .compile(" \\(\\[([0-9a-f]{7,40})\\]\\([^)]*/commit/([0-9a-f]{7,40})\\)\\)(?:, closes .*)?$");

    private static final String SECTION_PREFIX = "### ";

    private static final String ENTRY_PREFIX = "* ";

    private static final char BYTE_ORDER_MARK = '\uFEFF';

    private ChangelogLines() {
    }

    static String withoutByteOrderMark(String line) {
        if (!line.isEmpty() && line.charAt(0) == BYTE_ORDER_MARK) {
            return line.substring(1);
        }
        return line;
    }

    static String headingVersion(String line) {
        Matcher heading = VERSION_HEADING.matcher(line);
        return heading.find() ? heading.group(1) : null;
    }

    static String headingDate(String line) {
        Matcher date = HEADING_DATE.matcher(line);
        return date.find() ? date.group(1) : null;
    }

    static boolean isSection(String line) {
        return line.startsWith(SECTION_PREFIX);
    }

    static ChangeType sectionType(String line) {
        switch (line.substring(SECTION_PREFIX.length()).trim()) {
            case "New Features":
                return ChangeType.NEW;
            case "Bug Fixes":
            case "Improvements":
                return ChangeType.FIX;
            case "Updated App Support":
                return ChangeType.BUMP;
            default:
                return null;
        }
    }

    static boolean isEntry(String line) {
        return line.startsWith(ENTRY_PREFIX);
    }

    static EntryLine entry(String line) {
        String body = line.substring(ENTRY_PREFIX.length());
        Matcher commit = COMMIT_LINK.matcher(body);
        if (!commit.find()) {
            return new EntryLine(body, null);
        }
        return new EntryLine(body.substring(0, commit.start()), commit.group(2));
    }

}
