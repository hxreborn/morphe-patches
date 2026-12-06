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
package app.hxreborn.extension.viber.navigation;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

final class BottomSpace implements ViewTreeObserver.OnGlobalLayoutListener {

    private final View glass;

    private final ViewGroup root;

    private final int fabContainerId;

    private final Map<View, Integer> basePadding = new WeakHashMap<>();

    private int reserved;

    private View fabs;

    BottomSpace(View glass, ViewGroup root, int fabContainerId) {
        this.glass = glass;
        this.root = root;
        this.fabContainerId = fabContainerId;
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
        if (this.fabs == null || !this.fabs.isAttachedToWindow()) {
            this.fabs = this.root.findViewById(this.fabContainerId);
            if (this.fabs != null && !this.basePadding.containsKey(this.fabs)) {
                this.basePadding.put(this.fabs, this.fabs.getPaddingBottom());
                pad(this.fabs);
            }
        }
        for (int index = 0; index < this.root.getChildCount(); index++) {
            final View child = this.root.getChildAt(index);
            if (child != this.glass) {
                reserve(child);
            }
        }
    }

    private void reserve(View view) {
        if (!(view instanceof ViewGroup group) || view.getVisibility() != View.VISIBLE
                || this.basePadding.containsKey(view)) {
            return;
        }
        if (group.canScrollVertically(1) || group.canScrollVertically(-1)) {
            this.basePadding.put(view, view.getPaddingBottom());
            group.setClipToPadding(false);
            pad(view);
            return;
        }
        for (int index = 0; index < group.getChildCount(); index++) {
            reserve(group.getChildAt(index));
        }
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
