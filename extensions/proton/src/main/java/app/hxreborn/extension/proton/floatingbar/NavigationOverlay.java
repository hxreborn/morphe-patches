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
package app.hxreborn.extension.proton.floatingbar;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import app.hxreborn.extension.proton.theme.PatchesTheme;
import app.hxreborn.extension.shared.dimensions.Dimensions;
import app.hxreborn.extension.shared.glass.GlassPreview;

final class NavigationOverlay implements ViewTreeObserver.OnPreDrawListener {

    private static final int SIDE_MARGIN_DP = 24;

    private static final int BOTTOM_GAP_DP = 8;

    private static final long SLIDE_IN_DURATION_MS = 225;

    private static final long SLIDE_OUT_DURATION_MS = 175;

    private final FrameLayout shield;

    private final int sideMargin;

    private final int bottomGap;

    private View bar;

    private NavigationTabRow tabRow;

    private int nightMode;

    private float slideOutFraction;

    private float slideTarget;

    private ValueAnimator slide;

    private NavigationOverlay(Activity activity, ViewGroup content, BarTabs tabs) {
        this.shield = new FrameLayout(activity);
        this.shield.setClipToPadding(false);
        this.shield.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        this.shield.setVisibility(View.GONE);
        this.sideMargin = Dimensions.dp(activity, SIDE_MARGIN_DP);
        this.bottomGap = Dimensions.dp(activity, BOTTOM_GAP_DP);
        inflateBar(tabs);
        content.addView(this.shield, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        this.shield.getViewTreeObserver().addOnPreDrawListener(this);
    }

    static NavigationOverlay attach(Activity activity, BarTabs tabs) {
        if (!(activity.findViewById(android.R.id.content) instanceof ViewGroup content)
                || content.getChildCount() == 0) {
            return null;
        }
        View source = content.getChildAt(0);
        if (source.getId() == View.NO_ID) {
            source.setId(View.generateViewId());
        }
        FloatingNavigationBar.setSourceId(source.getId());
        content.setClipChildren(false);
        return new NavigationOverlay(activity, content, tabs);
    }

    static GlassPreview preview(Activity activity) {
        BarTabs tabs = FloatingNavigationBar.tabs();
        NavigationTabRow row = new NavigationTabRow(tabs, false);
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

    void show(BarTabs tabs) {
        this.tabRow.show(tabs);
        this.bar.invalidate();
    }

    @Override
    public boolean onPreDraw() {
        if (PatchesTheme.uiNightMode() != this.nightMode) {
            this.shield.removeView(this.bar);
            inflateBar(FloatingNavigationBar.tabs());
            return false;
        }
        boolean shown = PlaceholderProbe.isPlaceholderAttached() && !FloatingNavigationBar.isSheetVisible();
        int visibility = shown ? View.VISIBLE : View.GONE;
        if (this.shield.getVisibility() != visibility) {
            this.shield.setVisibility(visibility);
        }
        slideTo(FloatingNavigationBar.isOnTabRoute() ? 0f : 1f);
        applyTranslation();
        applyInsets(this.shield.getRootWindowInsets());
        return true;
    }

    private void slideTo(float target) {
        if (target == this.slideTarget) {
            return;
        }
        this.slideTarget = target;
        if (this.slide != null) {
            this.slide.cancel();
        }
        boolean slidingIn = target < this.slideOutFraction;
        this.slide = ValueAnimator.ofFloat(this.slideOutFraction, target);
        this.slide.setDuration(slidingIn ? SLIDE_IN_DURATION_MS : SLIDE_OUT_DURATION_MS);
        this.slide.setInterpolator(
                slidingIn ? new PathInterpolator(0f, 0f, 0.2f, 1f) : new PathInterpolator(0.4f, 0f, 1f, 1f));
        this.slide.addUpdateListener((animator) -> {
            this.slideOutFraction = (float) animator.getAnimatedValue();
            applyTranslation();
        });
        this.slide.start();
    }

    private void applyTranslation() {
        float fraction = Math.max(FloatingNavigationBar.hiddenFraction(), this.slideOutFraction);
        float hidden = fraction * this.shield.getHeight();
        if (this.shield.getTranslationY() != hidden) {
            this.shield.setTranslationY(hidden);
        }
    }

    private void inflateBar(BarTabs tabs) {
        this.nightMode = PatchesTheme.uiNightMode();
        Context themed = PatchesTheme.withAppNightTheme(this.shield.getContext());
        this.bar = LayoutInflater.from(themed).inflate(layoutId(), this.shield, false);
        this.bar.setClickable(true);
        LinearLayout row = (LinearLayout) ((ViewGroup) this.bar).getChildAt(0);
        this.tabRow = new NavigationTabRow(tabs, true);
        this.tabRow.fill(row);
        row.getLayoutParams().height = this.tabRow.barHeight(themed);
        this.shield.addView(this.bar);
    }

    @SuppressWarnings("deprecation")
    float bottomInsetDp() {
        WindowInsets insets = this.shield.getRootWindowInsets();
        if (insets == null) {
            return 0f;
        }
        return insets.getStableInsetBottom() / this.shield.getResources().getDisplayMetrics().density;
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
