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

public final class RobinsonProjection {

    public static final float WIDTH = 1538.434f;

    public static final float HEIGHT = 700f;

    public static final float CENTRAL_LONGITUDE = 10.3f;

    public static final float CENTRAL_X = 741.3f;

    private static final float EQUATOR_Y = 396.3f;

    private static final float X_PER_DEGREE = 4.4678f;

    private static final float POLE_DISTANCE = 412.1f;

    private static final int STEP_DEGREES = 5;

    private static final float[] PARALLEL_LENGTHS = { 1f, 0.9986f, 0.9954f, 0.99f, 0.9822f, 0.973f, 0.96f, 0.9427f,
            0.9216f, 0.8962f, 0.8679f, 0.835f, 0.7986f, 0.7597f, 0.7186f, 0.6732f, 0.6213f, 0.5722f, 0.5322f };

    private static final float[] PARALLEL_DISTANCES = { 0f, 0.062f, 0.124f, 0.186f, 0.248f, 0.31f, 0.372f, 0.434f,
            0.4958f, 0.5571f, 0.6176f, 0.6769f, 0.7346f, 0.7903f, 0.8435f, 0.8936f, 0.9394f, 0.9761f, 1f };

    private RobinsonProjection() {

    }

    public static float xOffset(float degreesFromCenter, float latitude) {
        return degreesFromCenter * X_PER_DEGREE * interpolate(PARALLEL_LENGTHS, Math.abs(latitude) / STEP_DEGREES);
    }

    public static float y(float latitude) {
        final float distance = interpolate(PARALLEL_DISTANCES, Math.abs(latitude) / STEP_DEGREES);
        return EQUATOR_Y - Math.signum(latitude) * distance * POLE_DISTANCE;
    }

    static float yPerDegree(float latitude) {
        final float half = STEP_DEGREES / 2f;
        return (y(latitude - half) - y(latitude + half)) / STEP_DEGREES;
    }

    public static float unitsToRadius(float latitude) {
        return 1f / (MapMath.DEGREES_PER_RADIAN * yPerDegree(latitude));
    }

    public static float latitude(float y) {
        final float distance = Math.min(1f, Math.abs(EQUATOR_Y - y) / POLE_DISTANCE);
        int step = 0;
        while (step < PARALLEL_DISTANCES.length - 2 && PARALLEL_DISTANCES[step + 1] < distance) {
            step++;
        }
        final float fraction = (distance - PARALLEL_DISTANCES[step])
                / (PARALLEL_DISTANCES[step + 1] - PARALLEL_DISTANCES[step]);
        return Math.signum(EQUATOR_Y - y) * (step + fraction) * STEP_DEGREES;
    }

    public static float longitude(float x, float latitude) {
        return CENTRAL_LONGITUDE + (x - CENTRAL_X) / xOffset(1f, latitude);
    }

    private static float interpolate(float[] values, float position) {
        final int step = Math.min((int) position, values.length - 2);
        return values[step] + (values[step + 1] - values[step]) * (position - step);
    }

}
