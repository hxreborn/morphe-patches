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
package app.hxreborn.extension.deepseek.localapi.openai;

import java.util.List;

import org.junit.Assert;
import org.junit.Test;

public final class StopTextCutterTest {

    private StopTextCutter cutter = new StopTextCutter(List.of("END", "stop"));

    @Test
    public void cutsBeforeStopText() {
        Assert.assertEquals("one ", this.cutter.append("one END two"));
        Assert.assertTrue(this.cutter.hasMatched());
    }

    @Test
    public void cutsBeforeFirstOfSeveralStopTexts() {
        Assert.assertEquals("one ", this.cutter.append("one stop two END"));
    }

    @Test
    public void returnsNothingAfterMatch() {
        this.cutter.append("END");

        Assert.assertEquals("", this.cutter.append("more"));
        Assert.assertEquals("", this.cutter.finish());
    }

    @Test
    public void holdsPossibleStart() {
        Assert.assertEquals("one ", this.cutter.append("one EN"));
        Assert.assertEquals("ENx", this.cutter.append("x"));
        Assert.assertFalse(this.cutter.hasMatched());
    }

    @Test
    public void releasesHeldTextAtEnd() {
        this.cutter.append("one st");

        Assert.assertEquals("st", this.cutter.finish());
        Assert.assertFalse(this.cutter.hasMatched());
    }

    @Test
    public void cutsAtSamePlaceForEverySplit() {
        String text = "abcde";
        for (int split = 0; split <= text.length(); split++) {
            this.cutter = new StopTextCutter(List.of("bcd", "c", "bc"));

            String cut = this.cutter.append(text.substring(0, split)) + this.cutter.append(text.substring(split));

            Assert.assertEquals("Split at " + split, "a", cut);
        }
    }

    @Test
    public void passesTextThroughWithoutStopTexts() {
        this.cutter = new StopTextCutter(List.of());

        Assert.assertEquals("one END", this.cutter.append("one END"));
        Assert.assertEquals("", this.cutter.finish());
    }

}
