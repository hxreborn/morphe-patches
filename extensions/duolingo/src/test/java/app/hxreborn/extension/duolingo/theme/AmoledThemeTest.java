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
package app.hxreborn.extension.duolingo.theme;

import static org.junit.Assert.assertEquals;

import app.morphe.extension.shared.Utils;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

import app.hxreborn.extension.duolingo.PatchSettings;
import app.hxreborn.extension.duolingo.settings.EveryPatchApplied;

@RunWith(RobolectricTestRunner.class)
public final class AmoledThemeTest {

    private static final long STOCK_PAGE = 0xFF131F22L;

    private static final long STOCK_SCRIM = 0xCC131F22L;

    private static final long BLACK = 0xFF000000L;

    private static final long BLACK_SCRIM = 0xCC000000L;

    @Before
    public void startNewProcess() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        ReflectionHelpers.setStaticField(AmoledTheme.class, "blackPages", true);
    }

    private static void startWithSwitch(boolean enabled) {
        PatchSettings.setEnabled(PatchSettings.AMOLED_DARK_THEME_KEY, enabled);
        AmoledTheme.applyStoredChoice(RuntimeEnvironment.getApplication());
    }

    private static void assertColors(long page, long scrim) {
        assertEquals(page, AmoledTheme.pageColor(STOCK_PAGE));
        assertEquals((int) page, AmoledTheme.pageColor((int) STOCK_PAGE));
        assertEquals(scrim, AmoledTheme.scrimColor(STOCK_SCRIM));
    }

    @Test
    @Config(shadows = { EveryPatchApplied.class, LoadedStockNightColors.class })
    public void showsBlackPagesByDefault() {
        AmoledTheme.applyStoredChoice(RuntimeEnvironment.getApplication());

        assertColors(BLACK, BLACK_SCRIM);
    }

    @Test
    @Config(shadows = { EveryPatchApplied.class, LoadedStockNightColors.class })
    public void showsStockPagesWhenStartedWithSwitchOff() {
        startWithSwitch(false);

        assertColors(STOCK_PAGE, STOCK_SCRIM);
    }

    @Test
    @Config(shadows = { EveryPatchApplied.class, LoadedStockNightColors.class })
    public void keepsBlackPagesUntilRestart() {
        // given
        startWithSwitch(true);

        // when
        PatchSettings.setEnabled(PatchSettings.AMOLED_DARK_THEME_KEY, false);

        // then
        assertColors(BLACK, BLACK_SCRIM);
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsBlackPagesWhenStockColorsAreMissing() {
        startWithSwitch(false);

        assertColors(BLACK, BLACK_SCRIM);
    }

}
