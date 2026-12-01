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
package app.hxreborn.extension.protonvpn.navigationbar;

import android.app.Activity;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.Dimensions;
import app.hxreborn.extension.shared.glass.GlassPreview;

final class NavigationOverlay implements ViewTreeObserver.OnPreDrawListener, TabSelection {

    private static final int SIDE_MARGIN_DP = 24;

    private static final int BOTTOM_GAP_DP = 8;

    private final FrameLayout shield;

    private final View bar;

    private final NavigationTabRow tabRow;

    private final int sideMargin;

    private final int bottomGap;

    private Object navigate;

    private NavigationOverlay(Activity activity, ViewGroup content, BottomTabs tabs) {
        this.shield = new FrameLayout(activity);
        this.shield.setClickable(true);
        this.shield.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        this.shield.setVisibility(View.GONE);
        this.sideMargin = Dimensions.dp(activity, SIDE_MARGIN_DP);
        this.bottomGap = Dimensions.dp(activity, BOTTOM_GAP_DP);
        this.bar = LayoutInflater.from(activity).inflate(layoutId(), this.shield, false);
        LinearLayout row = (LinearLayout) ((ViewGroup) this.bar).getChildAt(0);
        this.tabRow = new NavigationTabRow(tabs, this);
        this.tabRow.fill(row);
        row.getLayoutParams().height = this.tabRow.barHeight(activity);
        this.shield.addView(this.bar);
        content.addView(this.shield, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        this.shield.getViewTreeObserver().addOnPreDrawListener(this);
    }

    static NavigationOverlay attach(Activity activity, BottomTabs tabs) {
        if (!(activity.findViewById(android.R.id.content) instanceof ViewGroup content)
                || content.getChildCount() == 0) {
            return null;
        }
        View source = content.getChildAt(0);
        if (source.getId() == View.NO_ID) {
            source.setId(View.generateViewId());
        }
        FloatingNavigationBar.setSourceId(source.getId());
        return new NavigationOverlay(activity, content, tabs);
    }

    static GlassPreview preview(Activity activity) {
        BottomTabs tabs = FloatingNavigationBar.tabs();
        NavigationTabRow row = new NavigationTabRow(tabs, null);
        row.createRow(activity);
        return new GlassPreview(activity, Math.max(0, tabs.selectedIndex()), row, row.barHeight(activity));
    }

    float footprintDp() {
        int width = this.shield.getResources().getDisplayMetrics().widthPixels - 2 * this.sideMargin;
        this.bar.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        float density = this.shield.getResources().getDisplayMetrics().density;
        return this.bar.getMeasuredHeight() / density + BOTTOM_GAP_DP;
    }

    void show(BottomTabs tabs, Object navigate) {
        this.navigate = navigate;
        this.tabRow.show(tabs);
        this.bar.invalidate();
    }

    @Override
    public void select(VpnTab tab) {
        if (this.navigate != null) {
            FloatingNavigationBar.navigate(this.navigate, tab);
        }
    }

    @Override
    public boolean onPreDraw() {
        int visibility = PlaceholderProbe.isPlaceholderAttached() ? View.VISIBLE : View.GONE;
        if (this.shield.getVisibility() != visibility) {
            this.shield.setVisibility(visibility);
        }
        applyInsets(this.shield.getRootWindowInsets());
        return true;
    }

    @SuppressWarnings("deprecation")
    private void applyInsets(WindowInsets insets) {
        if (insets == null) {
            return;
        }
        int left = this.sideMargin + insets.getStableInsetLeft();
        int right = this.sideMargin + insets.getStableInsetRight();
        int bottom = insets.getStableInsetBottom() + this.bottomGap;
        if (this.shield.getPaddingLeft() != left || this.shield.getPaddingRight() != right
                || this.shield.getPaddingBottom() != bottom) {
            this.shield.setPadding(left, 0, right, bottom);
        }
    }

    private static int layoutId() {
        return 0;
    }

}
