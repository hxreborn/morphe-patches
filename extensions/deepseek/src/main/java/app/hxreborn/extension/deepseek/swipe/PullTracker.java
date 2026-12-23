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
package app.hxreborn.extension.deepseek.swipe;

final class PullTracker {

    static final long SETTLE_MS = 100L;

    private static final int READY_OFFSET_DP = 128;

    private static final float MAX_READY_VIEWPORT_FRACTION = 0.18f;

    private static final float RESISTANCE = 0.55f;

    private static final float FLING_DP_PER_MS = 1f;

    private final float viewportHeightPx;

    private final float readyOffsetPx;

    private final float flingPxPerMs;

    private final int touchSlopPx;

    private final long longPressTimeoutMs;

    private boolean pulling;

    private boolean listDragged;

    private float startX;

    private float startY;

    private long startTimeMs;

    private float originY;

    private float lastY;

    private long lastTimeMs;

    private long lastFlingTimeMs;

    private boolean ready;

    PullTracker(int viewportHeightPx, float density, int touchSlopPx, long longPressTimeoutMs) {
        this.viewportHeightPx = Math.max(1, viewportHeightPx);
        this.readyOffsetPx = Math.min(READY_OFFSET_DP * density, this.viewportHeightPx * MAX_READY_VIEWPORT_FRACTION);
        this.flingPxPerMs = FLING_DP_PER_MS * density;
        this.touchSlopPx = touchSlopPx;
        this.longPressTimeoutMs = longPressTimeoutMs;
    }

    void down(float x, float y, long timeMs) {
        this.startX = x;
        this.startY = y;
        this.startTimeMs = timeMs;
        this.lastY = y;
        this.lastTimeMs = timeMs;
    }

    boolean move(float x, float y, long timeMs, boolean atEnd) {
        float travel = y - this.lastY;
        if (Math.abs(travel) > this.flingPxPerMs * (timeMs - this.lastTimeMs)) {
            this.lastFlingTimeMs = timeMs;
        }
        this.lastY = y;
        this.lastTimeMs = timeMs;
        if (!this.pulling && leftTouchSlop(x, y)) {
            boolean heldFirst = timeMs - this.startTimeMs >= this.longPressTimeoutMs;
            if (heldFirst || this.startY - y <= Math.abs(x - this.startX)) {
                return false;
            }
            this.pulling = true;
            this.originY = y;
        } else if (!atEnd) {
            this.originY = Math.max(this.originY + Math.min(travel, 0f), y);
        }
        return true;
    }

    void listDragged() {
        this.listDragged = true;
    }

    float offsetPx() {
        if (!this.pulling || !this.listDragged) {
            return 0f;
        }
        float pull = Math.max(0f, this.originY - this.lastY);
        return this.viewportHeightPx * (1f - 1f / (RESISTANCE * pull / this.viewportHeightPx + 1f));
    }

    float progress() {
        return offsetPx() / this.readyOffsetPx;
    }

    boolean isReady() {
        return this.ready;
    }

    boolean updateReady(long timeMs) {
        boolean wasReady = this.ready;
        this.ready = progress() >= 1f && (this.ready || timeMs - this.lastFlingTimeMs >= SETTLE_MS);
        return this.ready && !wasReady;
    }

    private boolean leftTouchSlop(float x, float y) {
        return Math.abs(x - this.startX) > this.touchSlopPx || Math.abs(y - this.startY) > this.touchSlopPx;
    }

}
