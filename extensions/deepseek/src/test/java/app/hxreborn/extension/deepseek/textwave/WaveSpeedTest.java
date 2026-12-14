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
package app.hxreborn.extension.deepseek.textwave;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class WaveSpeedTest {

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
    }

    @After
    public void resetPreferences() {
        PatchSettings.resetToDefaults();
    }

    @Test
    public void defaultToNormalWhenNothingIsSaved() {
        Assert.assertEquals(WaveSpeed.NORMAL, WaveSpeed.saved());
    }

    @Test
    public void defaultToNormalForAnUnknownKey() {
        Assert.assertEquals(WaveSpeed.NORMAL, WaveSpeed.fromKey("turbo"));
    }

    @Test
    public void defaultToNormalForAMissingKey() {
        Assert.assertEquals(WaveSpeed.NORMAL, WaveSpeed.fromKey(null));
    }

    @Test
    public void readBackEverySavedSpeed() {
        for (WaveSpeed speed : WaveSpeed.values()) {
            Assert.assertTrue(speed.save());

            Assert.assertEquals(speed, WaveSpeed.saved());
        }
    }

    @Test
    public void mapEveryKeyToItsSpeed() {
        for (WaveSpeed speed : WaveSpeed.values()) {
            Assert.assertEquals(speed, WaveSpeed.fromKey(speed.key()));
        }
    }

    @Test
    public void orderPeriodsFromSlowToFast() {
        Assert.assertTrue(WaveSpeed.SLOW.periodMs() > WaveSpeed.NORMAL.periodMs());
        Assert.assertTrue(WaveSpeed.NORMAL.periodMs() > WaveSpeed.FAST.periodMs());
    }

    @Test
    public void useTheSpecifiedPeriods() {
        Assert.assertEquals(4000L, WaveSpeed.SLOW.periodMs());
        Assert.assertEquals(2500L, WaveSpeed.NORMAL.periodMs());
        Assert.assertEquals(1600L, WaveSpeed.FAST.periodMs());
    }

    @Test
    public void returnToNormalAfterReset() {
        WaveSpeed.FAST.save();
        PatchSettings.resetToDefaults();

        Assert.assertEquals(WaveSpeed.NORMAL, WaveSpeed.saved());
    }

}
