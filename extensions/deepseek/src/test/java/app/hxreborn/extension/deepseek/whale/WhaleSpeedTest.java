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
package app.hxreborn.extension.deepseek.whale;

import org.junit.Assert;
import org.junit.Test;

public final class WhaleSpeedTest {

    @Test
    public void turnOnceEveryTwentySecondsWhenSlow() {
        Assert.assertEquals(20000, WhaleSpeed.periodMillis(true, "slow"));
    }

    @Test
    public void turnOnceEveryTenSecondsWhenMedium() {
        Assert.assertEquals(10000, WhaleSpeed.periodMillis(true, "medium"));
    }

    @Test
    public void turnOnceEveryFourSecondsWhenFast() {
        Assert.assertEquals(4000, WhaleSpeed.periodMillis(true, "fast"));
    }

    @Test
    public void fallBackToMediumWhenNothingIsSaved() {
        Assert.assertEquals(10000, WhaleSpeed.periodMillis(true, ""));
    }

    @Test
    public void fallBackToMediumForAnUnknownKey() {
        Assert.assertEquals(WhaleSpeed.MEDIUM, WhaleSpeed.fromKey("turbo"));
    }

    @Test
    public void fallBackToMediumForAMissingKey() {
        Assert.assertEquals(WhaleSpeed.MEDIUM, WhaleSpeed.fromKey(null));
    }

    @Test
    public void stayStillWhenInactive() {
        Assert.assertEquals(0, WhaleSpeed.periodMillis(false, "fast"));
    }

    @Test
    public void readEveryKeyBackToItsSpeed() {
        for (WhaleSpeed speed : WhaleSpeed.values()) {
            Assert.assertEquals(speed, WhaleSpeed.fromKey(speed.key()));
        }
    }

    @Test
    public void orderSpeedsFromSlowestToFastest() {
        int previous = Integer.MAX_VALUE;
        for (WhaleSpeed speed : WhaleSpeed.values()) {
            int period = WhaleSpeed.periodMillis(true, speed.key());
            Assert.assertTrue(period < previous);
            previous = period;
        }
    }

}
