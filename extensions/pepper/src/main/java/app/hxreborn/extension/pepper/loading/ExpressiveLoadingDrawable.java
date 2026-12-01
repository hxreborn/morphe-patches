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
package app.hxreborn.extension.pepper.loading;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.widget.ImageView;

import app.hxreborn.extension.shared.loading.LoadingIndicatorShape;

@SuppressWarnings("unused")
public final class ExpressiveLoadingDrawable extends Drawable implements Animatable {

    private static final int CONTAINER_DP = 48;

    private static final int INLINE_CONTAINER_DP = 24;

    private static final float SHAPE_TO_CONTAINER = 38f / CONTAINER_DP;

    private static final long MORPH_MS = 650;

    private static final long FRAME_MS = 16;

    private static final float ROTATION_PER_SHAPE_DEGREES = 140f;

    private static final int SHAPES_PER_ROTATION_CYCLE = 18;

    private final Paint containerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint indicatorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final LoadingIndicatorShape shape = new LoadingIndicatorShape();

    private final Runnable frame = this::invalidateSelf;

    private final int size;

    private long startedAt;

    private boolean running;

    private ExpressiveLoadingDrawable(Context context, int sizeDp) {
        this.size = Math.round(sizeDp * context.getResources().getDisplayMetrics().density);
        this.indicatorPaint.setColor(context.getColor(indicatorColorId()));
        this.containerPaint.setColor(context.getColor(containerColorId()));
    }

    public static void show(ImageView image) {
        ExpressiveLoadingDrawable indicator = fullSize(image.getContext());
        image.setScaleType(ImageView.ScaleType.CENTER);
        image.setImageDrawable(indicator);
        indicator.start();
    }

    static ExpressiveLoadingDrawable fullSize(Context context) {
        return new ExpressiveLoadingDrawable(context, CONTAINER_DP);
    }

    static Drawable inline(Context context) {
        return new ExpressiveLoadingDrawable(context, INLINE_CONTAINER_DP);
    }

    private static int indicatorColorId() {
        return 0;
    }

    private static int containerColorId() {
        return 0;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        float radius = Math.min(bounds.width(), bounds.height()) / 2f;
        long now = SystemClock.uptimeMillis();
        boolean animate = this.running
                && (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ValueAnimator.areAnimatorsEnabled());
        long elapsed = animate ? now - this.startedAt : 0;
        long step = elapsed / MORPH_MS;
        float phase = (elapsed % MORPH_MS) / (float) MORPH_MS;
        float morph = phase * phase * (3f - 2f * phase);
        this.shape.interpolate((int) (step % LoadingIndicatorShape.indeterminateShapeCount()), morph,
                radius * SHAPE_TO_CONTAINER);
        canvas.save();
        canvas.translate(bounds.exactCenterX(), bounds.exactCenterY());
        canvas.drawCircle(0f, 0f, radius, this.containerPaint);
        canvas.rotate((step % SHAPES_PER_ROTATION_CYCLE + phase) * ROTATION_PER_SHAPE_DEGREES - 90f);
        canvas.drawPath(this.shape.path(), this.indicatorPaint);
        canvas.restore();
        unscheduleSelf(this.frame);
        if (animate && isVisible()) {
            scheduleSelf(this.frame, now + FRAME_MS);
        }
    }

    @Override
    public int getIntrinsicHeight() {
        return this.size;
    }

    @Override
    public int getIntrinsicWidth() {
        return this.size;
    }

    @Override
    public void setAlpha(int alpha) {
        if (this.containerPaint.getAlpha() == alpha && this.indicatorPaint.getAlpha() == alpha) {
            return;
        }
        this.containerPaint.setAlpha(alpha);
        this.indicatorPaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        this.indicatorPaint.setColorFilter(filter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    @Override
    public void start() {
        if (!this.running) {
            this.running = true;
            this.startedAt = SystemClock.uptimeMillis();
            invalidateSelf();
        }
    }

    @Override
    public void stop() {
        if (this.running) {
            this.running = false;
            unscheduleSelf(this.frame);
        }
    }

    @Override
    public boolean isRunning() {
        return this.running;
    }

}
