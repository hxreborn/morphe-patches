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

import android.graphics.Canvas;
import android.graphics.Paint;

final class MapMesh {

    private static final float HALF_TURN = 180f;

    private static final int FLOATS_PER_CELL = 12;

    private final float[] positions;

    private final float[] texturePoints;

    private int count;

    private MapMesh(int cells) {
        this.positions = new float[cells * FLOATS_PER_CELL];
        this.texturePoints = new float[cells * FLOATS_PER_CELL];
    }

    static MapMesh flat() {
        final int columns = 72;
        final int rows = 29;
        final float columnDegrees = 2 * HALF_TURN / columns;
        final float rowDegrees = (WorldTexture.NORTH - WorldTexture.SOUTH) / rows;
        final MapMesh mesh = new MapMesh(columns * rows);
        for (int row = 0; row < rows; row++) {
            final float north = WorldTexture.NORTH - row * rowDegrees;
            for (int column = 0; column < columns; column++) {
                final float west = column * columnDegrees - HALF_TURN;
                mesh.addCell(flatPoint(west, north), flatPoint(west + columnDegrees, north),
                        flatPoint(west, north - rowDegrees), flatPoint(west + columnDegrees, north - rowDegrees));
            }
        }
        return mesh;
    }

    static MapMesh globe(float tiltDegrees) {
        final int rings = 24;
        final int sectors = 72;
        final MapMesh mesh = new MapMesh(rings * sectors);
        for (int ring = 0; ring < rings; ring++) {
            final double inner = Math.sin(Math.PI / 2 * ring / rings);
            final double outer = Math.sin(Math.PI / 2 * (ring + 1) / rings);
            for (int sector = 0; sector < sectors; sector++) {
                final double start = 2 * Math.PI * sector / sectors;
                final double end = 2 * Math.PI * (sector + 1) / sectors;
                mesh.addCell(globePoint(inner, start, tiltDegrees), globePoint(inner, end, tiltDegrees),
                        globePoint(outer, start, tiltDegrees), globePoint(outer, end, tiltDegrees));
            }
        }
        return mesh;
    }

    private static float[] flatPoint(float degreesFromCenter, float latitude) {
        return new float[] { RobinsonProjection.xOffset(degreesFromCenter, latitude), RobinsonProjection.y(latitude),
                degreesFromCenter, latitude };
    }

    static float[] globePoint(double radius, double angle, float tiltDegrees) {
        final double x = radius * Math.cos(angle);
        final double y = radius * Math.sin(angle);
        final double z = Math.sqrt(Math.max(0, 1 - radius * radius));
        final double tilt = Math.toRadians(tiltDegrees);
        final double latitude = Math.asin(Math.max(-1, Math.min(1, z * Math.sin(tilt) + y * Math.cos(tilt))));
        final double longitude = Math.atan2(x, z * Math.cos(tilt) - y * Math.sin(tilt));
        return new float[] { (float) x, (float) -y, (float) Math.toDegrees(longitude),
                (float) Math.toDegrees(latitude) };
    }

    private void addCell(float[] topLeft, float[] topRight, float[] bottomLeft, float[] bottomRight) {
        addTriangle(topLeft, topRight, bottomLeft);
        addTriangle(topRight, bottomRight, bottomLeft);
    }

    private void addTriangle(float[]... corners) {
        for (float[] corner : corners) {
            this.positions[this.count] = corner[0];
            this.positions[this.count + 1] = corner[1];
            this.texturePoints[this.count] = WorldTexture.x(nearest(corner[2], corners[0][2]));
            this.texturePoints[this.count + 1] = WorldTexture.y(corner[3]);
            this.count += 2;
        }
    }

    static float nearest(float longitude, float reference) {
        return longitude - 2 * HALF_TURN * Math.round((longitude - reference) / (2 * HALF_TURN));
    }

    void draw(Canvas canvas, Paint paint) {
        canvas.drawVertices(Canvas.VertexMode.TRIANGLES, this.count, this.positions, 0, this.texturePoints, 0, null, 0,
                null, 0, 0, paint);
    }

}
