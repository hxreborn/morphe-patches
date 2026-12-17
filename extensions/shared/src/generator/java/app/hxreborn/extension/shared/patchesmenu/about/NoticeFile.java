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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class NoticeFile {

    private static final String LINE_BREAK = "\n";

    private static final String SPACE = " ";

    private static final String STRING_NAME_SEPARATOR = "_";

    private static final String SECTION_STRING_PREFIX = "hx_menu_notices_";

    private static final String RULER = "----";

    private static final String CREDITS = "Credits";

    private static final String ENTRY_MARK = "- ";

    private static final String DETAIL_INDENT = "  ";

    private static final String LICENSE_LINK = "License: ";

    private static final String LINK_PREFIX = "https://";

    private static final String PERIOD = ".";

    private static final char TOP_LEVEL_UNDERLINE = '=';

    private static final char SECTION_UNDERLINE = '-';

    private static final int MIN_UNDERLINE_LENGTH = 3;

    private static final Pattern ENTRY = Pattern.compile("^- (.+) \\(([^()]+)\\)(?:, (\\S+))?$");

    final List<TextParagraph> morpheNotice;

    final List<NoticeSection> credits;

    private NoticeFile(List<TextParagraph> morpheNotice, List<NoticeSection> credits) {
        this.morpheNotice = Collections.unmodifiableList(morpheNotice);
        this.credits = Collections.unmodifiableList(credits);
    }

    static NoticeFile parse(String notice) {
        String[] lines = notice.split(LINE_BREAK, -1);
        return new NoticeFile(morpheNotice(lines), credits(lines));
    }

    private static List<TextParagraph> morpheNotice(String[] lines) {
        int start = indexOf(lines, RULER, 0);
        int end = indexOf(lines, RULER, start + 1);
        if (start < 0 || end < 0) {
            throw new IllegalArgumentException("NOTICE has no Morphe text between two rulers");
        }
        List<TextParagraph> paragraphs = new ArrayList<>();
        List<String> block = new ArrayList<>();
        for (int index = start + 1; index <= end; index++) {
            if (index < end && !lines[index].trim().isEmpty()) {
                block.add(lines[index].trim());
                continue;
            }
            if (!block.isEmpty() && !isRule(block)) {
                paragraphs.add(morpheParagraph(block, paragraphs.isEmpty()));
            }
            block = new ArrayList<>();
        }
        return paragraphs;
    }

    private static TextParagraph morpheParagraph(List<String> lines, boolean first) {
        String text = String.join(SPACE, lines);
        if (first) {
            return new TextParagraph(ParagraphStyle.TITLE, text);
        }
        if (lines.size() == 1 && text.startsWith(LINK_PREFIX)) {
            return new TextParagraph(ParagraphStyle.LINK, text);
        }
        if (lines.size() == 1 && !text.endsWith(PERIOD)) {
            return new TextParagraph(ParagraphStyle.HEADING, text);
        }
        return new TextParagraph(ParagraphStyle.BODY, text);
    }

    private static boolean isRule(List<String> lines) {
        return lines.size() == 1 && isUnderline(lines.get(0), TOP_LEVEL_UNDERLINE);
    }

    private static List<NoticeSection> credits(String[] lines) {
        int start = -1;
        for (int index = 0; index < lines.length && start < 0; index++) {
            if (lines[index].equals(CREDITS) && isUnderlined(lines, index, TOP_LEVEL_UNDERLINE)) {
                start = index + 2;
            }
        }
        if (start < 0) {
            throw new IllegalArgumentException("NOTICE has no Credits heading");
        }
        List<NoticeSection> sections = new ArrayList<>();
        String title = null;
        List<NoticeEntry> entries = new ArrayList<>();
        for (int index = start; index < lines.length; index++) {
            if (isUnderlined(lines, index, TOP_LEVEL_UNDERLINE)) {
                break;
            }
            if (isUnderlined(lines, index, SECTION_UNDERLINE)) {
                if (title != null) {
                    sections.add(section(title, entries));
                }
                title = lines[index];
                entries = new ArrayList<>();
                index++;
            } else if (lines[index].startsWith(ENTRY_MARK)) {
                if (title == null) {
                    throw new IllegalArgumentException("NOTICE credit outside a section: " + lines[index]);
                }
                entries.add(entry(lines, index));
            }
        }
        if (title != null) {
            sections.add(section(title, entries));
        }
        return sections;
    }

    private static NoticeSection section(String title, List<NoticeEntry> entries) {
        String words = title.toLowerCase(Locale.ROOT).replace(SPACE, STRING_NAME_SEPARATOR);
        return new NoticeSection(title, SECTION_STRING_PREFIX + words, entries);
    }

    private static NoticeEntry entry(String[] lines, int index) {
        Matcher header = ENTRY.matcher(lines[index]);
        if (!header.matches()) {
            throw new IllegalArgumentException("NOTICE credit is not \"- Name (license), link\": " + lines[index]);
        }
        if (!isDetail(lines, index + 1)) {
            throw new IllegalArgumentException("NOTICE credit has no summary line: " + lines[index]);
        }
        String summary = lines[index + 1].trim();
        if (summary.endsWith(PERIOD)) {
            summary = summary.substring(0, summary.length() - PERIOD.length());
        }
        String licenseLink = null;
        for (int detail = index + 2; isDetail(lines, detail); detail++) {
            String line = lines[detail].trim();
            if (line.startsWith(LICENSE_LINK)) {
                licenseLink = line.substring(LICENSE_LINK.length());
            }
        }
        return new NoticeEntry(header.group(1), header.group(2), header.group(3), licenseLink, summary);
    }

    private static boolean isDetail(String[] lines, int index) {
        return index < lines.length && lines[index].startsWith(DETAIL_INDENT) && !lines[index].trim().isEmpty();
    }

    private static boolean isUnderlined(String[] lines, int index, char mark) {
        return index + 1 < lines.length && !lines[index].trim().isEmpty() && isUnderline(lines[index + 1], mark);
    }

    private static boolean isUnderline(String line, char mark) {
        if (line.length() < MIN_UNDERLINE_LENGTH) {
            return false;
        }
        for (int position = 0; position < line.length(); position++) {
            if (line.charAt(position) != mark) {
                return false;
            }
        }
        return true;
    }

    private static int indexOf(String[] lines, String line, int from) {
        for (int index = Math.max(from, 0); index < lines.length; index++) {
            if (lines[index].equals(line)) {
                return index;
            }
        }
        return -1;
    }

}
