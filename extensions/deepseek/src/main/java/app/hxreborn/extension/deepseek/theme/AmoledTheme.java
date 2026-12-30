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

import android.app.Activity;
import android.content.res.Resources;
import android.os.Build;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class AmoledTheme {

    private static final long COMPOSE_BLACK = 0xFF00000000000000L;

    private static final long SETTINGS_PAGE = 0xFF1E1E1E00000000L;

    private static final long SETTINGS_CARD = 0xFF29292900000000L;

    private static final long BLACK_PAGE_CARD = 0xFF1E1E1E00000000L;

    private AmoledTheme() {
    }

    public static long background(long color) {
        return PatchSettings.amoledTheme() ? COMPOSE_BLACK : color;
    }

    public static long settingsPage(long color) {
        return (color == SETTINGS_PAGE && PatchSettings.amoledTheme()) ? COMPOSE_BLACK : color;
    }

    public static long settingsCard(long color) {
        return (color == SETTINGS_CARD && PatchSettings.amoledTheme()) ? BLACK_PAGE_CARD : color;
    }

    public static void selectLaunchScreen(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            activity.getSplashScreen()
                .setSplashScreenTheme(PatchSettings.amoledTheme() ? Resources.ID_NULL : stockSplashStyle());
        }
    }

    private static int stockSplashStyle() {
        return 0;
    }

}
