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

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Rect;
import android.transition.Fade;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.PopupWindow;
import android.widget.TextView;

final class RiskBubble extends PopupWindow
        implements View.OnAttachStateChangeListener, ViewTreeObserver.OnScrollChangedListener {

    private static final float TEXT_SP = 15f;

    private static final float LINE_SPACING = 1.2f;

    private static final int ROW_INSET_DP = 12;

    private static final int RADIUS_DP = 16;

    private static final int HORIZONTAL_PADDING_DP = 18;

    private static final int VERTICAL_PADDING_DP = 16;

    private static final int ARROW_HEIGHT_DP = 9;

    private static final int ARROW_DISTANCE_DP = 17;

    private static final int ELEVATION_DP = 8;

    private static final int FADE_MS = 150;

    private static final float DARK_SURFACE_TONE = 0.06f;

    private final SettingsStyle style;

    private final TextView text;

    private View row;

    RiskBubble(Context context, SettingsStyle style, String risk) {
        super(context);
        this.style = style;
        this.text = style.text(risk, TEXT_SP, style.primaryText, null);
        this.text.setLineSpacing(0f, LINE_SPACING);
        setContentView(this.text);
        setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
        setFocusable(true);
        setElevation(style.dp(ELEVATION_DP));
        setEnterTransition(new Fade().setDuration(FADE_MS));
    }

    @SuppressLint("RtlHardcoded")
    void show(View row, View icon) {
        this.row = row;
        int inset = this.style.dp(ROW_INSET_DP);
        int width = row.getWidth() - 2 * inset;
        setWidth(width);
        setTextPadding(true);
        this.text.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int height = this.text.getMeasuredHeight();
        boolean below = fitsBelow(icon, height);
        setTextPadding(below);

        int[] rowPosition = new int[2];
        row.getLocationInWindow(rowPosition);
        int[] iconPosition = new int[2];
        icon.getLocationInWindow(iconPosition);
        int left = rowPosition[0] + inset;
        int iconCenter = iconPosition[1] + icon.getHeight() / 2;
        int distance = this.style.dp(ARROW_DISTANCE_DP);
        setBackgroundDrawable(new BubbleDrawable(surface(this.style), this.style.dp(RADIUS_DP),
                this.style.dp(ARROW_HEIGHT_DP), iconPosition[0] + icon.getWidth() / 2 - left, below));
        row.addOnAttachStateChangeListener(this);
        row.getViewTreeObserver().addOnScrollChangedListener(this);
        showAtLocation(row, Gravity.TOP | Gravity.LEFT, left,
                below ? iconCenter + distance : iconCenter - distance - height);
        this.text.post(() -> focusForAccessibility(this.text));
    }

    private boolean fitsBelow(View icon, int height) {
        Rect visible = new Rect();
        icon.getWindowVisibleDisplayFrame(visible);
        int[] position = new int[2];
        icon.getLocationOnScreen(position);
        int iconCenter = position[1] + icon.getHeight() / 2;
        int distance = this.style.dp(ARROW_DISTANCE_DP);
        int roomBelow = visible.bottom - iconCenter - distance;
        int roomAbove = iconCenter - distance - visible.top;
        return height <= roomBelow || roomBelow >= roomAbove;
    }

    private void setTextPadding(boolean arrowOnTop) {
        int horizontal = this.style.dp(HORIZONTAL_PADDING_DP);
        int vertical = this.style.dp(VERTICAL_PADDING_DP);
        int arrow = this.style.dp(ARROW_HEIGHT_DP);
        this.text.setPadding(horizontal, vertical + (arrowOnTop ? arrow : 0), horizontal,
                vertical + (arrowOnTop ? 0 : arrow));
    }

    private static int surface(SettingsStyle style) {
        if (style.dark) {
            return SettingsStyle.blend(style.cardSurface, style.primaryText, DARK_SURFACE_TONE);
        }
        return SettingsStyle.isLighter(style.cardSurface, style.screenBackground) ? style.cardSurface
                : style.screenBackground;
    }

    private static void focusForAccessibility(View view) {
        view.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
    }

    @Override
    public void dismiss() {
        boolean closing = isShowing();
        super.dismiss();
        if (closing) {
            this.row.removeOnAttachStateChangeListener(this);
            this.row.getViewTreeObserver().removeOnScrollChangedListener(this);
            focusForAccessibility(this.row);
        }
    }

    @Override
    public void onScrollChanged() {
        dismiss();
    }

    @Override
    public void onViewAttachedToWindow(View view) {
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        dismiss();
    }

}
