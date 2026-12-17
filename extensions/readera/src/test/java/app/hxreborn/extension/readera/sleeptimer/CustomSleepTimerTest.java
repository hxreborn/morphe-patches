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
package app.hxreborn.extension.readera.sleeptimer;

import org.junit.Assert;
import org.junit.Test;

public class CustomSleepTimerTest {

    @Test
    public void savedMinutesInRangeOpenThePicker() {
        Assert.assertEquals(7, CustomSleepTimer.initialMinutes(7));
        Assert.assertEquals(CustomSleepTimer.MIN_MINUTES,
                CustomSleepTimer.initialMinutes(CustomSleepTimer.MIN_MINUTES));
        Assert.assertEquals(CustomSleepTimer.MAX_MINUTES,
                CustomSleepTimer.initialMinutes(CustomSleepTimer.MAX_MINUTES));
    }

    @Test
    public void turnedOffTimerOpensThePickerAtTheDefault() {
        Assert.assertEquals(CustomSleepTimer.DEFAULT_MINUTES, CustomSleepTimer.initialMinutes(0));
    }

    @Test
    public void outOfRangeMinutesOpenThePickerAtTheDefault() {
        Assert.assertEquals(CustomSleepTimer.DEFAULT_MINUTES, CustomSleepTimer.initialMinutes(-1));
        Assert.assertEquals(CustomSleepTimer.DEFAULT_MINUTES, CustomSleepTimer.initialMinutes(61));
    }

}
