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

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;

import app.hxreborn.extension.shared.patchesmenu.PathIcon;

final class SantaHatDrawable extends Drawable {

    private static final int VIEWPORT_WIDTH = 50;

    private static final int VIEWPORT_HEIGHT = 40;

    private static final float TILT_DEGREES = -16f;

    private static final String CAP = "M 5 30 C 7 13 19 3 31 5 C 40 6.5 44 13 44 20 C 40 16 37 15 34 16 C 37 21 38 25 "
            + "38 30 Z";

    private static final String FOLD = "M 31 16 C 34 20 36 25 36 30 L 29 30 C 30 25 30.5 21 31 16 Z";

    private static final int CAP_COLOR = 0xFFD32F2F;

    private static final int FOLD_COLOR = 0xFFB02525;

    private static final int FUR_COLOR = 0xFFF3F5F8;

    private static final int FUR_EDGE_COLOR = 0x66000000;

    private static final float FUR_EDGE_WIDTH = 1.2f;

    private static final float BRIM_LEFT = 1.5f;

    private static final float BRIM_TOP = 26.5f;

    private static final float BRIM_RIGHT = 39.5f;

    private static final float BRIM_BOTTOM = 36f;

    private static final float BRIM_RADIUS = 4.7f;

    private static final float POMPOM_X = 44f;

    private static final float POMPOM_Y = 22f;

    private static final float POMPOM_RADIUS = 5.2f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path cap = PathIcon.parse(CAP);

    private final Path fold = PathIcon.parse(FOLD);

    SantaHatDrawable() {
        this.edgePaint.setStyle(Paint.Style.STROKE);
        this.edgePaint.setStrokeWidth(FUR_EDGE_WIDTH);
        this.edgePaint.setColor(FUR_EDGE_COLOR);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        int saved = canvas.save();
        canvas.translate(bounds.left, bounds.top);
        canvas.scale((float) bounds.width() / VIEWPORT_WIDTH, (float) bounds.height() / VIEWPORT_HEIGHT);
        if (getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
            canvas.scale(-1f, 1f, VIEWPORT_WIDTH / 2f, 0f);
        }
        canvas.rotate(TILT_DEGREES, VIEWPORT_WIDTH / 2f, VIEWPORT_HEIGHT / 2f);
        this.paint.setColor(CAP_COLOR);
        canvas.drawPath(this.cap, this.paint);
        this.paint.setColor(FOLD_COLOR);
        canvas.drawPath(this.fold, this.paint);
        this.paint.setColor(FUR_COLOR);
        drawFur(canvas, this.paint);
        drawFur(canvas, this.edgePaint);
        canvas.restoreToCount(saved);
    }

    private static void drawFur(Canvas canvas, Paint paint) {
        canvas.drawRoundRect(BRIM_LEFT, BRIM_TOP, BRIM_RIGHT, BRIM_BOTTOM, BRIM_RADIUS, BRIM_RADIUS, paint);
        canvas.drawCircle(POMPOM_X, POMPOM_Y, POMPOM_RADIUS, paint);
    }

    @Override
    public int getIntrinsicWidth() {
        return VIEWPORT_WIDTH;
    }

    @Override
    public int getIntrinsicHeight() {
        return VIEWPORT_HEIGHT;
    }

    @Override
    public void setAlpha(int alpha) {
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
