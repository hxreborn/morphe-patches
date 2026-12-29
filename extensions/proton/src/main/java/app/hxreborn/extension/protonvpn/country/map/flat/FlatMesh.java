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
package app.hxreborn.extension.protonvpn.country.map.flat;

import app.hxreborn.extension.protonvpn.country.map.world.MapTexture;
import app.hxreborn.extension.protonvpn.country.map.world.RobinsonProjection;
import app.hxreborn.extension.protonvpn.country.map.world.WorldMesh;

final class FlatMesh extends WorldMesh {

    private static final int COLUMNS = 72;

    private static final int ROWS = 29;

    FlatMesh() {
        super(COLUMNS * ROWS * 2);
        final float columnDegrees = 360f / COLUMNS;
        final float rowDegrees = (MapTexture.NORTH - MapTexture.SOUTH) / ROWS;
        for (int row = 0; row < ROWS; row++) {
            final float north = MapTexture.NORTH - row * rowDegrees;
            final float south = north - rowDegrees;
            for (int column = 0; column < COLUMNS; column++) {
                final float west = column * columnDegrees - 180f;
                final float east = west + columnDegrees;
                addPoint(west, north);
                addPoint(east, north);
                addPoint(west, south);
                addPoint(east, north);
                addPoint(east, south);
                addPoint(west, south);
            }
        }
    }

    private void addPoint(float degreesFromCenter, float latitude) {
        addCorner(RobinsonProjection.xOffset(degreesFromCenter, latitude), RobinsonProjection.y(latitude),
                degreesFromCenter, latitude);
    }

}
