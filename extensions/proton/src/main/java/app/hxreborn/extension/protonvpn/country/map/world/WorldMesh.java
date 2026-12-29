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

import android.graphics.Canvas;
import android.graphics.Paint;

public abstract class WorldMesh {

    private final float[] positions;

    private final float[] coordinates;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    private int count;

    protected WorldMesh(int triangles) {
        this.positions = new float[triangles * 6];
        this.coordinates = new float[triangles * 6];
    }

    protected final void clear() {
        this.count = 0;
    }

    protected final void addCorner(float x, float y, float degreesFromCenter, float latitude) {
        this.positions[this.count] = x;
        this.positions[this.count + 1] = y;
        this.coordinates[this.count] = degreesFromCenter;
        this.coordinates[this.count + 1] = -latitude;
        this.count += 2;
    }

    public final void draw(Canvas canvas, MapTexture texture, float longitude, float opacity) {
        if (opacity > 0f) {
            this.paint.setShader(texture.centeredOn(longitude));
            this.paint.setAlpha(Math.round(255 * opacity));
            canvas.drawVertices(Canvas.VertexMode.TRIANGLES, this.count, this.positions, 0, this.coordinates, 0, null,
                    0, null, 0, 0, this.paint);
        }
    }

}
