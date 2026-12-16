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

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public final class WhaleMotionTest {

    @Before
    @After
    public void resetLatch() {
        WhaleMotion.reset();
    }

    @Test
    public void stayStillAndKeepWaitingBeforeSettingsAreReady() {
        Assert.assertEquals(0, WhaleMotion.latch(false, true, "fast"));

        Assert.assertEquals(4000, WhaleMotion.latch(true, true, "fast"));
    }

    @Test
    public void latchThePeriodOnceSettingsAreReady() {
        Assert.assertEquals(10000, WhaleMotion.latch(true, true, "medium"));
    }

    @Test
    public void keepTheLatchedPeriodAfterTheSettingChanges() {
        WhaleMotion.latch(true, true, "fast");

        Assert.assertEquals(4000, WhaleMotion.latch(true, true, "slow"));
        Assert.assertEquals(4000, WhaleMotion.latch(true, false, "slow"));
    }

    @Test
    public void latchStillWhenTheSwitchIsOff() {
        Assert.assertEquals(0, WhaleMotion.latch(true, false, "fast"));

        Assert.assertEquals(0, WhaleMotion.latch(true, true, "fast"));
    }

}
