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
package app.hxreborn.extension.pepper.navigation;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

final class BottomSpace implements ViewTreeObserver.OnGlobalLayoutListener {

    private final View bar;

    private final ViewGroup content;

    private final Map<View, Integer> basePadding = new WeakHashMap<>();

    private final int contentPadding;

    private final PageEdgeFill edgeFill;

    private final int barGap;

    private int reserved;

    BottomSpace(View bar, ViewGroup content, int barGap) {
        this.bar = bar;
        this.content = content;
        this.barGap = barGap;
        this.contentPadding = content.getPaddingBottom();
        this.edgeFill = (content.getForeground() == null) ? new PageEdgeFill(content, this.contentPadding) : null;
        if (this.edgeFill != null) {
            content.setForeground(this.edgeFill);
        }
    }

    @Override
    public void onGlobalLayout() {
        final int reserved = this.bar.getHeight() + bottomMargin(this.bar);
        if (reserved != this.reserved) {
            this.reserved = reserved;
            for (View view : new ArrayList<>(this.basePadding.keySet())) {
                pad(view);
            }
        }
        boolean scrolls = false;
        for (int index = 0; index < this.content.getChildCount(); index++) {
            scrolls |= reserve(this.content.getChildAt(index));
        }
        final int bottom = this.contentPadding + (scrolls ? 0 : this.reserved - this.barGap);
        if (this.content.getPaddingBottom() != bottom) {
            this.content.setPadding(this.content.getPaddingLeft(), this.content.getPaddingTop(),
                    this.content.getPaddingRight(), bottom);
        }
        if (this.edgeFill != null) {
            this.edgeFill.refresh();
        }
    }

    private boolean reserve(View view) {
        if (!(view instanceof ViewGroup group) || view.getVisibility() != View.VISIBLE) {
            return false;
        }
        if (this.basePadding.containsKey(view)) {
            return true;
        }
        if (group.canScrollVertically(1) || group.canScrollVertically(-1)) {
            this.basePadding.put(view, view.getPaddingBottom());
            group.setClipToPadding(false);
            pad(view);
            return true;
        }
        boolean scrolls = false;
        for (int index = 0; index < group.getChildCount(); index++) {
            scrolls |= reserve(group.getChildAt(index));
        }
        return scrolls;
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
