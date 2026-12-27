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

import android.os.Build;
import android.view.DisplayCutout;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import app.hxreborn.extension.shared.patchesmenu.MenuLayout;

public final class KeepaScreen {

    private final KeepaViews views;

    private final View header;

    private final ScrollView scroll;

    private final View bottomButton;

    public KeepaScreen(KeepaViews views, View header, ScrollView scroll, View bottomButton) {
        this.views = views;
        this.header = header;
        this.scroll = scroll;
        this.bottomButton = bottomButton;
    }

    public View createContent() {
        this.scroll.setFillViewport(true);
        final LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, this.views.dp(KeepaViews.BUTTON_HEIGHT_DP));
        final int gutter = this.views.dp(KeepaViews.GUTTER_DP);
        buttonParams.setMargins(gutter, gutter, gutter, gutter);
        this.bottomButton.setLayoutParams(buttonParams);

        final LinearLayout screen = MenuLayout.createColumn(this.views.activity);
        screen.addView(this.header);
        MenuLayout.addWeightedContent(screen, this.scroll);
        screen.addView(this.bottomButton);
        screen.setBackgroundColor(ScreenBackground.color(this.views.activity));
        screen.setOnApplyWindowInsetsListener(KeepaScreen::applySystemBarInsets);
        return screen;
    }

    @SuppressWarnings("deprecation")
    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        int left = insets.getSystemWindowInsetLeft();
        int top = insets.getSystemWindowInsetTop();
        int right = insets.getSystemWindowInsetRight();
        int bottom = insets.getSystemWindowInsetBottom();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            DisplayCutout cutout = insets.getDisplayCutout();
            if (cutout != null) {
                left = Math.max(left, cutout.getSafeInsetLeft());
                top = Math.max(top, cutout.getSafeInsetTop());
                right = Math.max(right, cutout.getSafeInsetRight());
                bottom = Math.max(bottom, cutout.getSafeInsetBottom());
            }
        }
        view.setPadding(left, top, right, bottom);
        return insets.consumeSystemWindowInsets();
    }

}
