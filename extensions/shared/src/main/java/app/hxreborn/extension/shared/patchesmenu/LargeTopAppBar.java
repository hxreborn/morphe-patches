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
package app.hxreborn.extension.shared.patchesmenu;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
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

    private static final int SEARCH_BLEND_DP = 24;

    private static final int SEARCH_FIELD_MARGIN_DP = 8;

    private static final int SEARCH_MOVE_MS = 250;

    private static final float ORNAMENT_WIDTH_PER_TEXT_SIZE = 0.83f;

    private static final float ORNAMENT_OVERHANG_PER_TEXT_SIZE = 0.25f;

    private static final float ORNAMENT_RISE_PER_TEXT_SIZE = 1.15f;

    private static final float ORNAMENT_SPACE_PER_TEXT_SIZE = 0.39f;

    private static final float EXPANDED = 0f;

    private static final float COLLAPSED = 1f;

    private final SettingsStyle style;

    private final LinearLayout pinnedRow;

    private final ColorDrawable pinnedRowBackground;

    private final TextView smallTitle;

    private final TextView largeTitle;

    private final int titleBlendPx;

    private final int searchBlendPx;

    private float shownCollapseFraction = EXPANDED;

    private View scrollAction;

    private View scrollAnchor;

    private View searchField;

    private View pinnedContent;

    LargeTopAppBar(Context context, SettingsStyle style, String title, View back, View action) {
        this.style = style;
        this.titleBlendPx = style.dp(LARGE_TITLE_BOTTOM_PADDING_DP);
        this.searchBlendPx = style.dp(SEARCH_BLEND_DP);
        this.pinnedRowBackground = new ColorDrawable(style.screenBackground);
        this.pinnedRow = new LinearLayout(context);
        this.pinnedRow.setGravity(Gravity.CENTER_VERTICAL);
        this.pinnedRow.setBackground(this.pinnedRowBackground);
        this.pinnedRow.setMinimumHeight(style.dp(SettingsStyle.APP_BAR_HEIGHT_DP));
        this.pinnedRow.setPaddingRelative(style.dp(SettingsStyle.APP_BAR_EDGE_PADDING_DP), 0,
                style.dp((action != null) ? SettingsStyle.APP_BAR_EDGE_PADDING_DP : SettingsStyle.SCREEN_INSET_DP), 0);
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
            this.pinnedRow.addView(action, style.actionParams(action));
        }
        this.largeTitle = style.text(title, LARGE_TITLE_SP, style.primaryText, null);
        configureTitle(this.largeTitle, LARGE_TITLE_LINE_HEIGHT_SP, LARGE_TITLE_MAX_LINES);
        this.largeTitle.setGravity(Gravity.BOTTOM | Gravity.START);
        this.largeTitle.setMinHeight(style.dp(LARGE_TITLE_AREA_HEIGHT_DP));
        this.largeTitle.setPaddingRelative(style.dp(SettingsStyle.SCREEN_INSET_DP), 0,
                style.dp(SettingsStyle.SCREEN_INSET_DP), style.dp(LARGE_TITLE_BOTTOM_PADDING_DP));
        SettingsStyle.markHeading(this.largeTitle);
    }

    void addAction(View action, View shownPast) {
        this.scrollAction = action;
        this.scrollAnchor = shownPast;
        action.setVisibility(View.INVISIBLE);
        this.pinnedRow.setPaddingRelative(this.pinnedRow.getPaddingStart(), 0,
                this.style.dp(SettingsStyle.APP_BAR_EDGE_PADDING_DP), 0);
        this.pinnedRow.addView(action, touchTarget(this.style));
    }

    void removeAction() {
        this.pinnedRow.removeView(this.scrollAction);
        this.scrollAction = null;
        this.scrollAnchor = null;
        this.pinnedRow.setPaddingRelative(this.pinnedRow.getPaddingStart(), 0,
                this.style.dp(SettingsStyle.SCREEN_INSET_DP), 0);
    }

    void showSearchField(View field) {
        this.searchField = field;
        this.smallTitle.setVisibility(View.GONE);
        this.largeTitle.setVisibility(View.GONE);
        this.scrollAction.setVisibility(View.GONE);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.setMarginStart(this.style.dp(SEARCH_FIELD_MARGIN_DP));
        params.setMarginEnd(this.style.dp(SettingsStyle.SCREEN_INSET_DP) - this.pinnedRow.getPaddingEnd());
        this.pinnedRow.addView(field, params);
    }

    void hideSearchField() {
        this.pinnedRow.removeView(this.searchField);
        this.searchField = null;
        this.smallTitle.setVisibility(View.VISIBLE);
        this.largeTitle.setVisibility(View.VISIBLE);
        this.scrollAction.setVisibility(View.INVISIBLE);
    }

    int offsetFromTop(View view) {
        int[] viewPosition = new int[2];
        int[] rowPosition = new int[2];
        view.getLocationInWindow(viewPosition);
        this.pinnedRow.getLocationInWindow(rowPosition);
        return viewPosition[1] - rowPosition[1];
    }

    void moveSearchFieldFrom(int offsetPx) {
        ViewGroup screen = (ViewGroup) this.pinnedRow.getParent();
        this.pinnedRow.setOutlineProvider(null);
        this.pinnedRow.setTranslationZ(1f);
        this.pinnedRow.setClipChildren(false);
        screen.setClipChildren(false);
        this.searchField.setTranslationY(Math.max(0, offsetPx));
        this.searchField.animate().translationY(0f).setDuration(SEARCH_MOVE_MS).withEndAction(() -> {
            this.pinnedRow.setTranslationZ(0f);
            this.pinnedRow.setClipChildren(true);
            screen.setClipChildren(true);
        }).start();
    }

    void pinBelow(View content) {
        this.pinnedContent = content;
        content.setBackgroundColor(this.style.screenBackground);
        content.setOutlineProvider(null);
        content.setTranslationZ(1f);
    }

    private void keepPinned(ScrollView scroll) {
        if (this.pinnedContent == null) {
            return;
        }
        Rect position = new Rect();
        scroll.offsetDescendantRectToMyCoords(this.pinnedContent, position);
        this.pinnedContent.setTranslationY(Math.max(0, scroll.getScrollY() - position.top));
    }

    public void setTitleOrnament(Drawable ornament) {
        float textSize = this.largeTitle.getTextSize();
        this.largeTitle.setPaddingRelative(this.largeTitle.getPaddingStart(),
                Math.round(textSize * ORNAMENT_SPACE_PER_TEXT_SIZE), this.largeTitle.getPaddingEnd(),
                this.largeTitle.getPaddingBottom());
        this.largeTitle.getOverlay().add(ornament);
        this.largeTitle.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight,
                oldBottom) -> placeOrnament(ornament, textSize));
    }

    private void placeOrnament(Drawable ornament, float textSize) {
        int width = Math.round(textSize * ORNAMENT_WIDTH_PER_TEXT_SIZE);
        int height = width * ornament.getIntrinsicHeight() / ornament.getIntrinsicWidth();
        int overhang = Math.round(textSize * ORNAMENT_OVERHANG_PER_TEXT_SIZE);
        boolean rightToLeft = this.largeTitle.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        int left = rightToLeft ? this.largeTitle.getWidth() - this.largeTitle.getPaddingRight() + overhang - width
                : this.largeTitle.getPaddingLeft() - overhang;
        int top = this.largeTitle.getBaseline() - Math.round(textSize * ORNAMENT_RISE_PER_TEXT_SIZE);
        ornament.setBounds(left, top, left + width, top + height);
    }

    public LinearLayout pinnedRow() {
        return this.pinnedRow;
    }

    public LinearLayout wrapWithLargeTitle(View content) {
        ViewGroup previousParent = (ViewGroup) this.largeTitle.getParent();
        if (previousParent != null) {
            previousParent.removeView(this.largeTitle);
        }
        LinearLayout column = new LargeTitleColumn(this.pinnedRow.getContext(), this.largeTitle);
        column.addView(this.largeTitle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        column.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return column;
    }

    public void collapseOnScroll(ScrollView scroll) {
        scroll.setVerticalFadingEdgeEnabled(false);
        Runnable syncToScroll = () -> {
            showCollapseFraction(collapseFraction(scroll.getScrollY()));
            showActionPastAnchor();
            keepPinned(scroll);
        };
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

    private void showActionPastAnchor() {
        if (this.scrollAction == null || this.searchField != null) {
            return;
        }
        boolean past = this.scrollAnchor.getHeight() > 0
                && offsetFromTop(this.scrollAnchor) + this.scrollAnchor.getHeight() <= this.pinnedRow.getHeight();
        this.scrollAction.setVisibility(past ? View.VISIBLE : View.INVISIBLE);
    }

    private float collapseFraction(int scrollY) {
        if (this.searchField != null) {
            return Math.min(COLLAPSED, (float) scrollY / this.searchBlendPx);
        }
        if (this.largeTitle.getHeight() == 0) {
            return EXPANDED;
        }
        float passedUnderRowPx = scrollY - (this.largeTitle.getBottom() - this.titleBlendPx);
        return Math.max(EXPANDED, Math.min(COLLAPSED, passedUnderRowPx / this.titleBlendPx));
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
