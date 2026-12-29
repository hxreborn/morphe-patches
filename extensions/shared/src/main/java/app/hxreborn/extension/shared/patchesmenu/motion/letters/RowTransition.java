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
package app.hxreborn.extension.shared.patchesmenu.motion.letters;

import java.util.List;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.MenuMotion;

public final class RowTransition extends AnimatorListenerAdapter implements ValueAnimator.AnimatorUpdateListener {

    private static final long DURATION_MS = 450L;

    private static final float HEIGHT_DURATION_MS = 240f;

    private final LinearLayout block;

    private final List<TextMotion> motions;

    private final int previousHeight;

    private final int height;

    private final TimeInterpolator heightEasing = MenuMotion.standardEasing();

    private RowTransition(LinearLayout block, List<TextMotion> motions) {
        this.block = block;
        this.motions = motions;
        this.previousHeight = block.getHeight();
        block.measure(View.MeasureSpec.makeMeasureSpec(block.getWidth(), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        this.height = block.getMeasuredHeight();
        setHeight(this.previousHeight);
    }

    static void start(LinearLayout block, List<TextMotion> motions, long delayMs) {
        RowTransition transition = new RowTransition(block, motions);
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f).setDuration(DURATION_MS);
        animator.setInterpolator(new LinearInterpolator());
        animator.setStartDelay(delayMs);
        animator.addUpdateListener(transition);
        animator.addListener(transition);
        block.setTag(animator);
        animator.start();
    }

    public static void finish(LinearLayout block) {
        Object running = block.getTag();
        if (running instanceof Animator) {
            ((Animator) running).end();
        }
    }

    @Override
    public void onAnimationUpdate(ValueAnimator animator) {
        float progress = animator.getAnimatedFraction();
        for (int index = 0; index < this.motions.size(); index++) {
            this.motions.get(index).moveTo(progress);
        }
        float grown = this.heightEasing.getInterpolation(Math.min(1f, progress * DURATION_MS / HEIGHT_DURATION_MS));
        setHeight(Math.round(this.previousHeight + (this.height - this.previousHeight) * grown));
    }

    @Override
    public void onAnimationEnd(Animator animator) {
        this.block.setTag(null);
        for (TextMotion motion : this.motions) {
            motion.finish();
        }
        setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private void setHeight(int height) {
        ViewGroup.LayoutParams params = this.block.getLayoutParams();
        if (params.height != height) {
            params.height = height;
            this.block.setLayoutParams(params);
        }
    }

}
