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
package app.hxreborn.extension.aliexpress.navigation;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.AbsListView;
import android.widget.ScrollView;

final class BottomSpace implements ViewTreeObserver.OnGlobalLayoutListener {

    private static final int BOTTOM_BAR_MAX_HEIGHT_DIVISOR = 4;

    private final View glass;

    private final ViewGroup content;

    private final Map<View, Integer> basePadding = new WeakHashMap<>();

    private final Rect bounds = new Rect();

    private int reserved;

    BottomSpace(View glass, ViewGroup content) {
        this.glass = glass;
        this.content = content;
    }

    @Override
    public void onGlobalLayout() {
        final int reserved = this.glass.getHeight() + bottomMargin(this.glass);
        if (reserved != this.reserved) {
            this.reserved = reserved;
            for (View view : new ArrayList<>(this.basePadding.keySet())) {
                pad(view);
            }
        }
        for (int index = 0; index < this.content.getChildCount(); index++) {
            reserve(this.content.getChildAt(index));
        }
    }

    private boolean reserve(View view) {
        if (view.getVisibility() != View.VISIBLE || !touchesBottom(view)) {
            return false;
        }
        if (this.basePadding.containsKey(view)) {
            return true;
        }
        final boolean list = isList(view);
        if (!list && view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                if (reserve(group.getChildAt(index))) {
                    return true;
                }
            }
        }
        if (!list && view.getHeight() > this.content.getHeight() / BOTTOM_BAR_MAX_HEIGHT_DIVISOR) {
            return false;
        }
        this.basePadding.put(view, view.getPaddingBottom());
        if (list) {
            ((ViewGroup) view).setClipToPadding(false);
        }
        pad(view);
        return true;
    }

    private static boolean isList(View view) {
        return view instanceof AbsListView || view instanceof ScrollView || FloatingNavigationBar.isHostList(view);
    }

    private boolean touchesBottom(View view) {
        view.getDrawingRect(this.bounds);
        this.content.offsetDescendantRectToMyCoords(view, this.bounds);
        return this.bounds.bottom >= this.content.getHeight();
    }

    private void pad(View view) {
        final Integer base = this.basePadding.get(view);
        if (base == null) {
            return;
        }
        final int bottom = base + this.reserved;
        if (view.getPaddingBottom() != bottom) {
            view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), bottom);
        }
    }

    private static int bottomMargin(View view) {
        return (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins) ? margins.bottomMargin : 0;
    }

}
