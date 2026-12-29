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
package app.hxreborn.extension.protonvpn.country.map.world;

import java.util.List;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Shader;

public final class MapTexture {

    public static final float NORTH = 85f;

    public static final float SOUTH = -60f;

    private static final int WORLD_WIDTH_PX = 3072;

    private static final float WORLD_BORDER_PX = 2.4f;

    private static final int DETAIL_WIDTH_PX = 1280;

    private static final int DETAIL_HEIGHT_PX = 2304;

    private static final float DETAIL_BORDER_PX = 2f;

    private static final float DETAIL_MARGIN = 0.08f;

    private static final float FADE_START = 0.002f;

    private static final float FADE_END = 0.06f;

    private final BitmapShader shader;

    private final Matrix placement = new Matrix();

    private final float west;

    private final float north;

    private final float degreesPerPxX;

    private final float degreesPerPxY;

    private MapTexture(Bitmap bitmap, float west, float north, float widthDegrees, float heightDegrees,
            Shader.TileMode horizontal) {
        this.shader = new BitmapShader(bitmap, horizontal, Shader.TileMode.CLAMP);
        this.west = west;
        this.north = north;
        this.degreesPerPxX = widthDegrees / bitmap.getWidth();
        this.degreesPerPxY = heightDegrees / bitmap.getHeight();
    }

    public static MapTexture world(List<CountryShape> shapes, MapColors colors) {
        final Bitmap bitmap = Bitmap.createBitmap(WORLD_WIDTH_PX, Math.round((NORTH - SOUTH) * WORLD_WIDTH_PX / 360f),
                Bitmap.Config.ARGB_8888);
        final MapTexture texture = new MapTexture(bitmap, RobinsonProjection.CENTRAL_LONGITUDE - 180f, NORTH, 360f,
                NORTH - SOUTH, Shader.TileMode.REPEAT);
        final Canvas canvas = new Canvas(bitmap);
        canvas.clipRect(0, 1, bitmap.getWidth(), bitmap.getHeight() - 1);
        texture.drawCountries(canvas, shapes, null, colors, WORLD_BORDER_PX);
        bitmap.prepareToDraw();
        return texture;
    }

    public static MapTexture around(MapTarget target, List<CountryShape> shapes, MapColors colors, float viewRatio) {
        final float height = target.width * viewRatio;
        final float marginX = target.width * DETAIL_MARGIN;
        final float marginY = height * DETAIL_MARGIN;
        final float top = RobinsonProjection.latitude(target.top - marginY);
        final float bottom = RobinsonProjection.latitude(target.top + height + marginY);
        final float left = target.left - marginX;
        final float right = target.left + target.width + marginX;
        final float west = Math.min(RobinsonProjection.longitude(left, top),
                RobinsonProjection.longitude(left, bottom));
        final float east = Math.max(RobinsonProjection.longitude(right, top),
                RobinsonProjection.longitude(right, bottom));
        final Bitmap bitmap = Bitmap.createBitmap(DETAIL_WIDTH_PX, DETAIL_HEIGHT_PX, Bitmap.Config.ARGB_8888);
        final MapTexture texture = new MapTexture(bitmap, west, top, Math.min(360f, east - west), top - bottom,
                Shader.TileMode.CLAMP);
        final Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(colors.background);
        texture.drawCountries(canvas, shapes, target, colors, DETAIL_BORDER_PX);
        fadeEdges(canvas, DETAIL_WIDTH_PX, 0f);
        fadeEdges(canvas, 0f, DETAIL_HEIGHT_PX);
        bitmap.prepareToDraw();
        return texture;
    }

    private static void fadeEdges(Canvas canvas, float acrossX, float acrossY) {
        final Paint paint = new Paint();
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        paint.setShader(new LinearGradient(0f, 0f, acrossX, acrossY,
                new int[] { Color.TRANSPARENT, Color.TRANSPARENT, Color.BLACK, Color.BLACK, Color.TRANSPARENT,
                        Color.TRANSPARENT },
                new float[] { 0f, FADE_START, FADE_END, 1f - FADE_END, 1f - FADE_START, 1f }, Shader.TileMode.CLAMP));
        canvas.drawPaint(paint);
    }

    private void drawCountries(Canvas canvas, List<CountryShape> shapes, MapTarget target, MapColors colors,
            float borderPx) {
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStrokeWidth(borderPx);
        paint.setStrokeJoin(Paint.Join.ROUND);
        for (CountryShape shape : shapes) {
            final Path path = new Path();
            for (float[] outline : shape.outlines) {
                final float[] points = new float[outline.length];
                for (int index = 0; index < points.length; index += 2) {
                    points[index] = (outline[index] - this.west) / this.degreesPerPxX;
                    points[index + 1] = (this.north - outline[index + 1]) / this.degreesPerPxY;
                }
                addOutline(path, points);
            }
            final boolean highlighted = target != null && shape.contains(target.longitude, target.latitude);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(highlighted ? colors.highlight : colors.country);
            canvas.drawPath(path, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(colors.border);
            canvas.drawPath(path, paint);
        }
    }

    public static void addOutline(Path path, float[] points) {
        path.moveTo(points[0], points[1]);
        for (int index = 2; index < points.length; index += 2) {
            path.lineTo(points[index], points[index + 1]);
        }
        path.close();
    }

    Shader centeredOn(float longitude) {
        this.placement.setScale(this.degreesPerPxX, this.degreesPerPxY);
        this.placement.postTranslate(this.west - MapMath.nearest(longitude, this.west + 180f), -this.north);
        this.shader.setLocalMatrix(this.placement);
        return this.shader;
    }

}
