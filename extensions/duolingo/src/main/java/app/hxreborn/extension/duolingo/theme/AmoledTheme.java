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

import android.content.Context;
import android.content.res.Configuration;

import app.hxreborn.extension.duolingo.PatchSettings;

@SuppressWarnings("unused")
public final class AmoledTheme {

    private static final long BLACK = 0xFF000000L;

    private static final long BLACK_SCRIM = 0xCC000000L;

    private static final int BLACK_INT = 0xFF000000;

    private static final long STOCK_PAGE = 0xFF131F22L;

    private static final long STOCK_SCRIM = 0xCC131F22L;

    private AmoledTheme() {
    }

    public static long pageColor(long original) {
        return (original == STOCK_PAGE && PatchSettings.isAmoledThemeEnabled()) ? BLACK : original;
    }

    public static long scrimColor(long original) {
        return (original == STOCK_SCRIM && PatchSettings.isAmoledThemeEnabled()) ? BLACK_SCRIM : original;
    }

    public static int pageColor(int original) {
        return (original == (int) STOCK_PAGE && PatchSettings.isAmoledThemeEnabled()) ? BLACK_INT : original;
    }

    public static Context withBlackPages(Context base) {
        if (!PatchSettings.isAmoledThemeEnabled()) {
            return base;
        }
        Configuration configuration = new Configuration();
        configuration.navigation = Configuration.NAVIGATION_WHEEL;
        return base.createConfigurationContext(configuration);
    }

}
