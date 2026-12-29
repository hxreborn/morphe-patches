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

import app.hxreborn.extension.protonvpn.country.map.world.CountryShape;

public final class Ping {

    static final long DURATION_MS = 1600L;

    public final float longitude;

    public final float latitude;

    public final CountryShape country;

    public final int color;

    private final long startedAt;

    public Ping(float longitude, float latitude, CountryShape country, int color, long startedAt) {
        this.longitude = longitude;
        this.latitude = latitude;
        this.country = country;
        this.color = color;
        this.startedAt = startedAt;
    }

    float progress(long now) {
        return (float) (now - this.startedAt) / DURATION_MS;
    }

    public boolean isOver(long now) {
        return now - this.startedAt >= DURATION_MS;
    }

    void placeRing(double distance, double bearing, float[] coordinates) {
        final double north = Math.toRadians(this.latitude);
        final double latitudeSine = Math.sin(north) * Math.cos(distance)
                + Math.cos(north) * Math.sin(distance) * Math.cos(bearing);
        final double turn = Math.atan2(Math.sin(bearing) * Math.sin(distance) * Math.cos(north),
                Math.cos(distance) - Math.sin(north) * latitudeSine);
        coordinates[0] = this.longitude + (float) Math.toDegrees(turn);
        coordinates[1] = (float) Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, latitudeSine))));
    }

}
