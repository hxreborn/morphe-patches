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
package app.hxreborn.extension.readera.progress;

import org.junit.Assert;
import org.junit.Test;

public class ProgressTextTest {

    private enum Mode {

        CLOCK, BATTERY, NONE

    }

    @Test
    public void batteryTextShowsWholePercent() {
        Assert.assertEquals("87%", ProgressText.batteryText(87, 100));
        Assert.assertEquals("50%", ProgressText.batteryText(127, 254));
    }

    @Test
    public void batteryTextFallsBackWhenLevelIsMissing() {
        Assert.assertEquals("--%", ProgressText.batteryText(-1, 100));
        Assert.assertEquals("--%", ProgressText.batteryText(50, 0));
    }

    @Test
    public void nextTickLandsOnTheMinuteBoundary() {
        Assert.assertEquals(60_000L, ProgressText.delayToNextMinute(120_000L));
        Assert.assertEquals(1_000L, ProgressText.delayToNextMinute(179_000L));
    }

    @Test
    public void choiceOfRecognizesOnlyTheNewModes() {
        Assert.assertEquals(ProgressChoices.CLOCK, ProgressChoices.choiceOf(Mode.CLOCK));
        Assert.assertEquals(ProgressChoices.BATTERY, ProgressChoices.choiceOf(Mode.BATTERY));
        Assert.assertEquals(-1, ProgressChoices.choiceOf(Mode.NONE));
        Assert.assertEquals(-1, ProgressChoices.choiceOf(null));
    }

    @Test
    public void labelsNameTheChoices() {
        Assert.assertEquals("Clock", ProgressChoices.label(ProgressChoices.CLOCK));
        Assert.assertEquals("Battery", ProgressChoices.label(ProgressChoices.BATTERY));
    }

}
