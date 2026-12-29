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

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

final class BubbleDrawable extends Drawable {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path path = new Path();

    private final Rect body = new Rect();

    private final float radius;

    private final int arrowHeight;

    private final int arrowCenter;

    private final boolean arrowOnTop;

    BubbleDrawable(int color, float radius, int arrowHeight, int arrowCenter, boolean arrowOnTop) {
        this.paint.setColor(color);
        this.radius = radius;
        this.arrowHeight = arrowHeight;
        this.arrowCenter = arrowCenter;
        this.arrowOnTop = arrowOnTop;
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        this.body.set(bounds);
        if (this.arrowOnTop) {
            this.body.top += this.arrowHeight;
        } else {
            this.body.bottom -= this.arrowHeight;
        }
        int base = this.arrowOnTop ? this.body.top : this.body.bottom;
        int tip = this.arrowOnTop ? bounds.top : bounds.bottom;
        int center = bounds.left + this.arrowCenter;
        Path arrow = new Path();
        arrow.moveTo(center - this.arrowHeight, base);
        arrow.lineTo(center, tip);
        arrow.lineTo(center + this.arrowHeight, base);
        arrow.close();
        this.path.reset();
        this.path.addRoundRect(this.body.left, this.body.top, this.body.right, this.body.bottom, this.radius,
                this.radius, Path.Direction.CW);
        this.path.op(arrow, Path.Op.UNION);
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.drawPath(this.path, this.paint);
    }

    @Override
    public void getOutline(Outline outline) {
        outline.setRoundRect(this.body, this.radius);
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
