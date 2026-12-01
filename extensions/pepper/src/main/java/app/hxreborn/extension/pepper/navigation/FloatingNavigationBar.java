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
package app.hxreborn.extension.pepper.navigation;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import app.hxreborn.extension.pepper.PatchSettings;
import app.hxreborn.extension.shared.glass.LabelsSetting;

@SuppressWarnings("unused")
public final class FloatingNavigationBar {

    static final String ENABLED_KEY = "floating_navigation_bar";

    private static final int OPAQUE_ALPHA = 255;

    private static final int BOTTOM_GAP_DP = 8;

    private static volatile Boolean enabledAtLaunch;

    private FloatingNavigationBar() {
    }

    static int glassMainLayoutId() {
        return 0;
    }

    static boolean isEnabledInSettings(Context context) {
        return preferences(context).getBoolean(ENABLED_KEY, true);
    }

    static void setEnabledInSettings(Context context, boolean enabled) {
        preferences(context).edit().putBoolean(ENABLED_KEY, enabled).apply();
    }

    static boolean isEnabled(Context context) {
        Boolean enabled = enabledAtLaunch;
        if (enabled == null) {
            enabled = isEnabledInSettings(context);
            enabledAtLaunch = enabled;
        }
        return enabled;
    }

    public static int mainLayout(Context context, int stockLayout) {
        return isEnabled(context) ? glassMainLayoutId() : stockLayout;
    }

    private static int contentId() {
        return 0;
    }

    public static SharedPreferences preferences(Context context) {
        return PatchSettings.preferences(context);
    }

    public static int blurStrengthDp(Context context) {
        return NavigationBarSetting.BLUR_RADIUS.read(context);
    }

    public static int tintAlpha(Context context) {
        return Math.round(
                NavigationBarSetting.OPACITY.read(context) * OPAQUE_ALPHA / (float) NavigationBarSetting.OPACITY.max());
    }

    public static int labelsMode(Context context) {
        return LabelsSetting.mode(context).ordinal();
    }

    public static void attach(View navigation) {
        if (!isEnabled(navigation.getContext())) {
            return;
        }
        if (!(navigation.getParent() instanceof View bar)
                || !(bar.getLayoutParams() instanceof ViewGroup.MarginLayoutParams baseMargins)) {
            return;
        }
        enforceNavigationBarContrast(navigation.getContext());
        final int paddingBottom = navigation.getPaddingBottom();
        final int sideMargin = baseMargins.getMarginStart();
        final int gap = Math.round(BOTTOM_GAP_DP * navigation.getResources().getDisplayMetrics().density);
        navigation.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), paddingBottom);
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) bar.getLayoutParams();
            final int left = sideMargin + insets.getSystemWindowInsetLeft();
            final int right = sideMargin + insets.getSystemWindowInsetRight();
            final boolean rtl = bar.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            final int bottom = insets.getSystemWindowInsetBottom() + gap;
            if (margins.leftMargin != left || margins.rightMargin != right || margins.bottomMargin != bottom) {
                margins.setMargins(left, margins.topMargin, right, bottom);
                margins.setMarginStart(rtl ? right : left);
                margins.setMarginEnd(rtl ? left : right);
                bar.setLayoutParams(margins);
            }
            return insets;
        });
        navigation.requestApplyInsets();
        if (navigation.getRootView().findViewById(contentId()) instanceof ViewGroup content) {
            navigation.getViewTreeObserver().addOnGlobalLayoutListener(new BottomSpace(bar, content, gap));
        }
    }

    private static void enforceNavigationBarContrast(Context context) {
        final Window window = windowOf(context);
        if (window != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.setNavigationBarContrastEnforced(true);
        }
    }

    static Window windowOf(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper wrapper) {
            if (current instanceof Activity activity) {
                return activity.getWindow();
            }
            current = wrapper.getBaseContext();
        }
        return null;
    }

}
