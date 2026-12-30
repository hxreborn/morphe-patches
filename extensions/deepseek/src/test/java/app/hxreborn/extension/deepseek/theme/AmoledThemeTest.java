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

    private static final long STOCK_SETTINGS_PAGE = 0xFF1E1E1E00000000L;

    private static final long STOCK_SETTINGS_CARD = 0xFF29292900000000L;

    private static final long LIGHT_SURFACE = 0xFFFFFFFF00000000L;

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

    @Test
    @Config(shadows = AppliedAmoledTheme.class)
    public void replaceStockSettingsColors() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertEquals(COMPOSE_BLACK, AmoledTheme.settingsPage(STOCK_SETTINGS_PAGE));
        Assert.assertEquals(STOCK_SETTINGS_PAGE, AmoledTheme.settingsCard(STOCK_SETTINGS_CARD));
    }

    @Test
    @Config(shadows = AppliedAmoledTheme.class)
    public void keepLightSettingsColors() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertEquals(LIGHT_SURFACE, AmoledTheme.settingsPage(LIGHT_SURFACE));
        Assert.assertEquals(LIGHT_SURFACE, AmoledTheme.settingsCard(LIGHT_SURFACE));
    }

    @Test
    @Config(shadows = AppliedAmoledTheme.class)
    public void keepStockSettingsColorsWhenTheSwitchIsOff() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.AMOLED_THEME, false);

        Assert.assertEquals(STOCK_SETTINGS_PAGE, AmoledTheme.settingsPage(STOCK_SETTINGS_PAGE));
        Assert.assertEquals(STOCK_SETTINGS_CARD, AmoledTheme.settingsCard(STOCK_SETTINGS_CARD));
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedAmoledTheme {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.AMOLED_THEME.equals(key)) ? key : null;
        }

    }

}
