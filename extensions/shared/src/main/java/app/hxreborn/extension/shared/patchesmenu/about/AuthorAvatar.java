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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.animation.PathInterpolator;

final class AuthorAvatar extends Drawable {

    private static final AvatarOutline[] OUTLINES = AvatarOutline.values();

    private static final int OUTLINE_POINTS = 144;

    private static final long SHAPE_MS = 3200L;

    private static final float MORPH_PART = 0.55f;

    private static final long TURN_MS = 8000L;

    private static final double FULL_TURN = 2 * Math.PI;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    private final PathInterpolator morphEasing = new PathInterpolator(0.4f, 0f, 0.2f, 1f);

    private final Matrix pictureToBounds = new Matrix();

    private final Path outline = new Path();

    private final BitmapShader shader;

    private final int pictureSize;

    private final boolean animated;

    AuthorAvatar(Bitmap picture, boolean animated) {
        this.shader = new BitmapShader(picture, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        this.pictureSize = picture.getWidth();
        this.animated = animated;
        this.paint.setShader(this.shader);
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        this.pictureToBounds.setScale((float) bounds.width() / this.pictureSize,
                (float) bounds.height() / this.pictureSize);
        this.pictureToBounds.postTranslate(bounds.left, bounds.top);
        this.shader.setLocalMatrix(this.pictureToBounds);
    }

    @Override
    public void draw(Canvas canvas) {
        shapeOutline(this.animated ? SystemClock.uptimeMillis() : 0);
        canvas.drawPath(this.outline, this.paint);
        if (this.animated) {
            invalidateSelf();
        }
    }

    private void shapeOutline(long elapsedMs) {
        int index = (int) (elapsedMs / SHAPE_MS % OUTLINES.length);
        float shapeProgress = (float) (elapsedMs % SHAPE_MS) / SHAPE_MS;
        float morph = this.morphEasing.getInterpolation(Math.min(1f, shapeProgress / MORPH_PART));
        AvatarOutline from = OUTLINES[index];
        AvatarOutline to = OUTLINES[(index + 1) % OUTLINES.length];
        double turn = FULL_TURN * (elapsedMs % TURN_MS) / TURN_MS;
        Rect bounds = getBounds();
        this.outline.rewind();
        for (int point = 0; point < OUTLINE_POINTS; point++) {
            double angle = FULL_TURN * point / OUTLINE_POINTS;
            double radius = from.radius(angle) * (1 - morph) + to.radius(angle) * morph;
            float x = (float) (bounds.exactCenterX() + bounds.width() / 2.0 * radius * Math.cos(angle + turn));
            float y = (float) (bounds.exactCenterY() + bounds.height() / 2.0 * radius * Math.sin(angle + turn));
            if (point == 0) {
                this.outline.moveTo(x, y);
            } else {
                this.outline.lineTo(x, y);
            }
        }
        this.outline.close();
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
