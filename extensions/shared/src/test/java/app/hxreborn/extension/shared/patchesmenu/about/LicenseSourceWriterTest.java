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

public class LicenseSourceWriterTest {

    private static List<String> describeParagraphs(List<TextParagraph> paragraphs) {
        List<String> described = new ArrayList<>();
        for (TextParagraph paragraph : paragraphs) {
            described.add(paragraph.style + " | " + paragraph.text);
        }
        return described;
    }

    private static List<String> describeSections(List<NoticeSection> sections) {
        List<String> described = new ArrayList<>();
        for (NoticeSection section : sections) {
            for (NoticeEntry entry : section.entries) {
                described.add(section.title + " | " + section.stringName + " | " + entry.name + " | " + entry.license
                        + " | " + entry.link + " | " + entry.licenseLink + " | " + entry.summary);
            }
        }
        return described;
    }

    @Test
    public void generatedLicenseTextMatchesTheRepositoryLicense() {
        Assertions.assertThat(describeParagraphs(LicenseText.PARAGRAPHS))
            .isEqualTo(describeParagraphs(LicenseReflow.paragraphs(RepositoryFiles.LICENSE)));
    }

    @Test
    public void generatedNoticeEntriesMatchTheRepositoryNotice() {
        NoticeFile notice = NoticeFile.parse(RepositoryFiles.NOTICE);

        Assertions.assertThat(describeParagraphs(NoticeEntries.MORPHE))
            .isEqualTo(describeParagraphs(notice.morpheNotice));
        Assertions.assertThat(describeSections(NoticeEntries.SECTIONS)).isEqualTo(describeSections(notice.credits));
    }

    @Test
    public void everySectionHasAMenuStringInEachLanguage() {
        for (String strings : RepositoryFiles.MENU_STRINGS) {
            for (NoticeSection section : NoticeEntries.SECTIONS) {
                Assertions.assertThat(strings).contains("<string name=\"" + section.stringName + "\">");
            }
        }
    }

    @Test
    public void escapesQuotesBackslashesLineBreaksAndNonAsciiCharacters() {
        Assertions.assertThat(LicenseSourceWriter.literal("\"a\\b\nc©")).isEqualTo("\"\\\"a\\\\b\\nc\\u00a9\"");
    }

    @Test
    public void writesNullForAnEntryWithoutALink() {
        Assertions.assertThat(LicenseSourceWriter.literal(null)).isEqualTo("null");
    }

    @Test
    public void rejectsANoticeWithAMalformedCredit() {
        Assertions.assertThatThrownBy(() -> LicenseSourceWriter.noticeEntries(NoticeFileTest.MALFORMED))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Name without license");
    }

}
