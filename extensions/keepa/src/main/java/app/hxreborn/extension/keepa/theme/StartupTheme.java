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
package app.hxreborn.extension.keepa.theme;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.os.Build;

import app.hxreborn.extension.keepa.PatchSettings;
import app.hxreborn.extension.keepa.settings.AppliedPatches;

@SuppressWarnings("unused")
public final class StartupTheme {

    private StartupTheme() {
    }

    public static int select(Activity activity, int theme) {
        selectLaunchScreen(activity);
        return (isSelected(activity) && theme == appTheme()) ? blackTheme() : theme;
    }

    public static void selectLaunchScreen(Activity activity) {
        if (AppliedPatches.isApplied(AppliedPatches.AMOLED_THEME) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            activity.getSplashScreen()
                .setSplashScreenTheme(isSelected(activity) ? Resources.ID_NULL : stockSplashStyle());
        }
    }

    static boolean isSelected(Context context) {
        return AppliedPatches.isApplied(AppliedPatches.AMOLED_THEME)
                && PatchSettings.isEnabled(context, PatchSettings.AMOLED_THEME);
    }

    private static int appTheme() {
        return 0;
    }

    private static int blackTheme() {
        return 0;
    }

    private static int stockSplashStyle() {
        return 0;
    }

}
