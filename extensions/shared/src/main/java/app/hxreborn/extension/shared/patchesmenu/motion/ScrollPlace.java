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
package app.hxreborn.extension.shared.patchesmenu.motion;

import android.animation.ValueAnimator;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.ScrollView;

public final class ScrollPlace implements ValueAnimator.AnimatorUpdateListener, ViewTreeObserver.OnPreDrawListener {

    private final ScrollView scroll;

    private final View anchor;

    private final ViewTreeObserver observer;

    private int distance;

    private boolean settled;

    private ScrollPlace(ScrollView scroll, View anchor) {
        this.scroll = scroll;
        this.anchor = anchor;
        this.observer = scroll.getViewTreeObserver();
    }

    public static ScrollPlace hold(ScrollView scroll, View anchor, long durationMs) {
        ScrollPlace place = new ScrollPlace(scroll, anchor);
        place.observer.addOnPreDrawListener(place);
        ValueAnimator frames = ValueAnimator.ofFloat(0f, 1f).setDuration(durationMs);
        frames.addUpdateListener(place);
        frames.start();
        return place;
    }

    public static ScrollView enclosingScroll(View view) {
        ViewParent parent = view.getParent();
        while (parent != null && !(parent instanceof ScrollView)) {
            parent = parent.getParent();
        }
        return (ScrollView) parent;
    }

    public static int topIn(ViewGroup ancestor, View view) {
        Rect bounds = new Rect();
        ancestor.offsetDescendantRectToMyCoords(view, bounds);
        return bounds.top;
    }

    public void release() {
        this.settled = true;
        ViewTreeObserver current = this.observer.isAlive() ? this.observer : this.scroll.getViewTreeObserver();
        current.removeOnPreDrawListener(this);
    }

    @Override
    public void onAnimationUpdate(ValueAnimator animator) {
        if (!this.settled) {
            this.distance = topIn(this.scroll, this.anchor) - this.scroll.getScrollY();
            this.settled = animator.getAnimatedFraction() >= 1f;
        }
    }

    @Override
    public boolean onPreDraw() {
        this.scroll.scrollTo(0, topIn(this.scroll, this.anchor) - this.distance);
        if (this.settled) {
            release();
        }
        return true;
    }

}
