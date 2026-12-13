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
package app.hxreborn.extension.outlook.navigation;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;

import app.hxreborn.extension.shared.glass.ActionButtonGlass;
import app.hxreborn.extension.shared.glass.FloatingNavigationView;

final class GlassBar implements View.OnApplyWindowInsetsListener {

    private static final Set<View> PREPARED = Collections.newSetFromMap(new WeakHashMap<>());

    private GlassBar() {
    }

    static void prepare(View menu, FloatingNavigationView bar) {
        if (!PREPARED.add(menu)) {
            return;
        }
        View row = menu.findViewById(FloatingNavigationBar.mainViewId());
        Drawable rowFill = (row != null) ? row.getBackground() : menu.getBackground();
        ActionButtonGlass glass = ComposeButtonGlass.attach(bar, menu, copyOf(rowFill));
        SheetPanel.attach(bar, menu, glass, copyOf(rowFill));
        FloatingNavigationBar.attachScrimBehavior(bar, menu);
        if (row != null) {
            menu.setBackground(row.getBackground());
            row.setBackground(null);
            row.addOnLayoutChangeListener(
                    (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> markAppsTab(view));
        }
        bar.setOnApplyWindowInsetsListener(new GlassBar());
        bar.requestApplyInsets();
    }

    static int bottomMargin(View bar) {
        ViewGroup.MarginLayoutParams margins = marginsOf(bar);
        return (margins != null) ? margins.bottomMargin : 0;
    }

    @Override
    public WindowInsets onApplyWindowInsets(View bar, WindowInsets insets) {
        ViewGroup.MarginLayoutParams margins = marginsOf(bar);
        int inset = systemBarsBottom(insets);
        if (margins != null && margins.bottomMargin != inset) {
            margins.bottomMargin = inset;
            bar.setLayoutParams(margins);
        }
        return insets;
    }

    @SuppressWarnings("deprecation")
    static int systemBarsBottom(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return insets.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()).bottom;
        }
        return insets.getStableInsetBottom();
    }

    @SuppressWarnings("deprecation")
    static int systemBarsTop(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return insets.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()).top;
        }
        return insets.getStableInsetTop();
    }

    private static void markAppsTab(View row) {
        View apps = row.findViewById(FloatingNavigationBar.appsTabId());
        if (apps != null) {
            FloatingNavigationView.markAction(apps, true);
        }
    }

    private static Drawable copyOf(Drawable background) {
        if (background == null || background.getConstantState() == null) {
            return background;
        }
        return background.getConstantState().newDrawable().mutate();
    }

    static ViewGroup.MarginLayoutParams marginsOf(View view) {
        return (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins) ? margins : null;
    }

}
