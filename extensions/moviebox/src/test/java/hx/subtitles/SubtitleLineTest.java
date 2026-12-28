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

import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class SubtitleLineTest {

    @Test
    public void putsHoursInFrontOnlyWhenNeeded() {
        Assertions.assertThat(new SubtitleLine(754_321, "Hello").label()).isEqualTo("12:34  Hello");
        Assertions.assertThat(new SubtitleLine(3_723_000, "Hello").label()).isEqualTo("1:02:03  Hello");
    }

    @Test
    public void joinsRowsAndDropsMarkup() {
        // given
        String text = "{\\an8}<i>- Who is it?</i>\\N- It's\n me.";

        // when
        String label = new SubtitleLine(5_000, text).label();

        // then
        Assertions.assertThat(label).isEqualTo("0:05  - Who is it? - It's me.");
    }

    @Test
    public void keepsAWordWithMarkupInsideWhole() {
        Assertions.assertThat(new SubtitleLine(5_000, "un<i>believ</i>able<br/>news").label())
            .isEqualTo("0:05  unbelievable news");
    }

    @Test
    public void keepsTheTimeOfAnEmptyLine() {
        Assertions.assertThat(new SubtitleLine(5_000, "").label()).isEqualTo("0:05  ");
    }

}
