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
package app.hxreborn.extension.faststlviewer.systembars;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Insets;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;

@SuppressWarnings({ "unused", "deprecation" })
public final class SystemBars {

    private static final String PREFERENCES = "hx_faststlviewer";

    private static final String FULL_SCREEN_KEY = "full_screen";

    private static final int HIDDEN_BAR_FLAGS = View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;

    private SystemBars() {
    }

    public static boolean isFullScreen(Activity activity) {
        return preferences(activity).getBoolean(FULL_SCREEN_KEY, false);
    }

    public static boolean toggleFullScreen(Activity activity) {
        boolean fullScreen = !isFullScreen(activity);
        preferences(activity).edit().putBoolean(FULL_SCREEN_KEY, fullScreen).apply();
        return fullScreen;
    }

    public static boolean keepVisible(Activity activity) {
        activity.findViewById(android.R.id.content).setOnApplyWindowInsetsListener(SystemBars::placeBelowStatusBar);
        if (isFullScreen(activity)) {
            return false;
        }
        show(activity.getWindow());
        return true;
    }

    private static SharedPreferences preferences(Activity activity) {
        return activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private static void show(Window window) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.getInsetsController().show(WindowInsets.Type.systemBars());
            return;
        }
        View decorView = window.getDecorView();
        decorView.setSystemUiVisibility(decorView.getSystemUiVisibility() & ~HIDDEN_BAR_FLAGS);
    }

    private static WindowInsets placeBelowStatusBar(View content, WindowInsets insets) {
        int statusBarHeight = statusBarHeight(insets);
        ViewGroup.MarginLayoutParams layoutParams = (ViewGroup.MarginLayoutParams) content.getLayoutParams();
        if (layoutParams.topMargin != statusBarHeight) {
            layoutParams.topMargin = statusBarHeight;
            content.setLayoutParams(layoutParams);
        }
        return withoutStatusBar(insets);
    }

    private static int statusBarHeight(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return insets.getInsets(WindowInsets.Type.statusBars()).top;
        }
        return insets.getSystemWindowInsetTop();
    }

    private static WindowInsets withoutStatusBar(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return new WindowInsets.Builder(insets).setInsets(WindowInsets.Type.statusBars(), Insets.NONE).build();
        }
        return insets.replaceSystemWindowInsets(insets.getSystemWindowInsetLeft(), 0,
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
    }

}
