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
package app.hxreborn.extension.shared.glass;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.OvershootInterpolator;

final class TabIndicator implements ValueAnimator.AnimatorUpdateListener {

    private static final long SLIDE_MS = 320;

    private static final float OVERSHOOT_TENSION = 1.2f;

    private final View host;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF shown = new RectF();

    private final RectF from = new RectF();

    private final RectF target = new RectF();

    private final ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);

    private boolean visible;

    TabIndicator(View host, int ink) {
        this.host = host;
        this.paint.setColor(ink);
        this.animator.setDuration(SLIDE_MS);
        this.animator.setInterpolator(new OvershootInterpolator(OVERSHOOT_TENSION));
        this.animator.addUpdateListener(this);
    }

    RectF target() {
        return this.target;
    }

    void slideTo(RectF next) {
        if (!this.visible) {
            jumpTo(next);
            return;
        }
        if (next.equals(this.target) && (this.animator.isRunning() || next.equals(this.shown))) {
            return;
        }
        this.animator.cancel();
        this.from.set(this.shown);
        this.target.set(next);
        this.animator.start();
    }

    void jumpTo(RectF next) {
        this.animator.cancel();
        this.target.set(next);
        this.shown.set(next);
        this.visible = !next.isEmpty();
        this.host.invalidate();
    }

    void hide() {
        this.animator.cancel();
        this.visible = false;
        this.host.invalidate();
    }

    void cancel() {
        this.animator.cancel();
    }

    void draw(Canvas canvas) {
        if (!this.visible) {
            return;
        }
        final float radius = this.shown.height() / 2f;
        canvas.drawRoundRect(this.shown, radius, radius, this.paint);
    }

    @Override
    public void onAnimationUpdate(ValueAnimator animation) {
        final float progress = animation.getAnimatedFraction();
        this.shown.set(this.from.left + (this.target.left - this.from.left) * progress,
                this.from.top + (this.target.top - this.from.top) * progress,
                this.from.right + (this.target.right - this.from.right) * progress,
                this.from.bottom + (this.target.bottom - this.from.bottom) * progress);
        this.host.invalidate();
    }

}
