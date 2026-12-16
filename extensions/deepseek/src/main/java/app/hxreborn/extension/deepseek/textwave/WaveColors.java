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
package app.hxreborn.extension.deepseek.textwave;

final class WaveColors {

    static final float[] STOPS = { 0f, 0.25f, 0.5f, 1f };

    private static final int OPAQUE = 0xFF000000;

    private static final int RGB_MASK = 0x00FFFFFF;

    private static final int MIN_ALPHA = 8;

    private static final float MAX_SATURATION = 0.35f;

    private static final float LIGHT_TEXT_LUMINANCE = 0.48f;

    private static final int LIGHT_TEXT_BAND = 0xFF8EC5FF;

    private static final int DARK_TEXT_BAND = 0xFF4D6BFE;

    private static final float RED_WEIGHT = 0.2126f;

    private static final float GREEN_WEIGHT = 0.7152f;

    private static final float BLUE_WEIGHT = 0.0722f;

    private static final float CHANNEL_MAX = 255f;

    private WaveColors() {
    }

    static boolean waveable(int color) {
        return alpha(color) > MIN_ALPHA && saturation(color) < MAX_SATURATION;
    }

    static int opaque(int color) {
        return (color & RGB_MASK) | OPAQUE;
    }

    static boolean lightText(int color) {
        float luminance = (RED_WEIGHT * red(color) + GREEN_WEIGHT * green(color) + BLUE_WEIGHT * blue(color))
                / CHANNEL_MAX;
        return luminance >= LIGHT_TEXT_LUMINANCE;
    }

    static int[] gradient(int color) {
        int base = opaque(color);
        int band = lightText(color) ? LIGHT_TEXT_BAND : DARK_TEXT_BAND;
        return new int[] { base, band, base, base };
    }

    static float saturation(int color) {
        int max = Math.max(red(color), Math.max(green(color), blue(color)));
        int min = Math.min(red(color), Math.min(green(color), blue(color)));
        return (max == 0) ? 0f : (max - min) / (float) max;
    }

    private static int alpha(int color) {
        return color >>> 24;
    }

    private static int red(int color) {
        return (color >> 16) & 0xFF;
    }

    private static int green(int color) {
        return (color >> 8) & 0xFF;
    }

    private static int blue(int color) {
        return color & 0xFF;
    }

}
