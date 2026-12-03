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
package app.hxreborn.extension.duolingo.theme;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;

import android.content.Context;
import android.content.res.Configuration;
import app.morphe.extension.shared.Utils;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.duolingo.PatchSettings;
import app.hxreborn.extension.duolingo.settings.AppliedPatches;
import app.hxreborn.extension.duolingo.settings.EveryPatchApplied;

@RunWith(RobolectricTestRunner.class)
public final class AmoledThemeTest {

    private static final long STOCK_PAGE = 0xFF131F22L;

    private static final long STOCK_CARD = 0xFF202F36L;

    private static final long BLACK = 0xFF000000L;

    private static final long STOCK_SCRIM = 0xCC131F22L;

    private static final long BLACK_SCRIM = 0xCC000000L;

    private static final int STOCK_PAGE_INT = 0xFF131F22;

    private static final int DAY_PAGE_INT = 0xFFFFFFFD;

    private static final int BLACK_INT = 0xFF000000;

    @Before
    public void useApplicationContext() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    private static void storeEnabled(boolean enabled) {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(AppliedPatches.AMOLED_DARK_THEME, enabled)
            .commit();
    }

    private static Context application() {
        return RuntimeEnvironment.getApplication();
    }

    @Test
    public void keepsStockColorsWhenPatchIsNotApplied() {
        storeEnabled(true);

        assertEquals(STOCK_PAGE, AmoledTheme.pageColor(STOCK_PAGE));
        assertEquals(STOCK_PAGE_INT, AmoledTheme.pageColor(STOCK_PAGE_INT));
        assertSame(application(), AmoledTheme.withBlackPages(application()));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void blackensStockPageAndScrimByDefault() {
        assertEquals(BLACK, AmoledTheme.pageColor(STOCK_PAGE));
        assertEquals(BLACK_INT, AmoledTheme.pageColor(STOCK_PAGE_INT));
        assertEquals(BLACK_SCRIM, AmoledTheme.scrimColor(STOCK_SCRIM));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void leavesOtherColorsAlone() {
        assertEquals(STOCK_CARD, AmoledTheme.pageColor(STOCK_CARD));
        assertEquals(DAY_PAGE_INT, AmoledTheme.pageColor(DAY_PAGE_INT));
        assertEquals(STOCK_PAGE, AmoledTheme.scrimColor(STOCK_PAGE));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsStockColorsWhenSwitchIsOff() {
        storeEnabled(false);

        assertEquals(STOCK_PAGE, AmoledTheme.pageColor(STOCK_PAGE));
        assertEquals(STOCK_PAGE_INT, AmoledTheme.pageColor(STOCK_PAGE_INT));
        assertEquals(STOCK_SCRIM, AmoledTheme.scrimColor(STOCK_SCRIM));
        assertSame(application(), AmoledTheme.withBlackPages(application()));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void addsWheelNavigationToTheContextWhenSwitchIsOn() {
        Context wrapped = AmoledTheme.withBlackPages(application());

        assertNotSame(application(), wrapped);
        assertEquals(Configuration.NAVIGATION_WHEEL, wrapped.getResources().getConfiguration().navigation);
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsTheContextConfigurationWhenAddingWheelNavigation() {
        Configuration original = application().getResources().getConfiguration();

        Configuration wrapped = AmoledTheme.withBlackPages(application()).getResources().getConfiguration();

        assertEquals(original.uiMode, wrapped.uiMode);
        assertEquals(original.getLocales(), wrapped.getLocales());
        assertEquals(original.screenWidthDp, wrapped.screenWidthDp);
    }

}
