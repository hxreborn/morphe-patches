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
package app.hxreborn.extension.outlook.navigation;

final class SheetPlacement {

    private final int width;

    private final int centerX;

    private SheetPlacement(int width, int centerX) {
        this.width = width;
        this.centerX = centerX;
    }

    static SheetPlacement around(int capsuleLeft, int capsuleRight, boolean slotShown, int slotLeft, int slotRight) {
        int left = slotShown ? Math.min(capsuleLeft, slotLeft) : capsuleLeft;
        int right = slotShown ? Math.max(capsuleRight, slotRight) : capsuleRight;
        return new SheetPlacement(right - left, left + (right - left) / 2);
    }

    SheetPlacement widenedTo(int minimumWidth, int boundsLeft, int boundsRight) {
        int available = boundsRight - boundsLeft;
        if (available <= 0) {
            return this;
        }
        int widened = Math.max(this.width, Math.min(minimumWidth, available));
        int half = widened / 2;
        int lowest = boundsLeft + half;
        int highest = boundsRight - (widened - half);
        int center = (widened > available) ? this.centerX : Math.max(lowest, Math.min(highest, this.centerX));
        return new SheetPlacement(widened, center);
    }

    static boolean contains(int left, int top, int right, int bottom, int x, int y) {
        return x >= left && x < right && y >= top && y < bottom;
    }

    int width() {
        return this.width;
    }

    int centerX() {
        return this.centerX;
    }

}
