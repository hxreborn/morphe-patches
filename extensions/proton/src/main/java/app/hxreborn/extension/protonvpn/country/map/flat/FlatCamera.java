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

import app.hxreborn.extension.protonvpn.country.map.world.MapMath;
import app.hxreborn.extension.protonvpn.country.map.world.MapTarget;
import app.hxreborn.extension.protonvpn.country.map.world.RobinsonProjection;

public final class FlatCamera {

    public final float longitude;

    public final float left;

    public final float top;

    public final float width;

    public FlatCamera(float longitude, float left, float top, float width) {
        this.longitude = longitude;
        this.left = left;
        this.top = top;
        this.width = width;
    }

    public static FlatCamera over(MapTarget target) {
        return new FlatCamera(RobinsonProjection.CENTRAL_LONGITUDE, target.left - RobinsonProjection.CENTRAL_X,
                target.top, target.width);
    }

    public static FlatCamera between(FlatCamera start, FlatCamera end, float fraction, float viewRatio) {
        final float progress = MapMath.smooth(fraction);
        final float width = (float) Math
            .exp(MapMath.mix((float) Math.log(start.width), (float) Math.log(end.width), progress));
        final float travelled = (start.width == end.width) ? progress
                : (width - start.width) / (end.width - start.width);
        final float centerX = MapMath.mix(start.left + start.width / 2, end.left + end.width / 2, travelled);
        final float centerY = MapMath.mix(start.top + start.width * viewRatio / 2, end.top + end.width * viewRatio / 2,
                travelled);
        return new FlatCamera(MapMath.mix(start.longitude, end.longitude, travelled), centerX - width / 2,
                centerY - width * viewRatio / 2, width);
    }

}
