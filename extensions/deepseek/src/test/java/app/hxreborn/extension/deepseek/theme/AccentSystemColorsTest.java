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
package app.hxreborn.extension.deepseek.theme;

import android.app.Application;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public final class AccentSystemColorsTest {

    @Test
    public void readEveryStockToneFromTheSystemPalette() {
        Application application = RuntimeEnvironment.getApplication();
        long[] stockValues = {0xFF426EFEL, 0xFF507BF2L, 0xFF6799FEL, 0xFFDEEAFFL, 0xFFD3E2FFL, 0xFF283142L,
                0xFF33436BL};
        for (long stock : stockValues) {
            long expected = 0xFF000000L | (application.getColor(AccentColors.systemTone(stock)) & 0xFFFFFF);
            Assert.assertEquals(expected, AccentPreset.systemRecolor(stock, application, 34));
        }
    }

    @Test
    public void keepStockValuesWhenTheSdkPredatesSystemColors() {
        Application application = RuntimeEnvironment.getApplication();

        Assert.assertEquals(0xFF426EFEL, AccentPreset.systemRecolor(0xFF426EFEL, application, 30));
    }

}
