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
package app.hxreborn.extension.shared.patchesmenu;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class LargeTopAppBar {

    private static final int LARGE_CONTAINER_HEIGHT_DP = 120;

    private static final int LARGE_TITLE_AREA_HEIGHT_DP = LARGE_CONTAINER_HEIGHT_DP - SettingsStyle.APP_BAR_HEIGHT_DP;

    private static final float LARGE_TITLE_SP = 36f;

    private static final int LARGE_TITLE_LINE_HEIGHT_SP = 44;

    private static final int LARGE_TITLE_MAX_LINES = 2;

    private static final int LARGE_TITLE_BOTTOM_PADDING_DP = LARGE_TITLE_AREA_HEIGHT_DP - LARGE_TITLE_LINE_HEIGHT_SP;

    private static final float SMALL_TITLE_SP = 22f;

    private static final int SMALL_TITLE_LINE_HEIGHT_SP = 28;

    private static final int SMALL_TITLE_MAX_LINES = 1;

    private static final int SMALL_TITLE_START_PADDING_DP = 12;

    private static final int LEADING_SPACE_DP = 4;

    private static final int TRAILING_SPACE_DP = 4;

    private static final int COLLAPSE_BLEND_DP = 24;

    private static final float EXPANDED = 0f;

    private static final float COLLAPSED = 1f;

    private final SettingsStyle style;

    private final LinearLayout pinnedRow;

    private final ColorDrawable pinnedRowBackground;

    private final TextView smallTitle;

    private final TextView largeTitle;

    private final int collapseBlendPx;

    private float shownCollapseFraction = EXPANDED;

    LargeTopAppBar(Context context, SettingsStyle style, String title, View back, View action) {
        this.style = style;
        this.collapseBlendPx = style.dp(COLLAPSE_BLEND_DP);
        this.pinnedRowBackground = new ColorDrawable(style.screenBackground);
        this.pinnedRow = new LinearLayout(context);
        this.pinnedRow.setGravity(Gravity.CENTER_VERTICAL);
        this.pinnedRow.setBackground(this.pinnedRowBackground);
        this.pinnedRow.setMinimumHeight(style.dp(SettingsStyle.APP_BAR_HEIGHT_DP));
        this.pinnedRow.setPaddingRelative(style.dp(LEADING_SPACE_DP), 0,
                style.dp((action != null) ? TRAILING_SPACE_DP : SettingsStyle.SCREEN_INSET_DP), 0);
        this.pinnedRow.addView(back, touchTarget(style));
        this.smallTitle = style.text(title, SMALL_TITLE_SP, style.primaryText, null);
        configureTitle(this.smallTitle, SMALL_TITLE_LINE_HEIGHT_SP, SMALL_TITLE_MAX_LINES);
        this.smallTitle.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        this.smallTitle.setPaddingRelative(style.dp(SMALL_TITLE_START_PADDING_DP), 0, 0, 0);
        this.smallTitle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        this.smallTitle.setAlpha(EXPANDED);
        this.pinnedRow.addView(this.smallTitle,
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (action != null) {
            this.pinnedRow.addView(action, touchTarget(style));
        }
        this.largeTitle = style.text(title, LARGE_TITLE_SP, style.primaryText, null);
        configureTitle(this.largeTitle, LARGE_TITLE_LINE_HEIGHT_SP, LARGE_TITLE_MAX_LINES);
        this.largeTitle.setGravity(Gravity.BOTTOM | Gravity.START);
        this.largeTitle.setMinHeight(style.dp(LARGE_TITLE_AREA_HEIGHT_DP));
        this.largeTitle.setPaddingRelative(style.dp(SettingsStyle.SCREEN_INSET_DP), 0,
                style.dp(SettingsStyle.SCREEN_INSET_DP), style.dp(LARGE_TITLE_BOTTOM_PADDING_DP));
        SettingsStyle.markHeading(this.largeTitle);
    }

    public LinearLayout pinnedRow() {
        return this.pinnedRow;
    }

    public LinearLayout wrapWithLargeTitle(View content) {
        ViewGroup previousParent = (ViewGroup) this.largeTitle.getParent();
        if (previousParent != null) {
            previousParent.removeView(this.largeTitle);
        }
        LinearLayout column = MenuLayout.createColumn(this.pinnedRow.getContext());
        column.addView(this.largeTitle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        column.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return column;
    }

    public void collapseOnScroll(ScrollView scroll) {
        scroll.setVerticalFadingEdgeEnabled(false);
        Runnable syncToScroll = () -> showCollapseFraction(collapseFraction(scroll.getScrollY()));
        View.OnScrollChangeListener onScroll = (view, scrollX, scrollY, oldScrollX, oldScrollY) -> syncToScroll.run();
        View.OnLayoutChangeListener onTitleLayout = (view, left, top, right, bottom, oldLeft, oldTop, oldRight,
                oldBottom) -> syncToScroll.run();
        View.OnAttachStateChangeListener listenWhileAttached = new View.OnAttachStateChangeListener() {

            @Override
            public void onViewAttachedToWindow(View view) {
                scroll.setOnScrollChangeListener(onScroll);
                LargeTopAppBar.this.largeTitle.addOnLayoutChangeListener(onTitleLayout);
                syncToScroll.run();
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                scroll.setOnScrollChangeListener(null);
                LargeTopAppBar.this.largeTitle.removeOnLayoutChangeListener(onTitleLayout);
            }

        };
        scroll.addOnAttachStateChangeListener(listenWhileAttached);
        if (scroll.isAttachedToWindow()) {
            listenWhileAttached.onViewAttachedToWindow(scroll);
        }
    }

    private void showCollapseFraction(float fraction) {
        if (fraction == this.shownCollapseFraction) {
            return;
        }
        this.shownCollapseFraction = fraction;
        this.smallTitle.setAlpha(fraction);
        this.pinnedRowBackground
            .setColor(SettingsStyle.blend(this.style.screenBackground, this.style.surfaceContainer, fraction));
    }

    private float collapseFraction(int scrollY) {
        if (this.largeTitle.getHeight() == 0) {
            return EXPANDED;
        }
        float passedUnderRowPx = scrollY - (this.largeTitle.getBottom() - this.collapseBlendPx);
        return Math.max(EXPANDED, Math.min(COLLAPSED, passedUnderRowPx / this.collapseBlendPx));
    }

    private static LinearLayout.LayoutParams touchTarget(SettingsStyle style) {
        int sizePx = style.dp(SettingsStyle.BACK_TOUCH_TARGET_DP);
        return new LinearLayout.LayoutParams(sizePx, sizePx);
    }

    private static void configureTitle(TextView title, int lineHeightSp, int maxLines) {
        title.setMaxLines(maxLines);
        title.setEllipsize(TextUtils.TruncateAt.END);
        float lineHeightPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, lineHeightSp,
                title.getResources().getDisplayMetrics());
        title.setLineSpacing(lineHeightPx - title.getPaint().getFontSpacing(), 1f);
    }

}
