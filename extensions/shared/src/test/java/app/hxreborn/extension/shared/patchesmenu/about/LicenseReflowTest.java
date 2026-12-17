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
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.Test;

public class LicenseReflowTest {

    private static final List<TextParagraph> PARAGRAPHS = LicenseReflow.paragraphs(RepositoryFiles.LICENSE);

    private static String collapse(String text) {
        return text.trim().replaceAll("\\s+", " ");
    }

    @Test
    public void marksTheTitleSectionsAndEndAsHeadings() {
        List<String> headings = new ArrayList<>();
        for (TextParagraph paragraph : PARAGRAPHS) {
            if (paragraph.style != ParagraphStyle.BODY) {
                headings.add(paragraph.text);
            }
        }

        Assertions.assertThat(headings).hasSize(22);
        Assertions.assertThat(PARAGRAPHS.get(0).style).isEqualTo(ParagraphStyle.TITLE);
        Assertions.assertThat(headings.get(0)).isEqualTo("GNU GENERAL PUBLIC LICENSE\nVersion 3, 29 June 2007");
        Assertions.assertThat(headings.subList(1, 4))
            .containsExactly("Preamble", "TERMS AND CONDITIONS", "0. Definitions.");
        Assertions.assertThat(headings.get(20)).isEqualTo("17. Interpretation of Sections 15 and 16.");
        Assertions.assertThat(headings.get(21)).isEqualTo("END OF TERMS AND CONDITIONS");
    }

    @Test
    public void joinsHardLineBreaksWithinAParagraph() {
        Assertions.assertThat(PARAGRAPHS.get(1).text)
            .isEqualTo("Copyright (C) 2007 Free Software Foundation, Inc. "
                    + "<https://fsf.org/> Everyone is permitted to copy and distribute verbatim copies of this license "
                    + "document, but changing it is not allowed.");
    }

    @Test
    public void keepsEveryWordInOrder() {
        StringBuilder joined = new StringBuilder();
        for (TextParagraph paragraph : PARAGRAPHS) {
            joined.append(paragraph.text).append(' ');
        }

        Assertions.assertThat(collapse(joined.toString())).isEqualTo(collapse(RepositoryFiles.LICENSE));
    }

}
