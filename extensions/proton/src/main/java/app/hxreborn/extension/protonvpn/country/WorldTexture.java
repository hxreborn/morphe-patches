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
package app.hxreborn.extension.protonvpn.country;

import java.util.List;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;

final class WorldTexture {

    static final float NORTH = 85f;

    static final float SOUTH = -60f;

    private static final int WIDTH_PX = 3072;

    private static final float PX_PER_DEGREE = WIDTH_PX / 360f;

    private static final float WEST = RobinsonProjection.CENTRAL_LONGITUDE - 180f;

    private static final float BORDER_PX = 2.4f;

    private final BitmapShader shader;

    private final Matrix rotation = new Matrix();

    private WorldTexture(Bitmap bitmap) {
        this.shader = new BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.CLAMP);
    }

    static WorldTexture draw(List<CountryShape> shapes, MapColors colors) {
        final Bitmap bitmap = Bitmap.createBitmap(WIDTH_PX, Math.round((NORTH - SOUTH) * PX_PER_DEGREE),
                Bitmap.Config.ARGB_8888);
        final Canvas canvas = new Canvas(bitmap);
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStrokeWidth(BORDER_PX);
        paint.setStrokeJoin(Paint.Join.ROUND);
        for (CountryShape shape : shapes) {
            final Path path = new Path();
            for (float[] outline : shape.outlines) {
                final float[] points = new float[outline.length];
                for (int index = 0; index < points.length; index += 2) {
                    points[index] = x(outline[index] - WEST);
                    points[index + 1] = y(outline[index + 1]);
                }
                addOutline(path, points);
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(colors.country);
            canvas.drawPath(path, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(colors.border);
            canvas.drawPath(path, paint);
        }
        return new WorldTexture(bitmap);
    }

    static void addOutline(Path path, float[] points) {
        path.moveTo(points[0], points[1]);
        for (int index = 2; index < points.length; index += 2) {
            path.lineTo(points[index], points[index + 1]);
        }
        path.close();
    }

    static float x(float degrees) {
        return degrees * PX_PER_DEGREE;
    }

    static float y(float latitude) {
        return (NORTH - latitude) * PX_PER_DEGREE;
    }

    Shader centeredOn(float longitude) {
        this.rotation.setTranslate(x(WEST - longitude), 0f);
        this.shader.setLocalMatrix(this.rotation);
        return this.shader;
    }

}
