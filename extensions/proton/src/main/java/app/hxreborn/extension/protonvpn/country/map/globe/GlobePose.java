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
package app.hxreborn.extension.protonvpn.country.map.globe;

import app.hxreborn.extension.protonvpn.country.map.world.MapMath;
import app.hxreborn.extension.protonvpn.country.map.world.MapTarget;
import app.hxreborn.extension.protonvpn.country.map.world.RobinsonProjection;

public final class GlobePose {

    public final float longitude;

    public final float latitude;

    public final float radius;

    final float centerX;

    final float centerY;

    final float flatness;

    private final double tiltSine;

    private final double tiltCosine;

    public GlobePose(float longitude, float latitude, float radius, float centerX, float centerY, float flatness) {
        this.longitude = longitude;
        this.latitude = latitude;
        this.radius = radius;
        this.centerX = centerX;
        this.centerY = centerY;
        this.flatness = flatness;
        this.tiltSine = Math.sin(Math.toRadians(latitude));
        this.tiltCosine = Math.cos(Math.toRadians(latitude));
    }

    public static GlobePose over(MapTarget target, float viewWidth) {
        final float pxPerUnit = viewWidth / target.width;
        return new GlobePose(target.longitude, target.latitude,
                pxPerUnit / RobinsonProjection.unitsToRadius(target.latitude), (target.pinX - target.left) * pxPerUnit,
                (target.pinY - target.top) * pxPerUnit, 1f);
    }

    public static GlobePose between(GlobePose start, GlobePose end, float fraction, float climb) {
        final float progress = MapMath.smooth(fraction);
        final double zoom = MapMath.mix((float) Math.log(start.radius), (float) Math.log(end.radius), progress)
                - climb * Math.sin(Math.PI * progress);
        final float flatness = start.flatness * (1f - MapMath.smooth(fraction / 0.5f))
                + end.flatness * MapMath.smooth((fraction - 0.5f) / 0.45f);
        return new GlobePose(MapMath.mix(start.longitude, end.longitude, progress),
                MapMath.mix(start.latitude, end.latitude, progress), (float) Math.exp(zoom),
                MapMath.mix(start.centerX, end.centerX, progress), MapMath.mix(start.centerY, end.centerY, progress),
                flatness);
    }

    float place(float pointLongitude, float pointLatitude, float[] position) {
        final double turn = Math.toRadians(pointLongitude - this.longitude);
        final double north = Math.toRadians(pointLatitude);
        final double up = Math.sin(north);
        final double front = Math.cos(north) * Math.cos(turn);
        position[0] = (float) (Math.cos(north) * Math.sin(turn));
        position[1] = (float) (this.tiltSine * front - this.tiltCosine * up);
        return (float) (this.tiltSine * up + this.tiltCosine * front);
    }

    void unproject(double right, double up, double front, float[] turnAndNorth) {
        final double north = front * this.tiltSine + up * this.tiltCosine;
        turnAndNorth[0] = (float) Math.toDegrees(Math.atan2(right, front * this.tiltCosine - up * this.tiltSine));
        turnAndNorth[1] = (float) Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, north))));
    }

    public float[] coordinatesAt(float x, float y) {
        final float right = (x - this.centerX) / this.radius;
        final float up = (this.centerY - y) / this.radius;
        final float distance = right * right + up * up;
        if (distance > 1f) {
            return null;
        }
        final float[] coordinates = new float[2];
        unproject(right, up, Math.sqrt(1 - distance), coordinates);
        coordinates[0] += this.longitude;
        return coordinates;
    }

}
