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

import android.graphics.RectF;

public final class MapTarget {

    public final float left;

    public final float top;

    public final float width;

    public final float pinX;

    public final float pinY;

    public final float longitude;

    public final float latitude;

    public MapTarget(RectF region, RectF pin) {
        this.left = region.left * RobinsonProjection.WIDTH;
        this.top = region.top * RobinsonProjection.WIDTH;
        this.width = region.width() * RobinsonProjection.WIDTH;
        this.pinX = pin.left * RobinsonProjection.WIDTH;
        this.pinY = pin.top * RobinsonProjection.WIDTH;
        this.latitude = RobinsonProjection.latitude(this.pinY);
        this.longitude = RobinsonProjection.longitude(this.pinX, this.latitude);
    }

    public boolean isSame(MapTarget other) {
        return other != null && this.left == other.left && this.top == other.top && this.width == other.width
                && this.pinX == other.pinX && this.pinY == other.pinY;
    }

}
