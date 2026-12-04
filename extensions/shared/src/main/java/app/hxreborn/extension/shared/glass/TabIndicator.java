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

import android.animation.TimeAnimator;
import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Build;
import android.provider.Settings;
import android.view.View;

final class TabIndicator implements TimeAnimator.TimeListener {

    private static final float SLIDE_DAMPING = 1f;

    private static final float SLIDE_STIFFNESS = 1000f;

    private static final float SCALE_STIFFNESS = 250f;

    private static final float WIDTH_SCALE_DAMPING = 0.6f;

    private static final float HEIGHT_SCALE_DAMPING = 0.7f;

    private static final float SLIDE_REST_PX = 0.5f;

    private static final float SCALE_REST = 0.001f;

    private static final float ARRIVAL_WIDTH_FRACTION = 0.075f;

    private static final float STRETCH_PER_SPEED = 0.075f;

    private static final float SQUASH_PER_SPEED = 0.025f;

    private static final float MAX_SPEED_DEFORMATION = 0.2f;

    private static final float MILLIS_PER_SECOND = 1000f;

    private final View host;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF shown = new RectF();

    private final RectF target = new RectF();

    private final RectF barBounds = new RectF();

    private final Spring left = new Spring(SLIDE_DAMPING, SLIDE_STIFFNESS, SLIDE_REST_PX);

    private final Spring right = new Spring(SLIDE_DAMPING, SLIDE_STIFFNESS, SLIDE_REST_PX);

    private final Spring widthScale = new Spring(WIDTH_SCALE_DAMPING, SCALE_STIFFNESS, SCALE_REST);

    private final Spring heightScale = new Spring(HEIGHT_SCALE_DAMPING, SCALE_STIFFNESS, SCALE_REST);

    private final TimeAnimator animator = new TimeAnimator();

    private boolean visible;

    private boolean pressed;

    TabIndicator(View host, int ink) {
        this.host = host;
        this.paint.setColor(ink);
        this.widthScale.jumpTo(1f);
        this.heightScale.jumpTo(1f);
        this.animator.setTimeListener(this);
    }

    RectF target() {
        return this.target;
    }

    void setBarBounds(float left, float top, float right, float bottom) {
        this.barBounds.set(left, top, right, bottom);
    }

    void slideTo(RectF next) {
        if (this.visible && next.equals(this.target)) {
            return;
        }
        final boolean appearing = !this.visible;
        this.target.set(next);
        this.left.setTarget(next.left);
        this.right.setTarget(next.right);
        this.visible = !next.isEmpty();
        if (appearing) {
            jumpToTarget();
        } else {
            startOrJump();
        }
    }

    void press() {
        this.pressed = true;
        startOrJump();
    }

    void release() {
        if (this.pressed) {
            this.pressed = false;
            startOrJump();
        }
    }

    void hide() {
        if (!this.visible) {
            return;
        }
        this.animator.cancel();
        this.visible = false;
        this.host.invalidate();
    }

    void jumpToTarget() {
        this.animator.cancel();
        this.left.jumpTo(this.target.left);
        this.right.jumpTo(this.target.right);
        this.widthScale.jumpTo(1f);
        this.heightScale.jumpTo(1f);
        this.pressed = false;
        this.host.invalidate();
    }

    void draw(Canvas canvas) {
        if (!this.visible) {
            return;
        }
        final float speed = Math.abs(this.left.velocity() + this.right.velocity()) / 2f
                / Math.max(1f, this.barBounds.width());
        final float stretch = 1f / (1f - Math.min(MAX_SPEED_DEFORMATION, speed * STRETCH_PER_SPEED));
        final float squash = 1f - Math.min(MAX_SPEED_DEFORMATION, speed * SQUASH_PER_SPEED);
        final float halfWidth = (this.right.value() - this.left.value()) / 2f * this.widthScale.value() * stretch;
        final float halfHeight = this.target.height() / 2f * this.heightScale.value() * squash;
        this.shown.set(centerX() - halfWidth, this.target.centerY() - halfHeight, centerX() + halfWidth,
                this.target.centerY() + halfHeight);
        keepInsideBar(this.shown);
        final float radius = this.shown.height() / 2f;
        canvas.drawRoundRect(this.shown, radius, radius, this.paint);
    }

    @Override
    public void onTimeUpdate(TimeAnimator animation, long totalTime, long deltaTime) {
        final float seconds = deltaTime / MILLIS_PER_SECOND;
        this.left.advance(seconds);
        this.right.advance(seconds);
        final float scale = (this.pressed || isTravelling()) ? pressedScale() : 1f;
        this.widthScale.setTarget(scale);
        this.heightScale.setTarget(scale);
        this.widthScale.advance(seconds);
        this.heightScale.advance(seconds);
        if (this.left.isAtRest() && this.right.isAtRest() && this.widthScale.isAtRest()
                && this.heightScale.isAtRest()) {
            this.animator.cancel();
        }
        this.host.invalidate();
    }

    private void startOrJump() {
        if (!this.visible || !animationsEnabled()) {
            jumpToTarget();
            return;
        }
        if (!this.animator.isStarted()) {
            this.animator.start();
        }
    }

    private boolean animationsEnabled() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return ValueAnimator.areAnimatorsEnabled();
        }
        return Settings.Global.getFloat(this.host.getContext().getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f;
    }

    private boolean isTravelling() {
        return Math.abs(this.target.centerX() - centerX()) > this.target.width() * ARRIVAL_WIDTH_FRACTION;
    }

    private float centerX() {
        return (this.left.value() + this.right.value()) / 2f;
    }

    private float pressedScale() {
        return Math.max(1f, this.barBounds.height() / this.target.height());
    }

    private void keepInsideBar(RectF bounds) {
        if (this.barBounds.isEmpty()) {
            return;
        }
        bounds.top = Math.max(bounds.top, this.barBounds.top);
        bounds.bottom = Math.min(bounds.bottom, this.barBounds.bottom);
        bounds.offset(
                Math.max(0f, this.barBounds.left - bounds.left) + Math.min(0f, this.barBounds.right - bounds.right),
                0f);
    }

}
