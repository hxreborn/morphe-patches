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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;

final class PathIcon extends Drawable {

    private static final float VIEWPORT = 24f;

    private static final float STROKE_WIDTH = 2f;

    private static final String SEPARATOR = " ";

    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path stroke;

    private final Path fill;

    private final boolean mirrored;

    PathIcon(int color, String strokeData, String fillData, boolean mirrored) {
        this.strokePaint.setColor(color);
        this.strokePaint.setStyle(Paint.Style.STROKE);
        this.strokePaint.setStrokeWidth(STROKE_WIDTH);
        this.strokePaint.setStrokeCap(Paint.Cap.ROUND);
        this.strokePaint.setStrokeJoin(Paint.Join.ROUND);
        this.fillPaint.setColor(color);
        this.fillPaint.setStyle(Paint.Style.FILL);
        this.stroke = parse(strokeData);
        this.fill = parse(fillData);
        this.fill.setFillType(Path.FillType.EVEN_ODD);
        this.mirrored = mirrored;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        float scale = Math.min(bounds.width(), bounds.height()) / VIEWPORT;
        int saved = canvas.save();
        canvas.translate(bounds.exactCenterX() - VIEWPORT * scale / 2, bounds.exactCenterY() - VIEWPORT * scale / 2);
        canvas.scale(scale, scale);
        if (this.mirrored && getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) {
            canvas.scale(-1f, 1f, VIEWPORT / 2, VIEWPORT / 2);
        }
        canvas.drawPath(this.fill, this.fillPaint);
        canvas.drawPath(this.stroke, this.strokePaint);
        canvas.restoreToCount(saved);
    }

    @Override
    public void setAlpha(int alpha) {
        this.strokePaint.setAlpha(alpha);
        this.fillPaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        this.strokePaint.setColorFilter(colorFilter);
        this.fillPaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    private static Path parse(String data) {
        Path path = new Path();
        if (data == null) {
            return path;
        }
        String[] tokens = data.split(SEPARATOR);
        float currentX = 0f;
        float currentY = 0f;
        int index = 0;
        while (index < tokens.length) {
            String command = tokens[index++];
            switch (command) {
                case "M":
                    currentX = Float.parseFloat(tokens[index++]);
                    currentY = Float.parseFloat(tokens[index++]);
                    path.moveTo(currentX, currentY);
                    break;
                case "L":
                    currentX = Float.parseFloat(tokens[index++]);
                    currentY = Float.parseFloat(tokens[index++]);
                    path.lineTo(currentX, currentY);
                    break;
                case "Q":
                    float controlX = Float.parseFloat(tokens[index++]);
                    float controlY = Float.parseFloat(tokens[index++]);
                    currentX = Float.parseFloat(tokens[index++]);
                    currentY = Float.parseFloat(tokens[index++]);
                    path.quadTo(controlX, controlY, currentX, currentY);
                    break;
                case "C":
                    float firstX = Float.parseFloat(tokens[index++]);
                    float firstY = Float.parseFloat(tokens[index++]);
                    float secondX = Float.parseFloat(tokens[index++]);
                    float secondY = Float.parseFloat(tokens[index++]);
                    currentX = Float.parseFloat(tokens[index++]);
                    currentY = Float.parseFloat(tokens[index++]);
                    path.cubicTo(firstX, firstY, secondX, secondY, currentX, currentY);
                    break;
                case "Z":
                    path.close();
                    break;
                default:
                    throw new IllegalArgumentException("Unknown path command " + command);
            }
        }
        return path;
    }

}
