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
package app.hxreborn.extension.outlook.navigation;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

final class ContentReserve
        implements View.OnAttachStateChangeListener, ViewTreeObserver.OnGlobalLayoutListener, Runnable {

    private static final int BOTTOM_TOLERANCE_PX = 2;

    private static final Map<View, ContentReserve> BY_HOLDER = new WeakHashMap<>();

    private static final Set<View> STOCK_HOLDERS = Collections.newSetFromMap(new WeakHashMap<>());

    private final WeakReference<View> holder;

    private final Map<View, BottomOffset> paddedLists = new WeakHashMap<>();

    private final Rect bounds = new Rect();

    private int reserve;

    private boolean applyPending;

    ContentReserve(View holder) {
        this.holder = new WeakReference<>(holder);
        holder.addOnAttachStateChangeListener(this);
        if (holder.isAttachedToWindow()) {
            holder.getViewTreeObserver().addOnGlobalLayoutListener(this);
        }
    }

    static int behindBar(View holder, int offset) {
        if (STOCK_HOLDERS.contains(holder)) {
            return offset;
        }
        ContentReserve content = BY_HOLDER.get(holder);
        if (content == null) {
            if (!FloatingNavigationBar.isGlassBarIn(holder)) {
                STOCK_HOLDERS.add(holder);
                return offset;
            }
            content = new ContentReserve(holder);
            BY_HOLDER.put(holder, content);
        }
        content.reserve(offset);
        return 0;
    }

    void reserve(int reserve) {
        if (this.reserve == reserve) {
            return;
        }
        this.reserve = reserve;
        scheduleApply();
    }

    private void scheduleApply() {
        View view = this.holder.get();
        if (view != null && !this.applyPending) {
            this.applyPending = true;
            view.post(this);
        }
    }

    @Override
    public void run() {
        this.applyPending = false;
        apply();
    }

    @Override
    public void onGlobalLayout() {
        apply();
    }

    @Override
    public void onViewAttachedToWindow(View view) {
        view.getViewTreeObserver().addOnGlobalLayoutListener(this);
        scheduleApply();
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        view.getViewTreeObserver().removeOnGlobalLayoutListener(this);
    }

    void apply() {
        if (!(this.holder.get() instanceof ViewGroup content) || (this.reserve == 0 && this.paddedLists.isEmpty())) {
            return;
        }
        collectLists(content, content);
        for (Map.Entry<View, BottomOffset> list : this.paddedLists.entrySet()) {
            reservePadding(list.getKey(), list.getValue());
        }
    }

    private void collectLists(ViewGroup content, ViewGroup parent) {
        for (int index = 0; index < parent.getChildCount(); index++) {
            View child = parent.getChildAt(index);
            if (child.getVisibility() == View.GONE) {
                continue;
            }
            if (FloatingNavigationBar.isScrollingContainer(child)) {
                if (reachesBottom(content, child) && !this.paddedLists.containsKey(child)) {
                    this.paddedLists.put(child, new BottomOffset());
                }
            } else if (child instanceof ViewGroup group) {
                collectLists(content, group);
            }
        }
    }

    private boolean reachesBottom(ViewGroup content, View list) {
        list.getDrawingRect(this.bounds);
        content.offsetDescendantRectToMyCoords(list, this.bounds);
        return this.bounds.bottom >= content.getHeight() - BOTTOM_TOLERANCE_PX;
    }

    private void reservePadding(View list, BottomOffset offset) {
        int current = list.getPaddingBottom();
        int target = offset.next(current, this.reserve);
        if (target != current) {
            if (list instanceof ViewGroup group) {
                group.setClipToPadding(false);
            }
            list.setPadding(list.getPaddingLeft(), list.getPaddingTop(), list.getPaddingRight(), target);
        }
    }

}
