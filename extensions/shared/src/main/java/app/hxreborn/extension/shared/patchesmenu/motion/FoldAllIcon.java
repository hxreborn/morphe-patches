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

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

public final class FoldAllIcon extends Drawable implements FoldListener {

    private static final float VIEWPORT = 24f;

    private static final float STROKE_WIDTH = 2f;

    private static final float START_X = 7f;

    private static final float END_X = 17f;

    private static final float OUTER_Y = 4f;

    private static final float ARROW_HEIGHT = 5f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path arrows = new Path();

    private final FoldSpring spring = new FoldSpring(this);

    public FoldAllIcon(int color) {
        this.paint.setColor(color);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(STROKE_WIDTH);
        this.paint.setStrokeCap(Paint.Cap.ROUND);
        this.paint.setStrokeJoin(Paint.Join.ROUND);
        this.spring.jumpTo(false);
    }

    public void jumpTo(boolean collapses) {
        this.spring.jumpTo(collapses);
    }

    public void springTo(boolean collapses) {
        this.spring.springTo(collapses, 0L);
    }

    @Override
    public void onFold(float size, float opacity) {
        float tipY = OUTER_Y + ARROW_HEIGHT * size;
        float endY = OUTER_Y + ARROW_HEIGHT * (1f - size);
        this.arrows.rewind();
        addArrow(tipY, endY);
        addArrow(VIEWPORT - tipY, VIEWPORT - endY);
        invalidateSelf();
    }

    private void addArrow(float tipY, float endY) {
        this.arrows.moveTo(START_X, endY);
        this.arrows.lineTo(VIEWPORT / 2, tipY);
        this.arrows.lineTo(END_X, endY);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        float scale = Math.min(bounds.width(), bounds.height()) / VIEWPORT;
        int saved = canvas.save();
        canvas.translate(bounds.exactCenterX() - VIEWPORT * scale / 2, bounds.exactCenterY() - VIEWPORT * scale / 2);
        canvas.scale(scale, scale);
        canvas.drawPath(this.arrows, this.paint);
        canvas.restoreToCount(saved);
    }

    @Override
    public void setAlpha(int alpha) {
        this.paint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        this.paint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

}
