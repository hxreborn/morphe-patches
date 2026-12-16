/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.deepseek.swipe;

final class EdgeSwipeDetector {

    static final int EDGE_BAND_DP = 80;

    static final int MIN_TRAVEL_SLOP_FACTOR = 12;

    static final int MIN_VELOCITY_FLING_FACTOR = 6;

    static final int HORIZONTAL_DOMINANCE_FACTOR = 2;

    private static final float MILLIS_PER_SECOND = 1000f;

    private final SwipeMetrics metrics;

    private boolean tracking;

    private float startX;

    private float startY;

    private long startTimeMs;

    EdgeSwipeDetector(SwipeMetrics metrics) {
        this.metrics = metrics;
    }

    boolean isTracking() {
        return this.tracking;
    }

    void down(float x, float y, long timeMs) {
        float bandStart = this.metrics.screenWidthPx - EDGE_BAND_DP * this.metrics.density;
        float bandEnd = this.metrics.screenWidthPx - this.metrics.gestureInsetRightPx;
        this.tracking = x >= bandStart && x < bandEnd;
        this.startX = x;
        this.startY = y;
        this.startTimeMs = timeMs;
    }

    void move(float x, float y) {
        if (!this.tracking) {
            return;
        }
        float travelX = this.startX - x;
        float travelY = Math.abs(y - this.startY);
        boolean movedRight = travelX < -this.metrics.touchSlopPx;
        boolean mostlyVertical = travelY > this.metrics.touchSlopPx && travelY * HORIZONTAL_DOMINANCE_FACTOR > travelX;
        if (movedRight || mostlyVertical) {
            this.tracking = false;
        }
    }

    boolean up(float x, float y, long timeMs) {
        boolean accepted = this.tracking
                && qualifies(this.startX - x, Math.abs(y - this.startY), timeMs - this.startTimeMs);
        this.tracking = false;
        return accepted;
    }

    private boolean qualifies(float travelX, float travelY, long durationMs) {
        if (durationMs <= 0 || durationMs >= this.metrics.longPressTimeoutMs) {
            return false;
        }
        if (travelX < this.metrics.touchSlopPx * MIN_TRAVEL_SLOP_FACTOR) {
            return false;
        }
        if (travelY * HORIZONTAL_DOMINANCE_FACTOR > travelX) {
            return false;
        }
        float velocity = travelX * MILLIS_PER_SECOND / durationMs;
        return velocity >= this.metrics.minFlingVelocityPxPerSecond * MIN_VELOCITY_FLING_FACTOR;
    }

}
