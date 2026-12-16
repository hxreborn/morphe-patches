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
package app.hxreborn.extension.deepseek.theme;

final class AccentColors {

    private static final long LIGHT_SOLID = 0xFF426EFEL;

    private static final long DARK_SOLID = 0xFF507BF2L;

    private static final long DARK_TEXT = 0xFF6799FEL;

    private static final long LIGHT_CONTAINER = 0xFFDEEAFFL;

    private static final long LIGHT_CONTAINER_STRONG = 0xFFD3E2FFL;

    private static final long DARK_CONTAINER = 0xFF283142L;

    private static final long DARK_CONTAINER_STRONG = 0xFF33436BL;

    private static final int WHITE = 0xFFFFFF;

    private static final int DARK_BASE = 0x1B1B1B;

    private static final int DARK_TEXT_LIGHTEN_PERCENT = 18;

    private static final int LIGHT_CONTAINER_PERCENT = 10;

    private static final int LIGHT_CONTAINER_STRONG_PERCENT = 17;

    private static final int DARK_CONTAINER_PERCENT = 15;

    private static final int DARK_CONTAINER_STRONG_PERCENT = 22;

    private static final long OPAQUE = 0xFF000000L;

    private static final int RGB_MASK = 0xFFFFFF;

    private static final int CHANNEL_MASK = 0xFF;

    private static final int RED_SHIFT = 16;

    private static final int GREEN_SHIFT = 8;

    private static final int PERCENT = 100;

    private AccentColors() {
    }

    static boolean isStock(long argb) {
        return argb == LIGHT_SOLID || argb == DARK_SOLID || argb == DARK_TEXT || argb == LIGHT_CONTAINER
                || argb == LIGHT_CONTAINER_STRONG || argb == DARK_CONTAINER || argb == DARK_CONTAINER_STRONG;
    }

    static int systemTone(long argb) {
        if (argb == LIGHT_SOLID || argb == DARK_SOLID) {
            return android.R.color.system_accent1_600;
        }
        if (argb == DARK_TEXT || argb == LIGHT_CONTAINER_STRONG) {
            return android.R.color.system_accent1_200;
        }
        if (argb == LIGHT_CONTAINER) {
            return android.R.color.system_accent1_100;
        }
        if (argb == DARK_CONTAINER) {
            return android.R.color.system_accent1_800;
        }
        if (argb == DARK_CONTAINER_STRONG) {
            return android.R.color.system_accent1_700;
        }
        return 0;
    }

    static long remap(long argb, int accent) {
        if (argb == LIGHT_SOLID || argb == DARK_SOLID) {
            return opaque(accent);
        }
        if (argb == DARK_TEXT) {
            return opaque(blend(accent, WHITE, DARK_TEXT_LIGHTEN_PERCENT));
        }
        if (argb == LIGHT_CONTAINER) {
            return opaque(blend(WHITE, accent, LIGHT_CONTAINER_PERCENT));
        }
        if (argb == LIGHT_CONTAINER_STRONG) {
            return opaque(blend(WHITE, accent, LIGHT_CONTAINER_STRONG_PERCENT));
        }
        if (argb == DARK_CONTAINER) {
            return opaque(blend(DARK_BASE, accent, DARK_CONTAINER_PERCENT));
        }
        if (argb == DARK_CONTAINER_STRONG) {
            return opaque(blend(DARK_BASE, accent, DARK_CONTAINER_STRONG_PERCENT));
        }
        return argb;
    }

    static int blend(int base, int over, int overPercent) {
        return (mix(base >> RED_SHIFT, over >> RED_SHIFT, overPercent) << RED_SHIFT)
                | (mix(base >> GREEN_SHIFT, over >> GREEN_SHIFT, overPercent) << GREEN_SHIFT)
                | mix(base, over, overPercent);
    }

    private static int mix(int base, int over, int overPercent) {
        return (((base & CHANNEL_MASK) * (PERCENT - overPercent)) + ((over & CHANNEL_MASK) * overPercent)) / PERCENT;
    }

    private static long opaque(int rgb) {
        return OPAQUE | (rgb & RGB_MASK);
    }

}
