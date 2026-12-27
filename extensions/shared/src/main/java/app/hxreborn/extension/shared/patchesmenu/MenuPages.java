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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.view.View;
import android.view.ViewGroup;

final class MenuPages {

    private static final float SLIDE_DISTANCE_DP = 30f;

    private static final float OPAQUE_ALPHA = 1f;

    private static final float TRANSPARENT_ALPHA = 0f;

    private static final float NO_TRANSLATION_PX = 0f;

    private static final float COMPLETE_PROGRESS = 1f;

    private static final int FORWARD = 1;

    private static final int BACKWARD = -1;

    private static final int END_SIDE_LEFT_TO_RIGHT = 1;

    private static final int END_SIDE_RIGHT_TO_LEFT = -1;

    private final Deque<View> covered = new ArrayDeque<>();

    private ViewGroup container;

    private View leaving;

    private View arriving;

    private AnimatorSet fades;

    private boolean capturing;

    private View captured;

    private Runnable depthListener = () -> {
    };

    View capture(Runnable open) {
        this.capturing = true;
        open.run();
        this.capturing = false;
        return this.captured;
    }

    void open(ViewGroup container, View page) {
        if (this.capturing) {
            this.captured = page;
            return;
        }
        long durationMs = transitionDurationMs(container);
        View shown = settleTransition(container, page, durationMs);
        if (shown == null) {
            throw new IllegalStateException("Patches menu has no screen to replace with a page");
        }
        this.container = container;
        this.covered.push(shown);
        this.depthListener.run();
        boolean attached = durationMs > 0 && page.getParent() == container;
        if (durationMs == 0) {
            container.removeAllViews();
        }
        if (!attached) {
            container.addView(page, fullSize());
        }
        if (durationMs > 0) {
            slide(shown, page, FORWARD, durationMs, !attached);
        }
        container.requestApplyInsets();
    }

    boolean close() {
        if (this.covered.isEmpty()) {
            return false;
        }
        View restored = this.covered.pop();
        this.depthListener.run();
        long durationMs = transitionDurationMs(this.container);
        View shown = settleTransition(this.container, restored, durationMs);
        boolean attached = durationMs > 0 && restored.getParent() == this.container;
        if (durationMs == 0) {
            this.container.removeAllViews();
        }
        if (!attached) {
            this.container.addView(restored);
        }
        if (durationMs > 0) {
            slide(shown, restored, BACKWARD, durationMs, !attached);
        }
        this.container.requestApplyInsets();
        return true;
    }

    void replace(View page, View replacement) {
        if (this.covered.contains(page)) {
            List<View> pages = new ArrayList<>(this.covered);
            pages.set(pages.indexOf(page), replacement);
            this.covered.clear();
            this.covered.addAll(pages);
            return;
        }
        settleTransition(this.container, null, 0);
        this.container.removeView(page);
        this.container.addView(replacement, fullSize());
        this.container.requestApplyInsets();
    }

    List<View> openPages() {
        List<View> open = new ArrayList<>();
        if (this.covered.isEmpty()) {
            return open;
        }
        Iterator<View> bottomUp = this.covered.descendingIterator();
        bottomUp.next();
        while (bottomUp.hasNext()) {
            open.add(bottomUp.next());
        }
        open.add((this.arriving != null) ? this.arriving
                : this.container.getChildAt(this.container.getChildCount() - 1));
        return open;
    }

    boolean shows(View page) {
        return page != null && (this.covered.contains(page)
                || (!this.covered.isEmpty() && page.isAttachedToWindow() && page != this.leaving));
    }

    void finishTransition() {
        if (this.arriving != null) {
            settleTransition(this.container, null, 0);
        }
    }

    void clear() {
        finishTransition();
        this.covered.clear();
        this.depthListener.run();
    }

    void setDepthListener(Runnable listener) {
        this.depthListener = listener;
    }

    boolean hasOpenPages() {
        return !this.covered.isEmpty();
    }

    boolean startDrag() {
        if (this.covered.isEmpty() || transitionDurationMs(this.container) == 0) {
            return false;
        }
        View top = settleTransition(this.container, null, 0);
        View under = this.covered.peek();
        this.container.addView(under, 0, fullSize());
        blockInteraction(under);
        this.leaving = under;
        this.arriving = top;
        drag(0f);
        return true;
    }

    void drag(float progress) {
        float endPx = endSide() * slideDistancePx();
        float remaining = COMPLETE_PROGRESS - progress;
        this.arriving.setTranslationX(endPx * progress);
        this.arriving.setAlpha(remaining);
        this.leaving.setTranslationX(-endPx * remaining);
        this.leaving.setAlpha(progress);
    }

    void cancelDrag() {
        slide(this.leaving, this.arriving, FORWARD, transitionDurationMs(this.container), false);
    }

    private static ViewGroup.LayoutParams fullSize() {
        return new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private static long transitionDurationMs(ViewGroup container) {
        if (!container.isAttachedToWindow() || !MenuMotion.isEnabled(container.getContext())) {
            return 0;
        }
        return MenuMotion.DEFAULT_SPATIAL_SPRING.durationMs();
    }

    private View settleTransition(ViewGroup container, View incoming, long durationMs) {
        View arrivingPage = this.arriving;
        if (arrivingPage == null) {
            return container.getChildAt(0);
        }
        View leavingPage = this.leaving;
        leavingPage.animate().cancel();
        arrivingPage.animate().cancel();
        cancelFades();
        this.leaving = null;
        this.arriving = null;
        if (durationMs == 0) {
            resetPosition(leavingPage);
            resetPosition(arrivingPage);
            container.removeView(leavingPage);
            return container.getChildAt(0);
        }
        if (leavingPage != incoming) {
            resetPosition(leavingPage);
            container.removeView(leavingPage);
        }
        return arrivingPage;
    }

    private void slide(View leavingPage, View arrivingPage, int direction, long durationMs, boolean fresh) {
        float arrivingStartPx = direction * endSide() * slideDistancePx();
        this.leaving = leavingPage;
        this.arriving = arrivingPage;
        restoreInteraction(arrivingPage);
        blockInteraction(leavingPage);
        if (fresh) {
            arrivingPage.setTranslationX(arrivingStartPx);
            arrivingPage.setAlpha(TRANSPARENT_ALPHA);
        }
        arrivingPage.animate()
            .translationX(NO_TRANSLATION_PX)
            .setDuration(durationMs)
            .setInterpolator(MenuMotion.DEFAULT_SPATIAL_SPRING)
            .withLayer()
            .start();
        leavingPage.animate()
            .translationX(-arrivingStartPx)
            .setDuration(durationMs)
            .setInterpolator(MenuMotion.DEFAULT_SPATIAL_SPRING)
            .withLayer()
            .withEndAction(() -> completeTransition(leavingPage))
            .start();
        this.fades = new AnimatorSet();
        this.fades.playTogether(ObjectAnimator.ofFloat(arrivingPage, View.ALPHA, OPAQUE_ALPHA),
                ObjectAnimator.ofFloat(leavingPage, View.ALPHA, TRANSPARENT_ALPHA));
        this.fades.setDuration(MenuMotion.DEFAULT_EFFECTS_SPRING.durationMs());
        this.fades.setInterpolator(MenuMotion.DEFAULT_EFFECTS_SPRING);
        this.fades.start();
    }

    private float slideDistancePx() {
        return SLIDE_DISTANCE_DP * this.container.getResources().getDisplayMetrics().density;
    }

    private int endSide() {
        return (this.container.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) ? END_SIDE_RIGHT_TO_LEFT
                : END_SIDE_LEFT_TO_RIGHT;
    }

    private void cancelFades() {
        if (this.fades != null) {
            this.fades.cancel();
            this.fades = null;
        }
    }

    private void completeTransition(View leavingPage) {
        if (leavingPage != this.leaving) {
            return;
        }
        View arrivingPage = this.arriving;
        cancelFades();
        this.leaving = null;
        this.arriving = null;
        resetPosition(leavingPage);
        resetPosition(arrivingPage);
        this.container.removeView(leavingPage);
    }

    private static void resetPosition(View page) {
        page.setTranslationX(NO_TRANSLATION_PX);
        page.setAlpha(OPAQUE_ALPHA);
        restoreInteraction(page);
    }

    private static void blockInteraction(View page) {
        page.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        if (page instanceof ViewGroup) {
            ((ViewGroup) page).setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        }
    }

    private static void restoreInteraction(View page) {
        page.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        if (page instanceof ViewGroup) {
            ((ViewGroup) page).setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
        }
    }

}
