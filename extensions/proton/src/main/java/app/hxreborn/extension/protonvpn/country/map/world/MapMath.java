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

public final class MapMath {

    public static final float DEGREES_PER_RADIAN = (float) (180 / Math.PI);

    private static final float TURN = 360f;

    private MapMath() {

    }

    public static float nearest(float longitude, float reference) {
        return longitude - TURN * Math.round((longitude - reference) / TURN);
    }

    public static float mix(float start, float end, float fraction) {
        return start + (end - start) * fraction;
    }

    public static float smooth(float value) {
        final float fraction = clamp(value, 0f, 1f);
        return fraction * fraction * (3f - 2f * fraction);
    }

    public static float clamp(float value, float minimum, float maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

}
