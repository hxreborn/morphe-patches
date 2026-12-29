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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

final class CountryTour {

    static final long STOP_MS = 7000L;

    static final long FLIGHT_MS = 2400L;

    private static final long FADE_MS = 500L;

    private static final float MIN_SIZE_DEGREES = 3f;

    private static final float MAX_SIZE_DEGREES = 100f;

    private static final float VIEW_PER_DEGREE = 13f;

    private static final float MIN_VIEW_WIDTH = 420f;

    private static final float MAX_VIEW_WIDTH = 820f;

    private static final float FLIGHT_VIEW_PER_DEGREE = 3f;

    private static final float MAX_FLIGHT_VIEW = 320f;

    private final List<CountryShape> stops = new ArrayList<>();

    private float longitude;

    private float latitude;

    private float viewWidth;

    private float highlight;

    private long stillMs;

    private CountryShape country;

    CountryTour(List<CountryShape> shapes, Random order) {
        for (CountryShape shape : shapes) {
            if (shape.size >= MIN_SIZE_DEGREES && shape.size <= MAX_SIZE_DEGREES) {
                this.stops.add(shape);
            }
        }
        Collections.shuffle(this.stops, order);
    }

    void moveTo(long elapsedMs) {
        final long tourMs = elapsedMs + FLIGHT_MS;
        final int stop = (int) (tourMs / STOP_MS % this.stops.size());
        final long stopMs = tourMs % STOP_MS;
        final CountryShape previous = this.stops.get((stop + this.stops.size() - 1) % this.stops.size());
        this.country = this.stops.get(stop);

        final float progress = ease(Math.min(1f, (float) stopMs / FLIGHT_MS));
        final float start = MapMesh.nearest(previous.longitude, this.country.longitude);
        final float distance = (float) Math.hypot(this.country.longitude - start,
                this.country.latitude - previous.latitude);
        final float flightView = Math.min(MAX_FLIGHT_VIEW, distance * FLIGHT_VIEW_PER_DEGREE);
        this.longitude = mix(start, this.country.longitude, progress);
        this.latitude = mix(previous.latitude, this.country.latitude, progress);
        this.viewWidth = mix(viewWidth(previous), viewWidth(this.country), progress)
                + flightView * (float) Math.sin(Math.PI * progress);
        this.highlight = Math.max(0f, Math.min(1f, (float) Math.min(stopMs - FLIGHT_MS, STOP_MS - stopMs) / FADE_MS));
        this.stillMs = (this.highlight == 1f) ? STOP_MS - FADE_MS - stopMs : 0L;
    }

    private static float viewWidth(CountryShape shape) {
        return Math.max(MIN_VIEW_WIDTH, Math.min(MAX_VIEW_WIDTH, shape.size * VIEW_PER_DEGREE));
    }

    private static float ease(float fraction) {
        return fraction * fraction * (3f - 2f * fraction);
    }

    private static float mix(float start, float end, float fraction) {
        return start + (end - start) * fraction;
    }

    float getLongitude() {
        return this.longitude;
    }

    float getLatitude() {
        return this.latitude;
    }

    float getViewWidth() {
        return this.viewWidth;
    }

    float getHighlight() {
        return this.highlight;
    }

    long getStillMs() {
        return this.stillMs;
    }

    CountryShape getCountry() {
        return this.country;
    }

}
