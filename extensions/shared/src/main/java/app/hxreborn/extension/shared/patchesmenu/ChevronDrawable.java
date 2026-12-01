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
package app.hxreborn.extension.shared.patchesmenu;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;

final class ChevronDrawable extends Drawable {

    private static final float VIEWPORT = 24f;

    private static final float ARM_X = 9f;

    private static final float POINT_X = 15f;

    private static final float TOP_Y = 6f;

    private static final float POINT_Y = 12f;

    private static final float BOTTOM_Y = 18f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path path = new Path();

    ChevronDrawable(int color, float strokeWidth) {
        this.paint.setColor(color);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(strokeWidth);
        this.paint.setStrokeCap(Paint.Cap.ROUND);
        this.paint.setStrokeJoin(Paint.Join.ROUND);
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        float scale = Math.min(bounds.width(), bounds.height()) / VIEWPORT;
        float left = bounds.exactCenterX() - VIEWPORT * scale / 2;
        float top = bounds.exactCenterY() - VIEWPORT * scale / 2;
        this.path.reset();
        this.path.moveTo(left + ARM_X * scale, top + TOP_Y * scale);
        this.path.lineTo(left + POINT_X * scale, top + POINT_Y * scale);
        this.path.lineTo(left + ARM_X * scale, top + BOTTOM_Y * scale);
    }

    @Override
    public void draw(Canvas canvas) {
        if (getLayoutDirection() != View.LAYOUT_DIRECTION_RTL) {
            canvas.drawPath(this.path, this.paint);
            return;
        }
        Rect bounds = getBounds();
        int saved = canvas.save();
        canvas.scale(-1f, 1f, bounds.exactCenterX(), bounds.exactCenterY());
        canvas.drawPath(this.path, this.paint);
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
