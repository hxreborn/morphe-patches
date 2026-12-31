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
package hx.subtitles;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class SubtitleLanguage {

    public static final List<SubtitleLanguage> OFFERED = Collections.unmodifiableList(Arrays.asList(
            new SubtitleLanguage("en", "eng", "English"), new SubtitleLanguage("ar", "ara", "اَلْعَرَبِيَّةُ", "عربي"),
            new SubtitleLanguage("bn", "ben", "বাংলা"), new SubtitleLanguage("es", "spa", "Español"),
            new SubtitleLanguage("fa", "per", "فارسی"), new SubtitleLanguage("fil", "fil", "Filipino"),
            new SubtitleLanguage("fr", "fre", "Français"), new SubtitleLanguage("ha", "hau", "هَرْشٜن هَوْس", "Hausa"),
            new SubtitleLanguage("hi", "hin", "हिन्दी"),
            new SubtitleLanguage("in_id", "ind", "Indonesian", "Indonesia"), new SubtitleLanguage("ms", "may", "Malay"),
            new SubtitleLanguage("pa", "pan", "ਪੰਜਾਬੀ"), new SubtitleLanguage("pt", "por", "Português"),
            new SubtitleLanguage("ru", "rus", "Русский"), new SubtitleLanguage("sw", "swa", "Kiswahili"),
            new SubtitleLanguage("th", "tha", "ภาษาไทย"), new SubtitleLanguage("tr", "tur", "Türkçe"),
            new SubtitleLanguage("ur", "urd", "اُردُو"), new SubtitleLanguage("vi", "vie", "tiếng Việt"),
            new SubtitleLanguage("zh", "chi", "中文", "中文(简体)")));

    private static final String INDONESIAN = "in_id";

    private static final String SHORT_INDONESIAN = "in";

    public final String code;

    public final String name;

    public final String searchName;

    final String threeLetterCode;

    SubtitleLanguage(String code, String threeLetterCode, String name) {
        this(code, threeLetterCode, name, name);
    }

    SubtitleLanguage(String code, String threeLetterCode, String name, String searchName) {
        this.code = code;
        this.threeLetterCode = threeLetterCode;
        this.name = name;
        this.searchName = searchName;
    }

    public static SubtitleLanguage withCode(String code) {
        for (SubtitleLanguage language : OFFERED) {
            if (language.code.equals(code)) {
                return language;
            }
        }
        return null;
    }

    String shortCode() {
        return this.code.equals(INDONESIAN) ? SHORT_INDONESIAN : this.code;
    }

}
