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

import android.app.Application;
import android.os.Build;

import app.hxreborn.extension.duolingo.PatchSettings;
import app.hxreborn.extension.duolingo.settings.AppliedPatches;

@SuppressWarnings("unused")
public final class AmoledTheme {

    private static final long BLACK = 0xFF000000L;

    private static final long BLACK_SCRIM = 0xCC000000L;

    private static volatile boolean blackPages = true;

    private AmoledTheme() {
    }

    public static void applyStoredChoice(Application application) {
        if (!AppliedPatches.isApplied("amoledDarkTheme") || PatchSettings.isAmoledThemeEnabled()) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && StockNightColors.addTo(application)) {
            blackPages = false;
        }
    }

    public static long pageColor(long original) {
        return blackPages ? BLACK : original;
    }

    public static int pageColor(int original) {
        return blackPages ? (int) BLACK : original;
    }

    public static long scrimColor(long original) {
        return blackPages ? BLACK_SCRIM : original;
    }

}
