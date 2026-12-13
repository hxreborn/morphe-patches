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
package app.hxreborn.extension.outlook.summarize.panel;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import app.hxreborn.extension.shared.dimensions.Dimensions;

final class WrappingRow extends ViewGroup {

    private static final int GAP_DP = 8;

    private final int gap;

    WrappingRow(Context context) {
        super(context);
        this.gap = Dimensions.dp(context, GAP_DP);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        int available = MeasureSpec.getSize(widthMeasureSpec) - getPaddingLeft() - getPaddingRight();
        boolean bounded = widthMode != MeasureSpec.UNSPECIFIED;
        int lineWidth = 0;
        int lineHeight = 0;
        int widest = 0;
        int height = 0;
        for (int index = 0; index < getChildCount(); index++) {
            View child = getChildAt(index);
            if (child.getVisibility() == GONE) {
                continue;
            }
            measureChild(child, widthMeasureSpec, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            int childWidth = child.getMeasuredWidth();
            int needed = (lineWidth == 0) ? childWidth : lineWidth + this.gap + childWidth;
            if (bounded && lineWidth > 0 && needed > available) {
                height += lineHeight + this.gap;
                lineWidth = childWidth;
                lineHeight = child.getMeasuredHeight();
            } else {
                lineWidth = needed;
                lineHeight = Math.max(lineHeight, child.getMeasuredHeight());
            }
            widest = Math.max(widest, lineWidth);
        }
        height += lineHeight;
        setMeasuredDimension(resolveSize(widest + getPaddingLeft() + getPaddingRight(), widthMeasureSpec),
                resolveSize(height + getPaddingTop() + getPaddingBottom(), heightMeasureSpec));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        boolean rightToLeft = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
        int available = right - left - getPaddingLeft() - getPaddingRight();
        int x = 0;
        int y = getPaddingTop();
        int lineHeight = 0;
        for (int index = 0; index < getChildCount(); index++) {
            View child = getChildAt(index);
            if (child.getVisibility() == GONE) {
                continue;
            }
            int childWidth = child.getMeasuredWidth();
            int childHeight = child.getMeasuredHeight();
            if (x > 0 && x + childWidth > available) {
                y += lineHeight + this.gap;
                x = 0;
                lineHeight = 0;
            }
            int childLeft = rightToLeft ? right - left - getPaddingRight() - x - childWidth : getPaddingLeft() + x;
            child.layout(childLeft, y, childLeft + childWidth, y + childHeight);
            x += childWidth + this.gap;
            lineHeight = Math.max(lineHeight, childHeight);
        }
    }

}
