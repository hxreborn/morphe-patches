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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

final class WrappingRow extends LinearLayout {

    private final int gapPx;

    WrappingRow(Context context, int gapPx) {
        super(context);
        this.gapPx = gapPx;
        GradientDrawable gap = new GradientDrawable();
        gap.setSize(gapPx, gapPx);
        setDividerDrawable(gap);
        setShowDividers(SHOW_DIVIDER_MIDDLE);
        setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
    }

    void add(View view) {
        addView(view, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setOrientation((naturalWidth() <= MeasureSpec.getSize(widthMeasureSpec)) ? HORIZONTAL : VERTICAL);
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    private int naturalWidth() {
        int unlimited = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
        int width = this.gapPx * (getChildCount() - 1);
        for (int index = 0; index < getChildCount(); index++) {
            View child = getChildAt(index);
            child.measure(unlimited, unlimited);
            width += child.getMeasuredWidth();
        }
        return width;
    }

}
