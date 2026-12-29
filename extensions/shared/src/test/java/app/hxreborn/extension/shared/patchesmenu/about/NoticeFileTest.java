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
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.Test;

public class NoticeFileTest {

    static final String MALFORMED = "Morphe NOTICE\n\n----\n\nMorphe text\n\n----\n\nCredits\n=======\n\n"
            + "Ported code\n-----------\n\n- Name without license, https://example.com\n  Summary.\n";

    private static final String NO_SUMMARY = "----\nMorphe text\n----\n\nCredits\n=======\n\nIdeas\n-----\n\n"
            + "- Name (GPLv3)\n- Other (GPLv3)\n  Summary.\n";

    private static final NoticeFile NOTICE = NoticeFile.parse(RepositoryFiles.NOTICE);

    private static List<String> describe(NoticeSection section) {
        List<String> entries = new ArrayList<>();
        for (NoticeEntry entry : section.entries) {
            entries.add(entry.name + " | " + entry.license + " | " + entry.link + " | " + entry.licenseLink + " | "
                    + entry.summary);
        }
        return entries;
    }

    @Test
    public void splitsTheMorpheNoticeIntoStyledParagraphs() {
        List<String> paragraphs = new ArrayList<>();
        for (TextParagraph paragraph : NOTICE.morpheNotice) {
            paragraphs.add(paragraph.style + " | " + paragraph.text);
        }

        Assertions.assertThat(paragraphs)
            .containsExactly("TITLE | Morphe NOTICE", "LINK | https://github.com/MorpheApp/morphe-patches",
                    "HEADING | GPLv3 Section 7b: Preservation of User Notices",
                    "BODY | All derivative works (source code and binaries) must include this NOTICE text and provide it "
                            + "to the software user.",
                    "BODY | Portions of this software are provided \"AS IS\" by the Morphe software project. Any express "
                            + "or implied warranties, including the implied warranties of merchantability and fitness for "
                            + "a particular purpose, are disclaimed.",
                    "HEADING | GPLv3 Section 7c: Prohibiting Misrepresentation of Origin",
                    "BODY | You are prohibited from misrepresenting the origin of the Program, and modified versions of "
                            + "the Program must be identified and marked in reasonable ways as different from the "
                            + "original version so as not to cause confusion regarding their origin.",
                    "HEADING | GPLv3 Section 7e: Declining Grant of Trademark Rights",
                    "BODY | This License does not grant any rights or permission under trademark law to use the name "
                            + "\"Morphe\" or any of the Program's trade names, trademarks, service marks, or logos.");
    }

    @Test
    public void listsTheCreditSectionsInOrder() {
        List<String> titles = new ArrayList<>();
        for (NoticeSection section : NOTICE.credits) {
            titles.add(section.title + " | " + section.stringName);
        }

        Assertions.assertThat(titles)
            .containsExactly("Ported code | hx_menu_notices_ported_code", "Libraries | hx_menu_notices_libraries",
                    "Artwork | hx_menu_notices_artwork");
    }

    @Test
    public void readsEveryPortedCodeEntry() {
        Assertions.assertThat(describe(NOTICE.credits.get(0)))
            .containsExactly(
                    "MorpheApp/morphe-patches | GPLv3 | https://github.com/MorpheApp/morphe-patches | null | "
                            + "GmsCore support and signature spoofing",
                    "MorpheApp/morphe-manager | GPLv3 | https://github.com/MorpheApp/morphe-manager | null | "
                            + "Changelog translation in the patches menu",
                    "hoo-dles/morphe-patches | GPLv3 | https://codeberg.org/hoodles/morphe-patches | null | "
                            + "Duolingo, iiec, Proton VPN and shared patches",
                    "Quantro100/Morphe-patches | GPLv3 | https://github.com/Quantro100/Morphe-patches | null | "
                            + "AliExpress patches",
                    "rushiranpise/morphe-patches | GPLv3 | https://github.com/rushiranpise/morphe-patches | null | "
                            + "MovieBox and Proton VPN patches",
                    "mirbyte/morphe-patches | GPLv3 | https://github.com/mirbyte/morphe-patches | null | "
                            + "TradingView brokers block, trading button and chart panel hooks",
                    "kiraio-moe/Lain-Patches | GPLv3 | https://github.com/kiraio-moe/Lain-Patches | null | iLovePDF patches",
                    "Paresh-Maheshwari/paresh-patches | GPLv3 | https://gitlab.com/Paresh-Maheshwari/paresh-patches | null | "
                            + "Proton VPN patches",
                    "ByteEVM | GPLv3 | null | null | Proton Mail free accounts limit patch",
                    "Aoife McCullough | GPLv3 | null | null | Proton Mail signature patch",
                    "L-JINBIN/ApkSignatureKillerEx | no license stated | https://github.com/L-JINBIN/ApkSignatureKillerEx"
                            + " | null | Signature check in the shared signature spoofing extension",
                    "Deekseep by lllucccian | GPLv3 | https://github.com/lllucccian/Deekseep | null | "
                            + "Parts of the DeepSeek Local API and ideas for the DeepSeek patches");
    }

    @Test
    public void readsLibrariesWithoutTheirIndentedNotices() {
        Assertions.assertThat(describe(NOTICE.credits.get(1)))
            .containsExactly(
                    "PNGJ | Apache-2.0 | http://hjg.com.ar/pngj/ | null | PNG reading and writing, bundled in the patches",
                    "aircompressor 0.27 | Apache-2.0 | https://github.com/airlift/aircompressor | null | "
                            + "Zstandard decompressor",
                    "Material Components for Android | Apache-2.0 | "
                            + "https://github.com/material-components/material-components-android | null | "
                            + "Loading indicator animation and shapes",
                    "Material Symbols | Apache-2.0 | https://github.com/google/material-design-icons | null | "
                            + "Icons in Network Analyzer, Viber and TradingView");
    }

    @Test
    public void keepsTheLicenseLinkOfTheLogoCredit() {
        Assertions.assertThat(describe(NOTICE.credits.get(2)))
            .containsExactly(
                    "GPLv3 logo by Christian Cadena | CC BY 3.0 | https://www.gnu.org/graphics/license-logos.html | "
                            + "https://creativecommons.org/licenses/by/3.0/ | "
                            + "GPLv3 logo on the License page, recolored to match each app");
    }

    @Test
    public void stopsBeforeTheRepositoryFiles() {
        for (NoticeSection section : NOTICE.credits) {
            for (NoticeEntry entry : section.entries) {
                Assertions.assertThat(Arrays.asList("Fredoka", "README pictures and icons")).doesNotContain(entry.name);
            }
        }
    }

    @Test
    public void rejectsAnEntryWithoutALicense() {
        Assertions.assertThatThrownBy(() -> NoticeFile.parse(MALFORMED))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Name without license");
    }

    @Test
    public void rejectsAnEntryWithoutASummary() {
        Assertions.assertThatThrownBy(() -> NoticeFile.parse(NO_SUMMARY))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("no summary line");
    }

    @Test
    public void rejectsANoticeWithoutTheMorpheText() {
        Assertions.assertThatThrownBy(() -> NoticeFile.parse("Credits\n=======\n"))
            .isInstanceOf(IllegalArgumentException.class);
    }

}
