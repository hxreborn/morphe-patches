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
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

final class LicenseReflow {

    private static final String LINE_BREAK = "\n";

    private static final String SPACE = " ";

    private static final Set<String> HEADINGS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("Preamble", "TERMS AND CONDITIONS", "END OF TERMS AND CONDITIONS")));

    private static final Pattern SECTION_HEADING = Pattern.compile("^\\d+\\. [^.]+\\.$");

    private LicenseReflow() {
    }

    static List<TextParagraph> paragraphs(String license) {
        List<TextParagraph> paragraphs = new ArrayList<>();
        List<String> block = new ArrayList<>();
        for (String line : (license + LINE_BREAK).split(LINE_BREAK, -1)) {
            if (!line.trim().isEmpty()) {
                block.add(line.trim());
                continue;
            }
            if (!block.isEmpty()) {
                paragraphs.add(paragraph(block, paragraphs.isEmpty()));
                block = new ArrayList<>();
            }
        }
        return paragraphs;
    }

    private static TextParagraph paragraph(List<String> lines, boolean first) {
        if (first) {
            return new TextParagraph(ParagraphStyle.TITLE, String.join(LINE_BREAK, lines));
        }
        String text = String.join(SPACE, lines);
        boolean heading = HEADINGS.contains(text) || (lines.size() == 1 && SECTION_HEADING.matcher(text).matches());
        return new TextParagraph(heading ? ParagraphStyle.HEADING : ParagraphStyle.BODY, text);
    }

}
