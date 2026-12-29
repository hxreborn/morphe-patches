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
import app.hxreborn.extension.protonvpn.country.map.world.RobinsonProjection;
import app.hxreborn.extension.protonvpn.country.map.world.WorldMesh;

final class GlobeMesh extends WorldMesh {

    private static final int RINGS = 24;

    private static final int SECTORS = 72;

    private static final int POINTS = (RINGS + 1) * (SECTORS + 1);

    private static final float MAX_FLAT_DEGREES = 40f;

    private final float[] x = new float[POINTS];

    private final float[] y = new float[POINTS];

    private final float[] turn = new float[POINTS];

    private final float[] north = new float[POINTS];

    private final double[] right = new double[POINTS];

    private final double[] up = new double[POINTS];

    private final double[] front = new double[POINTS];

    private final float[] turnAndNorth = new float[2];

    private float shapedLongitude;

    private float shapedLatitude = Float.NaN;

    private float shapedFlatness;

    GlobeMesh() {
        super(RINGS * SECTORS * 2);
        for (int ring = 0, point = 0; ring <= RINGS; ring++) {
            final double distance = Math.sin(Math.PI / 2 * ring / RINGS);
            for (int sector = 0; sector <= SECTORS; sector++, point++) {
                final double angle = 2 * Math.PI * sector / SECTORS;
                this.right[point] = distance * Math.cos(angle);
                this.up[point] = distance * Math.sin(angle);
                this.front[point] = Math.sqrt(1 - distance * distance);
            }
        }
    }

    void shape(GlobePose pose) {
        if (pose.latitude == this.shapedLatitude && pose.flatness == this.shapedFlatness
                && (pose.flatness == 0f || pose.longitude == this.shapedLongitude)) {
            return;
        }
        this.shapedLongitude = pose.longitude;
        this.shapedLatitude = pose.latitude;
        this.shapedFlatness = pose.flatness;
        for (int point = 0; point < POINTS; point++) {
            placePoint(pose, point);
        }
        clear();
        for (int ring = 0; ring < RINGS; ring++) {
            for (int sector = 0; sector < SECTORS; sector++) {
                final int point = ring * (SECTORS + 1) + sector;
                final int outer = point + SECTORS + 1;
                addTriangle(point, point + 1, outer);
                addTriangle(point + 1, outer + 1, outer);
            }
        }
    }

    private void placePoint(GlobePose pose, int point) {
        pose.unproject(this.right[point], this.up[point], this.front[point], this.turnAndNorth);
        this.x[point] = (float) this.right[point];
        this.y[point] = (float) -this.up[point];
        this.turn[point] = this.turnAndNorth[0];
        this.north[point] = this.turnAndNorth[1];
        if (pose.flatness > 0f) {
            flatten(pose, point);
        }
    }

    private void flatten(GlobePose pose, int point) {
        final float scale = RobinsonProjection.unitsToRadius(pose.latitude);
        final float meridian = pose.longitude - RobinsonProjection.CENTRAL_LONGITUDE;
        final float flatX = RobinsonProjection.xOffset(meridian + this.turn[point], this.north[point])
                - RobinsonProjection.xOffset(meridian, pose.latitude);
        final float flatY = RobinsonProjection.y(this.north[point]) - RobinsonProjection.y(pose.latitude);
        this.x[point] = MapMath.mix(this.x[point], flatX * scale, pose.flatness);
        this.y[point] = MapMath.mix(this.y[point], flatY * scale, pose.flatness);
    }

    private void addTriangle(int first, int second, int third) {
        if (this.shapedFlatness > 0f && (isStretched(first, second) || isStretched(first, third))) {
            return;
        }
        addPoint(first, first);
        addPoint(second, first);
        addPoint(third, first);
    }

    private boolean isStretched(int first, int second) {
        return Math.abs(this.turn[second] - this.turn[first]) > MAX_FLAT_DEGREES;
    }

    private void addPoint(int point, int reference) {
        addCorner(this.x[point], this.y[point], MapMath.nearest(this.turn[point], this.turn[reference]),
                this.north[point]);
    }

}
