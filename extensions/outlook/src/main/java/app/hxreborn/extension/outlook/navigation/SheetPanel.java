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

import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;

import app.hxreborn.extension.shared.dimensions.Dimensions;
import app.hxreborn.extension.shared.glass.ActionButtonGlass;
import app.hxreborn.extension.shared.glass.FloatingNavigationView;

final class SheetPanel extends ViewOutlineProvider implements ViewTreeObserver.OnPreDrawListener {

    private static final int MINIMUM_WIDTH_DP = 360;

    private static final int EDGE_DP = 16;

    private final FloatingNavigationView bar;

    private final View menu;

    private final ActionButtonGlass glass;

    private final ViewGroup parent;

    private final ViewGroup host;

    private final int gap;

    private final int minimumWidth;

    private final int edge;

    private final int[] position = new int[2];

    private float radius;

    private SheetPanel(FloatingNavigationView bar, View menu, ActionButtonGlass glass, ViewGroup parent,
            ViewGroup host) {
        this.bar = bar;
        this.menu = menu;
        this.glass = glass;
        this.parent = parent;
        this.host = host;
        this.gap = Dimensions.dp(bar.getContext(), ComposeButtonGlass.GAP_DP);
        this.minimumWidth = Dimensions.dp(bar.getContext(), MINIMUM_WIDTH_DP);
        this.edge = Dimensions.dp(bar.getContext(), EDGE_DP);
    }

    static void attach(FloatingNavigationView bar, View menu, ActionButtonGlass glass, Drawable fill) {
        if (!(bar.getParent() instanceof ViewGroup parent)
                || !(parent.findViewById(FloatingNavigationBar.sheetHostId()) instanceof ViewGroup host)) {
            return;
        }
        View container = menu.findViewById(FloatingNavigationBar.actionViewId());
        if (container != null && container.getParent() == menu) {
            ((ViewGroup) menu).removeView(container);
            host.addView(container, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        SheetPanel panel = new SheetPanel(bar, menu, glass, parent, host);
        host.setBackground(fill);
        host.setOutlineProvider(panel);
        host.setClipToOutline(true);
        host.setTranslationY(-panel.gap);
        bar.setTag(panel);
        bar.getViewTreeObserver().addOnPreDrawListener(panel);
    }

    static void setElevation(View menu, float elevation) {
        SheetPanel panel = of(menu);
        if (panel != null) {
            panel.host.setElevation(elevation);
        }
    }

    static boolean contains(View menu, int x, int y) {
        SheetPanel panel = of(menu);
        return panel != null && panel.isInside(x, y);
    }

    private static SheetPanel of(View menu) {
        return (menu.getParent() instanceof FloatingNavigationView bar && bar.getTag() instanceof SheetPanel panel)
                ? panel : null;
    }

    @Override
    public void getOutline(View view, Outline outline) {
        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), this.radius);
    }

    @Override
    public boolean onPreDraw() {
        float capsuleRadius = this.bar.capsuleRadius();
        if (capsuleRadius != this.radius) {
            this.radius = capsuleRadius;
            this.host.invalidateOutline();
        }
        if (this.host.getLayoutParams() instanceof ViewGroup.MarginLayoutParams params) {
            this.parent.getLocationOnScreen(this.position);
            int parentLeft = this.position[0];
            int parentTop = this.position[1];
            SheetPlacement placement = place(parentLeft);
            fit(params, placement, parentTop);
            centre(params, placement);
        }
        return true;
    }

    private SheetPlacement place(int parentLeft) {
        this.menu.getLocationOnScreen(this.position);
        int capsuleLeft = this.position[0];
        boolean slotShown = this.glass.getParent() != null && this.glass.getVisibility() == View.VISIBLE;
        int slotLeft = 0;
        if (slotShown) {
            this.glass.getLocationOnScreen(this.position);
            slotLeft = this.position[0];
        }
        SheetPlacement placement = SheetPlacement.around(capsuleLeft, capsuleLeft + this.menu.getWidth(), slotShown,
                slotLeft, slotLeft + this.glass.getWidth());
        return placement.widenedTo(this.minimumWidth, parentLeft + this.edge,
                parentLeft + this.parent.getWidth() - this.edge);
    }

    private void fit(ViewGroup.MarginLayoutParams params, SheetPlacement placement, int parentTop) {
        WindowInsets insets = this.parent.getRootWindowInsets();
        int topInset = (insets != null) ? GlassBar.systemBarsTop(insets) : 0;
        int top = Math.max(0, topInset - parentTop) + this.gap;
        int bottom = Math.max(0, this.parent.getHeight() - this.bar.getTop());
        if (params.width != placement.width() || params.topMargin != top || params.bottomMargin != bottom) {
            params.width = placement.width();
            params.topMargin = top;
            params.bottomMargin = bottom;
            this.host.setLayoutParams(params);
        }
    }

    private void centre(ViewGroup.MarginLayoutParams params, SheetPlacement placement) {
        if (this.host.getWidth() != params.width) {
            return;
        }
        this.host.getLocationOnScreen(this.position);
        float translation = this.host.getTranslationX();
        float hostCenter = this.position[0] - translation + this.host.getWidth() / 2f;
        float shifted = placement.centerX() - hostCenter;
        if (Math.abs(shifted - translation) >= 1f) {
            this.host.setTranslationX(shifted);
        }
    }

    private boolean isInside(int x, int y) {
        if (this.host.getHeight() <= 0) {
            return false;
        }
        this.host.getLocationOnScreen(this.position);
        return SheetPlacement.contains(this.position[0], this.position[1], this.position[0] + this.host.getWidth(),
                this.position[1] + this.host.getHeight(), x, y);
    }

}
