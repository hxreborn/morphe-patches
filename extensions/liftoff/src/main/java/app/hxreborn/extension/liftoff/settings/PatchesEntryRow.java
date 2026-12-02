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
package app.hxreborn.extension.liftoff.settings;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.text.TextPaint;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;

final class PatchesEntryRow implements ViewTreeObserver.OnGlobalLayoutListener, View.OnAttachStateChangeListener {

    private static final String ICON_NAME = "hx_liftoff_ic_entry";

    private static final int HOST_ROW_CHILD_COUNT = 3;

    private final ScrollView scroll;

    private final ViewGroup content;

    private final ViewGroup group;

    private final ViewGroup anchor;

    private final TextView template;

    private final FrameLayout row;

    private final ImageView icon;

    private final TextView title;

    private final ImageView chevron;

    private final Rect hostBounds = new Rect();

    private final int originalBottomPadding;

    private int hostGroupBottom;

    private int extendedGroupBottom = -1;

    private int appliedColor;

    private CharSequence templateText;

    PatchesEntryRow(Activity activity, ScrollView scroll, ViewGroup content, TextView template) {
        this.scroll = scroll;
        this.content = content;
        this.anchor = (ViewGroup) template.getParent();
        this.group = (ViewGroup) this.anchor.getParent();
        this.template = template;
        this.originalBottomPadding = scroll.getPaddingBottom();
        this.row = new FrameLayout(activity);
        this.row.setTag(scroll);
        this.row.setLayoutDirection(template.getLayoutDirection());
        this.row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            @SuppressWarnings("NullableProblems")
            public void onInitializeAccessibilityNodeInfo(View view, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(view, info);
                info.setClassName(Button.class.getName());
                info.setText(PatchesMenu.SETTINGS_ROW_TITLE);
            }
        });
        this.row.setOnClickListener((view) -> new PatchesSettingsDialog(activity, this.template).show());
        this.icon = new ImageView(activity);
        this.icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        this.icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        this.title = new TextView(activity);
        this.title.setText(PatchesMenu.SETTINGS_ROW_TITLE);
        this.title.setGravity(Gravity.CENTER_VERTICAL);
        this.title.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        this.chevron = new ImageView(activity);
        this.chevron.setScaleType(ImageView.ScaleType.FIT_XY);
        this.chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        this.row.addView(this.icon, new FrameLayout.LayoutParams(0, 0));
        this.row.addView(this.title,
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        this.row.addView(this.chevron, new FrameLayout.LayoutParams(0, 0));
        applyHostStyle();
    }

    void attach() {
        this.scroll.addOnAttachStateChangeListener(this);
        addToHost();
        update();
    }

    private void addToHost() {
        this.group.addView(this.row, new ViewGroup.LayoutParams(0, 0));
        this.scroll.getViewTreeObserver().addOnGlobalLayoutListener(this);
    }

    @Override
    public void onGlobalLayout() {
        update();
    }

    private void update() {
        if (this.templateText != this.template.getText() || this.appliedColor != this.template.getCurrentTextColor()) {
            applyHostStyle();
        }
        if (this.anchor.getParent() != this.group || !isInContent(this.group) || this.anchor.getHeight() == 0) {
            this.row.setVisibility(View.GONE);
            return;
        }
        int rowHeight = this.anchor.getHeight();
        int gap = gapAboveAnchor();
        int shift = rowHeight + gap;
        shiftFollowing(this.group, this.anchor, shift);
        if (this.group != this.content) {
            extendGroup(shift);
            shiftFollowing(this.content, this.group, shift);
        }
        int bottomPadding = this.originalBottomPadding + shift;
        if (this.scroll.getPaddingBottom() != bottomPadding) {
            this.scroll.setPadding(this.scroll.getPaddingLeft(), this.scroll.getPaddingTop(),
                    this.scroll.getPaddingRight(), bottomPadding);
        }
        layoutHostMetrics();
        this.row.setVisibility(View.VISIBLE);
        int left = this.anchor.getLeft();
        int top = this.anchor.getBottom() + gap;
        this.row.measure(View.MeasureSpec.makeMeasureSpec(this.anchor.getWidth(), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(rowHeight, View.MeasureSpec.EXACTLY));
        this.row.layout(left, top, left + this.anchor.getWidth(), top + rowHeight);
    }

    private boolean isInContent(ViewGroup parent) {
        return parent == this.content || parent.getParent() == this.content;
    }

    private void extendGroup(int shift) {
        if (this.group.getBottom() != this.extendedGroupBottom) {
            this.hostGroupBottom = this.group.getBottom();
        }
        this.extendedGroupBottom = this.hostGroupBottom + shift;
        if (this.group.getBottom() != this.extendedGroupBottom) {
            this.group.setBottom(this.extendedGroupBottom);
        }
    }

    private int gapAboveAnchor() {
        int index = this.group.indexOfChild(this.anchor);
        if (index <= 0) {
            return 0;
        }
        return Math.max(0, this.anchor.getTop() - this.group.getChildAt(index - 1).getBottom());
    }

    private void shiftFollowing(ViewGroup parent, View child, int shift) {
        for (int index = parent.indexOfChild(child) + 1; index < parent.getChildCount(); index++) {
            View following = parent.getChildAt(index);
            if (following != this.row && following.getTranslationY() != shift) {
                following.setTranslationY(shift);
            }
        }
    }

    private void layoutHostMetrics() {
        View hostIconView = this.anchor.getChildAt(0);
        if (hostIconView != null) {
            place(this.icon, hostIconView.getLeft(), hostIconView.getWidth(), hostIconView.getHeight());
        }
        this.template.getDrawingRect(this.hostBounds);
        this.anchor.offsetDescendantRectToMyCoords(this.template, this.hostBounds);
        place(this.title, this.hostBounds.left, ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        View hostChevronView = hostChevronView();
        if (hostChevronView != null) {
            place(this.chevron, hostChevronView.getLeft(), hostChevronView.getWidth(), hostChevronView.getHeight());
        }
    }

    private void place(View view, int left, int width, int height) {
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) view.getLayoutParams();
        if (params.leftMargin != left || params.width != width || params.height != height) {
            params.leftMargin = left;
            params.width = width;
            params.height = height;
            params.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
            view.setLayoutParams(params);
        }
    }

    private View hostChevronView() {
        int count = this.anchor.getChildCount();
        return (count >= HOST_ROW_CHILD_COUNT) ? this.anchor.getChildAt(count - 1) : null;
    }

    private void applyHostStyle() {
        TextPaint hostText = SettingsStyle.hostTextPaint(this.template);
        this.title.setTextSize(TypedValue.COMPLEX_UNIT_PX, hostText.getTextSize());
        this.title.setTypeface(hostText.getTypeface());
        this.title.setTextColor(hostText.getColor());
        SettingsStyle style = new SettingsStyle(this.row.getContext(), this.template);
        this.row.setBackground(new LayerDrawable(
                new Drawable[] { new ColorDrawable(SettingsColors.pageBackground(this.anchor)), style.ripple(0) }));
        this.icon.setImageDrawable(style.hostIcon(ICON_NAME, hostText.getColor()));
        drawHostChevron();
        this.appliedColor = this.template.getCurrentTextColor();
        this.templateText = this.template.getText();
    }

    private void drawHostChevron() {
        View hostChevronView = hostChevronView();
        if (hostChevronView == null || hostChevronView.getWidth() == 0 || hostChevronView.getHeight() == 0) {
            return;
        }
        Bitmap bitmap = Bitmap.createBitmap(hostChevronView.getWidth(), hostChevronView.getHeight(),
                Bitmap.Config.ARGB_8888);
        hostChevronView.draw(new Canvas(bitmap));
        this.chevron.setImageBitmap(bitmap);
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public void onViewAttachedToWindow(View view) {
        if (this.row.getParent() == null) {
            addToHost();
        }
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public void onViewDetachedFromWindow(View view) {
        this.scroll.getViewTreeObserver().removeOnGlobalLayoutListener(this);
        shiftFollowing(this.group, this.anchor, 0);
        if (this.group != this.content) {
            shiftFollowing(this.content, this.group, 0);
            if (this.group.getBottom() == this.extendedGroupBottom) {
                this.group.setBottom(this.hostGroupBottom);
            }
        }
        this.group.removeView(this.row);
        this.scroll.setPadding(this.scroll.getPaddingLeft(), this.scroll.getPaddingTop(), this.scroll.getPaddingRight(),
                this.originalBottomPadding);
    }

}
