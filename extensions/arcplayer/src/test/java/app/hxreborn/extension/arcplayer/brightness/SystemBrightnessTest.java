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
package app.hxreborn.extension.arcplayer.brightness;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.provider.Settings;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public final class SystemBrightnessTest {

    private static final int EIGHT_BIT = 255;

    private static final int TWELVE_BIT = 4095;

    private static Context phoneWithMaximum(int maximum) {
        return new BrightnessContext(new BrightnessResources(1, maximum));
    }

    private static Context phoneWithoutMaximum() {
        return new BrightnessContext(new BrightnessResources(0, 0));
    }

    @Test
    public void keepsEveryLevelOfAnEightBitPhone() {
        final Context phone = phoneWithMaximum(EIGHT_BIT);
        for (int level = 0; level <= EIGHT_BIT; level++) {
            assertEquals(level, SystemBrightness.toHostScale(phone, level));
        }
    }

    @Test
    public void keepsEveryLevelOfAnEightBitPhoneThatReportsAHigherMaximum() {
        final Context phone = phoneWithMaximum(TWELVE_BIT);
        for (int level = 0; level <= EIGHT_BIT; level++) {
            assertEquals(level, SystemBrightness.toHostScale(phone, level));
        }
    }

    @Test
    public void scalesLevelsAboveTheHostMaximum() {
        final Context phone = phoneWithMaximum(TWELVE_BIT);
        assertEquals(17, SystemBrightness.toHostScale(phone, EIGHT_BIT + 1));
        assertEquals(64, SystemBrightness.toHostScale(phone, 1024));
        assertEquals(EIGHT_BIT, SystemBrightness.toHostScale(phone, TWELVE_BIT));
    }

    @Test
    public void scalesEveryLevelWhenFullBrightnessIsHigher() {
        assertEquals(1, SystemBrightness.toHostScale(1, TWELVE_BIT, TWELVE_BIT));
        assertEquals(13, SystemBrightness.toHostScale(200, TWELVE_BIT, TWELVE_BIT));
        assertEquals(EIGHT_BIT, SystemBrightness.toHostScale(TWELVE_BIT, TWELVE_BIT, TWELVE_BIT));
    }

    @Test
    public void prefersFullBrightnessOverTheReportedMaximum() {
        assertEquals(64, SystemBrightness.toHostScale(1024, TWELVE_BIT, EIGHT_BIT));
    }

    @Test
    public void keepsLevelsAboveTheReportedMaximum() {
        assertEquals(1024, SystemBrightness.toHostScale(phoneWithMaximum(EIGHT_BIT), 1024));
        assertEquals(5000, SystemBrightness.toHostScale(phoneWithMaximum(TWELVE_BIT), 5000));
        assertEquals(5000, SystemBrightness.toHostScale(5000, TWELVE_BIT, TWELVE_BIT));
    }

    @Test
    public void keepsLevelsWhenThePhoneReportsNoMaximum() {
        assertEquals(1024, SystemBrightness.toHostScale(phoneWithoutMaximum(), 1024));
        assertEquals(64, SystemBrightness.toHostScale(phoneWithoutMaximum(), 64));
    }

    @Test
    public void convertsHostLevelsToWindowBrightness() {
        assertEquals(0f, SystemBrightness.toWindowBrightness(0), 0f);
        assertEquals(0f, SystemBrightness.toWindowBrightness(1), 0f);
        assertEquals(0.5f, SystemBrightness.toWindowBrightness(128), 0f);
        assertEquals(1f, SystemBrightness.toWindowBrightness(EIGHT_BIT), 0f);
    }

    @Test
    public void startsAtHalfBrightnessWhenTheLevelIsOutOfRange() {
        assertEquals(0.5f, SystemBrightness.toWindowBrightness(-1), 0f);
        assertEquals(0.5f, SystemBrightness.toWindowBrightness(5000), 0f);
    }

    @Test
    public void readsTheStoredLevelAsWindowBrightness() {
        final Context phone = phoneWithMaximum(TWELVE_BIT);
        Settings.System.putInt(phone.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, TWELVE_BIT);
        assertEquals(1f, SystemBrightness.toWindowBrightness(phone), 0f);
    }

    private static final class BrightnessContext extends ContextWrapper {

        private final Resources resources;

        BrightnessContext(Resources resources) {
            super(RuntimeEnvironment.getApplication());
            this.resources = resources;
        }

        @Override
        public Resources getResources() {
            return this.resources;
        }

    }

    @SuppressWarnings("deprecation")
    private static final class BrightnessResources extends Resources {

        private final int maximumId;

        private final int maximum;

        BrightnessResources(int maximumId, int maximum) {
            super(Resources.getSystem().getAssets(), Resources.getSystem().getDisplayMetrics(),
                    Resources.getSystem().getConfiguration());
            this.maximumId = maximumId;
            this.maximum = maximum;
        }

        @Override
        public int getIdentifier(String name, String defType, String defPackage) {
            return "config_screenBrightnessSettingMaximum".equals(name) ? this.maximumId : 0;
        }

        @Override
        public int getInteger(int id) {
            if (id != this.maximumId) {
                throw new NotFoundException(Integer.toString(id));
            }
            return this.maximum;
        }

    }

}
