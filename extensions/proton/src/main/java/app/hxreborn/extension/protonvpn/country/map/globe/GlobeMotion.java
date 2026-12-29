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

public final class GlobeMotion {

    public static final float RESTING_TILT = 20f;

    public static final float CRUISE_DEGREES_PER_S = -4.5f;

    public static final float CONNECTING_DEGREES_PER_S = -75f;

    static final float MAX_ZOOM = 2.4f;

    private static final float MIN_ZOOM = 0.8f;

    private static final float MAX_TILT = 78f;

    private static final float MAX_FLING_DEGREES_PER_S = 900f;

    private static final float MAX_STEP_S = 0.05f;

    private static final float FRICTION = 1.1f;

    private static final float TILT_STIFFNESS = 5f;

    private static final float TILT_DAMPING = 3.6f;

    private static final float ZOOM_STIFFNESS = 110f;

    private static final float ZOOM_DAMPING = 13f;

    private float longitude;

    private float tilt = RESTING_TILT;

    private float zoom = 1f;

    private float longitudeSpeed = CRUISE_DEGREES_PER_S;

    private float tiltSpeed;

    private float zoomSpeed;

    private float cruiseSpeed = CRUISE_DEGREES_PER_S;

    private boolean held;

    public void advance(float seconds) {
        if (this.held) {
            return;
        }
        final float step = Math.min(MAX_STEP_S, seconds);
        this.longitudeSpeed += (this.cruiseSpeed - this.longitudeSpeed) * (1f - (float) Math.exp(-step * FRICTION));
        this.longitude += this.longitudeSpeed * step;
        this.tiltSpeed += ((RESTING_TILT - this.tilt) * TILT_STIFFNESS - this.tiltSpeed * TILT_DAMPING) * step;
        this.tilt = clampTilt(this.tilt + this.tiltSpeed * step);
        this.zoomSpeed += ((1f - this.zoom) * ZOOM_STIFFNESS - this.zoomSpeed * ZOOM_DAMPING) * step;
        this.zoom += this.zoomSpeed * step;
    }

    public void hold() {
        this.held = true;
        this.longitudeSpeed = 0f;
        this.tiltSpeed = 0f;
        this.zoomSpeed = 0f;
    }

    public void release() {
        this.held = false;
    }

    public void drag(float eastDegrees, float northDegrees) {
        this.longitude += eastDegrees;
        this.tilt = clampTilt(this.tilt + northDegrees);
    }

    public void fling(float eastDegreesPerS, float northDegreesPerS) {
        this.longitudeSpeed = clampSpeed(eastDegreesPerS);
        this.tiltSpeed = clampSpeed(northDegreesPerS);
    }

    public void pinch(float factor) {
        this.zoom = MapMath.clamp(this.zoom * factor, MIN_ZOOM, MAX_ZOOM);
    }

    public void cruise(float degreesPerS) {
        this.cruiseSpeed = degreesPerS;
    }

    public void unwindTo(float reference) {
        this.longitude = MapMath.nearest(this.longitude, reference);
    }

    public void continueFrom(float startLongitude, float startLatitude) {
        this.longitude = startLongitude;
        this.tilt = clampTilt(startLatitude);
        this.longitudeSpeed = this.cruiseSpeed;
        this.tiltSpeed = 0f;
        this.zoom = 1f;
        this.zoomSpeed = 0f;
    }

    private static float clampTilt(float degrees) {
        return MapMath.clamp(degrees, -MAX_TILT, MAX_TILT);
    }

    private static float clampSpeed(float degreesPerS) {
        return MapMath.clamp(degreesPerS, -MAX_FLING_DEGREES_PER_S, MAX_FLING_DEGREES_PER_S);
    }

    public float getLongitude() {
        return this.longitude;
    }

    public float getTilt() {
        return this.tilt;
    }

    public float getZoom() {
        return this.zoom;
    }

    public float getSpeed() {
        return Math.abs(this.longitudeSpeed);
    }

}
