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
import android.view.animation.LinearInterpolator;

import app.hxreborn.extension.shared.patchesmenu.MenuMotion;

public final class FoldSpring implements ValueAnimator.AnimatorUpdateListener {

    public static final long DURATION_MS = MenuMotion.DEFAULT_SPATIAL_SPRING.durationMs();

    private static final float FOLDED = 0f;

    private static final float UNFOLDED = 1f;

    private static final float FADE_TIME = (float) DURATION_MS / MenuMotion.DEFAULT_EFFECTS_SPRING.durationMs();

    private final FoldListener listener;

    private float size;

    private float opacity;

    private float startSize;

    private float startOpacity;

    private float target;

    private ValueAnimator motion;

    FoldSpring(FoldListener listener) {
        this.listener = listener;
    }

    void jumpTo(boolean unfolded) {
        stop();
        this.target = unfolded ? UNFOLDED : FOLDED;
        settle();
    }

    void springTo(boolean unfolded, long delayMs) {
        stop();
        this.target = unfolded ? UNFOLDED : FOLDED;
        this.startSize = this.size;
        this.startOpacity = this.opacity;
        this.motion = ValueAnimator.ofFloat(FOLDED, UNFOLDED).setDuration(DURATION_MS);
        this.motion.setInterpolator(new LinearInterpolator());
        this.motion.setStartDelay(delayMs);
        this.motion.addUpdateListener(this);
        this.motion.start();
    }

    @Override
    public void onAnimationUpdate(ValueAnimator animator) {
        float time = animator.getAnimatedFraction();
        if (time >= 1f) {
            settle();
            return;
        }
        this.size = this.startSize
                + (this.target - this.startSize) * MenuMotion.DEFAULT_SPATIAL_SPRING.getInterpolation(time);
        this.opacity = this.startOpacity + (this.target - this.startOpacity)
                * MenuMotion.DEFAULT_EFFECTS_SPRING.getInterpolation(time * FADE_TIME);
        this.listener.onFold(this.size, this.opacity);
    }

    private void settle() {
        this.size = this.target;
        this.opacity = this.target;
        this.listener.onFold(this.size, this.opacity);
    }

    private void stop() {
        if (this.motion != null) {
            this.motion.cancel();
            this.motion = null;
        }
    }

}
