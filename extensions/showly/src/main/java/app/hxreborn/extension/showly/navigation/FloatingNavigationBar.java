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
package app.hxreborn.extension.showly.navigation;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;

import app.hxreborn.extension.shared.glass.LabelsSetting;
import app.hxreborn.extension.showly.PatchSettings;

@SuppressWarnings("unused")
public final class FloatingNavigationBar {

    private static final int OPAQUE_ALPHA = 255;

    private static volatile Boolean enabledAtLaunch;

    private FloatingNavigationBar() {
    }

    static int glassMenuLayoutId() {
        return 0;
    }

    private static int unlabeledGlassMenuLayoutId() {
        return 0;
    }

    public static boolean isEnabled(Context context) {
        Boolean enabled = enabledAtLaunch;
        if (enabled == null) {
            enabled = PatchSettings.isFloatingNavigationBarEnabled(context);
            enabledAtLaunch = enabled;
        }
        return enabled;
    }

    public static int bottomMenuLayout(View menu, int stockLayout) {
        final Context context = menu.getContext();
        if (!isEnabled(context)) {
            return stockLayout;
        }
        return LabelsSetting.isShown(context) ? glassMenuLayoutId() : unlabeledGlassMenuLayoutId();
    }

    public static int blurStrengthDp(Context context) {
        return NavigationBarSetting.BLUR_RADIUS.read(context);
    }

    public static int tintAlpha(Context context) {
        return Math.round(
                NavigationBarSetting.OPACITY.read(context) * OPAQUE_ALPHA / (float) NavigationBarSetting.OPACITY.max());
    }

    public static SharedPreferences preferences(Context context) {
        return PatchSettings.preferences(context);
    }

    public static int labelsMode(Context context) {
        return LabelsSetting.mode(context).ordinal();
    }

}
