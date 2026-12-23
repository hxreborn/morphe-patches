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
package app.hxreborn.extension.tradingview.navigation;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;

import app.hxreborn.extension.shared.glass.LabelsSetting;
import app.hxreborn.extension.tradingview.PatchSettings;
import app.hxreborn.extension.tradingview.settings.PatchSwitch;

@SuppressWarnings("unused")
public final class FloatingNavigationBar {

    private static final int SIDE_MARGIN_DP = 24;

    private static final int VERTICAL_MARGIN_DP = 8;

    private static final int OPAQUE_ALPHA = 255;

    private static final Set<View> RESERVED = Collections.newSetFromMap(new WeakHashMap<>());

    private FloatingNavigationBar() {
    }

    static int pillDrawableId() {
        return 0;
    }

    static int dividerId() {
        return 0;
    }

    static int overlayId() {
        return 0;
    }

    static int contentId() {
        return 0;
    }

    static int barHeightId() {
        return 0;
    }

    static int tabLayoutId() {
        return 0;
    }

    static int tabSpaceLayoutId() {
        return 0;
    }

    static int tabIconsId() {
        return 0;
    }

    static int tabTitlesId() {
        return 0;
    }

    public static boolean isEnabled() {
        return PatchSwitch.isOn(PatchSettings.FLOATING_NAVIGATION_BAR);
    }

    public static int blurStrengthDp(Context context) {
        return isEnabled() ? NavigationBarSetting.BLUR_RADIUS.read(context) : 0;
    }

    public static int tintAlpha(Context context) {
        if (!isEnabled()) {
            return OPAQUE_ALPHA;
        }
        return Math.round(
                NavigationBarSetting.OPACITY.read(context) * OPAQUE_ALPHA / (float) NavigationBarSetting.OPACITY.max());
    }

    public static SharedPreferences preferences(Context context) {
        return PatchSettings.preferences(context);
    }

    public static int labelsMode(Context context) {
        return LabelsSetting.mode(context).ordinal();
    }

    public static void attach(View bar) {
        if (!isEnabled()) {
            return;
        }
        bar.setBackground(bar.getContext().getDrawable(pillDrawableId()));
        hideTabSpacers(bar);
        bar.post(() -> floatOverContent(bar));
    }

    private static void hideTabSpacers(View bar) {
        if (!(bar instanceof ViewGroup row)) {
            return;
        }
        for (int index = 0; index < row.getChildCount(); index++) {
            View child = row.getChildAt(index);
            if (child.getClass() == View.class) {
                child.setVisibility(View.GONE);
            }
        }
    }

    public static void reserveSpace(View content) {
        if (content == null || !isEnabled() || !RESERVED.add(content)) {
            return;
        }
        if (content instanceof ViewGroup group) {
            group.setClipToPadding(false);
        }
        new BottomSpace(content).start();
    }

    public static int snackbarBottomInset(View snackbar, int systemInset) {
        if (!isEnabled() || !(snackbar.getParent() instanceof View parent)) {
            return systemInset;
        }
        View root = snackbar.getRootView();
        View overlay = root.findViewById(overlayId());
        if (overlay == null || !overlay.isShown() || !isInside(root.findViewById(contentId()), parent)) {
            return systemInset;
        }
        return Math.max(systemInset, topInWindow(parent) + parent.getHeight() - topInWindow(overlay));
    }

    private static boolean isInside(View container, View view) {
        ViewParent ancestor = view.getParent();
        while (ancestor != null && ancestor != container) {
            ancestor = ancestor.getParent();
        }
        return ancestor != null;
    }

    private static int topInWindow(View view) {
        int[] location = new int[2];
        view.getLocationInWindow(location);
        return location[1];
    }

    private static void floatOverContent(View bar) {
        if (!(bar.getParent() instanceof View glass) || !(glass.getParent() instanceof View overlay)
                || !(glass.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins)) {
            return;
        }
        float density = bar.getResources().getDisplayMetrics().density;
        int vertical = Math.round(VERTICAL_MARGIN_DP * density);
        if (margins.bottomMargin == vertical) {
            return;
        }
        int side = Math.round(SIDE_MARGIN_DP * density);
        margins.setMarginStart(side);
        margins.setMarginEnd(side);
        margins.topMargin = vertical;
        margins.bottomMargin = vertical;
        glass.setLayoutParams(margins);
        View divider = overlay.findViewById(dividerId());
        if (divider != null) {
            divider.setVisibility(View.GONE);
        }
        if (overlay.getParent() instanceof ViewGroup column && column.getParent() instanceof FrameLayout root) {
            column.removeView(overlay);
            root.addView(overlay, root.indexOfChild(column) + 1, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
            overlay.requestApplyInsets();
        }
    }

}
