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

final class SwipeMetrics {

    final int screenWidthPx;

    final float density;

    final int gestureInsetRightPx;

    final int touchSlopPx;

    final int minFlingVelocityPxPerSecond;

    final long longPressTimeoutMs;

    SwipeMetrics(int screenWidthPx, float density, int gestureInsetRightPx, int touchSlopPx,
            int minFlingVelocityPxPerSecond, long longPressTimeoutMs) {
        this.screenWidthPx = screenWidthPx;
        this.density = density;
        this.gestureInsetRightPx = gestureInsetRightPx;
        this.touchSlopPx = touchSlopPx;
        this.minFlingVelocityPxPerSecond = minFlingVelocityPxPerSecond;
        this.longPressTimeoutMs = longPressTimeoutMs;
    }

}
