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

import org.assertj.core.api.Assertions;
import org.junit.Test;

public final class SubtitleLinesTest {

    private static final SubtitleLines LINES = new SubtitleLines(Arrays.asList(new SubtitleLine(10_000, "First"),
            new SubtitleLine(20_000, "Second"), new SubtitleLine(30_000, "Third")));

    @Test
    public void delaysSubtitlesThatRunAhead() {
        Assertions.assertThat(LINES.delayFor(1, 23_500)).isEqualTo(-3_500);
    }

    @Test
    public void advancesSubtitlesThatRunLate() {
        Assertions.assertThat(LINES.delayFor(2, 26_750)).isEqualTo(3_250);
    }

    @Test
    public void theChosenDelayShowsTheLineAtTheCurrentPosition() {
        // given
        long position = 23_500;

        // when
        long delay = LINES.delayFor(1, position);

        // then
        Assertions.assertThat(LINES.indexAt(position + delay)).isEqualTo(1);
    }

    @Test
    public void findsTheLastLineStartedAtTheTime() {
        Assertions.assertThat(LINES.indexAt(29_999)).isEqualTo(1);
        Assertions.assertThat(LINES.indexAt(90_000)).isEqualTo(2);
    }

    @Test
    public void startsAtTheFirstLineBeforeAnyIsSpoken() {
        Assertions.assertThat(LINES.indexAt(500)).isZero();
    }

    @Test
    public void writesTheDelayInSecondsLikeTheHost() {
        Assertions.assertThat(SubtitleLines.delayText(-3_500)).isEqualTo("-3.5s");
        Assertions.assertThat(SubtitleLines.delayText(1_250)).isEqualTo("1.25s");
        Assertions.assertThat(SubtitleLines.delayText(0)).isEqualTo("0.0s");
    }

    @Test
    public void labelsEveryLine() {
        Assertions.assertThat(LINES.labels()).containsExactly("0:10  First", "0:20  Second", "0:30  Third");
    }

}
