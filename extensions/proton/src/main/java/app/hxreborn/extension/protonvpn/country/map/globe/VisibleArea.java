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

public final class VisibleArea {

    private static final float MAX_WIDTH_FRACTION = 0.4f;

    private static final float MAX_HEIGHT_FRACTION = 0.38f;

    private static final float MIN_FITTED_RADIUS_DP = 120f;

    public final float focusHeightFraction;

    private final float coveredTopDp;

    private final float coveredBottomDp;

    public VisibleArea(float focusHeightFraction, float coveredTopDp, float coveredBottomDp) {
        this.focusHeightFraction = focusHeightFraction;
        this.coveredTopDp = coveredTopDp;
        this.coveredBottomDp = coveredBottomDp;
    }

    public float globeRadius(float width, float height, float density) {
        final float fitted = (height - (this.coveredTopDp + this.coveredBottomDp) * density) / 2;
        return Math.min(Math.max(fitted, MIN_FITTED_RADIUS_DP * density),
                Math.min(width * MAX_WIDTH_FRACTION, height * MAX_HEIGHT_FRACTION));
    }

    public float globeCenterY(float radius, float height, float density) {
        final float bottom = height - this.coveredBottomDp * density;
        final float middle = (this.coveredTopDp * density + bottom) / 2;
        return Math.min(height * this.focusHeightFraction, Math.max(bottom - radius, middle));
    }

}
