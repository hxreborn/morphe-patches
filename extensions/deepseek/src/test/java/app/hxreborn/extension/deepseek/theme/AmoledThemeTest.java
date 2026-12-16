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
package app.hxreborn.extension.deepseek.theme;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class AmoledThemeTest {

    private static final long STOCK_DARK_BACKGROUND = 0xFF0F0F0F00000000L;

    private static final long COMPOSE_BLACK = 0xFF00000000000000L;

    @After
    public void resetPreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
    }

    @Test
    public void keepStockBackgroundWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertEquals(STOCK_DARK_BACKGROUND, AmoledTheme.background(STOCK_DARK_BACKGROUND));
    }

    @Test
    @Config(shadows = AppliedAmoledTheme.class)
    public void returnComposeBlackWhenThePatchIsApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertEquals(COMPOSE_BLACK, AmoledTheme.background(STOCK_DARK_BACKGROUND));
    }

    @Test
    @Config(shadows = AppliedAmoledTheme.class)
    public void keepStockBackgroundWhenTheSwitchIsOff() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.AMOLED_THEME, false);

        Assert.assertEquals(STOCK_DARK_BACKGROUND, AmoledTheme.background(STOCK_DARK_BACKGROUND));
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedAmoledTheme {

        @Implementation
        protected static boolean amoledTheme() {
            return true;
        }

    }

}
