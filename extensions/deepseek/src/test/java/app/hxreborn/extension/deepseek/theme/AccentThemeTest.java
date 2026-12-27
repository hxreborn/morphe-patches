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

import java.lang.reflect.Field;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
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
@Config(manifest = Config.NONE, sdk = 28, shadows = AccentThemeTest.AppliedCustomAccentColor.class)
public final class AccentThemeTest {

    private static final long STOCK_ACCENT = 0xFF426EFEL;

    private static final long TIMESTAMP_LIKE = 1_765_700_000_000L;

    private static final long VIOLET_SOLID = 0xFF7C4DFFL;

    @Before
    public void clearTheCachedPreset() throws ReflectiveOperationException {
        AppliedCustomAccentColor.applied = false;
        Field selected = AccentTheme.class.getDeclaredField("selected");
        selected.setAccessible(true);
        selected.set(null, null);
    }

    @After
    public void resetPreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
    }

    @Test
    public void passNonStockValuesThroughBeforeSettingsAreInitialized() {
        Assert.assertEquals(TIMESTAMP_LIKE, AccentTheme.accent(TIMESTAMP_LIKE));
    }

    @Test
    public void keepTheStockAccentWhenThePatchIsNotApplied() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertEquals(STOCK_ACCENT, AccentTheme.accent(STOCK_ACCENT));
    }

    @Test
    public void recolorTheStockAccentToTheSavedPreset() {
        AppliedCustomAccentColor.applied = true;
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        Assert.assertTrue(PatchSettings.setText(PatchSettings.ACCENT_COLOR, AccentPreset.VIOLET.id()));

        Assert.assertEquals(VIOLET_SOLID, AccentTheme.accent(STOCK_ACCENT));
    }

    @Test
    public void keepTheStockAccentWhenTheSavedPresetIsStockBlue() {
        AppliedCustomAccentColor.applied = true;
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        Assert.assertTrue(PatchSettings.setText(PatchSettings.ACCENT_COLOR, AccentPreset.STOCK_BLUE.id()));

        Assert.assertEquals(STOCK_ACCENT, AccentTheme.accent(STOCK_ACCENT));
    }

    @Test
    public void recolorThePackedStockAccentToTheSavedPreset() {
        AppliedCustomAccentColor.applied = true;
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        Assert.assertTrue(PatchSettings.setText(PatchSettings.ACCENT_COLOR, AccentPreset.VIOLET.id()));

        Assert.assertEquals(VIOLET_SOLID << 32, AccentTheme.accentPacked(STOCK_ACCENT << 32));
    }

    @Test
    public void keepPackedColorsOutsideSrgb() {
        AppliedCustomAccentColor.applied = true;
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        Assert.assertTrue(PatchSettings.setText(PatchSettings.ACCENT_COLOR, AccentPreset.VIOLET.id()));
        long otherColorSpace = (STOCK_ACCENT << 32) | 1L;

        Assert.assertEquals(otherColorSpace, AccentTheme.accentPacked(otherColorSpace));
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedCustomAccentColor {

        static boolean applied;

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (applied && AppliedPatches.CUSTOM_ACCENT_COLOR.equals(key)) ? key : null;
        }

    }

}
