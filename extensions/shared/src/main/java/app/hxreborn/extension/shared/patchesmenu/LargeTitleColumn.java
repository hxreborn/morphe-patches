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
import android.view.View;
import android.widget.LinearLayout;

@SuppressLint("ViewConstructor")
final class LargeTitleColumn extends LinearLayout {

    private final View largeTitle;

    LargeTitleColumn(Context context, View largeTitle) {
        super(context);
        this.largeTitle = largeTitle;
        setOrientation(VERTICAL);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int viewportPx = MeasureSpec.getSize(heightMeasureSpec);
        if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.UNSPECIFIED || viewportPx == 0
                || this.largeTitle.getVisibility() == GONE) {
            return;
        }
        int titlePx = this.largeTitle.getMeasuredHeight();
        int scrollRangePx = getMeasuredHeight() - viewportPx;
        if (scrollRangePx > 0 && scrollRangePx < titlePx) {
            setMeasuredDimension(getMeasuredWidth(), viewportPx + titlePx);
        }
    }

}
