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
package app.hxreborn.extension.tradingview.theme;

import java.util.Set;

final class HostColorMapper {

    private static final int RGB_MASK = 0xFFFFFF;

    private static final double DARKEST_TONE = 6;

    private static final double DARK_RANGE_END = 20;

    private static final double LIGHT_RANGE_START = 90;

    private static final double CONTROL_TONE_ON_LIGHT = 40;

    private static final double CONTROL_TONE_ON_DARK = 80;

    private static final double CONTAINER_TONE_ON_LIGHT = 90;

    private static final double CONTAINER_TONE_ON_DARK = 30;

    private static final double CARD_TONE_ON_LIGHT = 93;

    private static final double CARD_TONE_ON_DARK = 20;

    private static final double MIDDLE_TONE = 50;

    private static final double MAX_TONE = 100;

    private static final Set<Integer> BRAND_BLUES = Set.of(0xE3EFFD, 0xBBD9FB, 0x90BFF9, 0x5B9CF6, 0x3179F5, 0x2962FF,
            0x1E53E5, 0x1848CC, 0x143EB2, 0x0C3299, 0x82B1FF, 0x448AFF, 0x143A87, 0x142E61, 0x132042, 0x19597C);

    private final ToneRamp surfaces;

    private final ToneRamp accents;

    private final ToneRamp containers;

    private final ColorStyle style;

    HostColorMapper(ColorStyle style, ToneRamp surfaces, ToneRamp accents, ToneRamp containers) {
        this.style = style;
        this.surfaces = surfaces;
        this.accents = accents;
        this.containers = containers;
    }

    boolean hasColoredFills() {
        return this.style.hasColoredFills();
    }

    int recolor(int color) {
        if (isGray(color)) {
            return withAlphaOf(color, this.surfaces.colorAt(surfaceTone(ToneRamp.tone(color))));
        }
        if (BRAND_BLUES.contains(color & RGB_MASK)) {
            return withAlphaOf(color, this.accents.colorAt(ToneRamp.tone(color)));
        }
        return color;
    }

    int recolorControl(int color) {
        if (!hasColoredFills()) {
            return recolor(color);
        }
        boolean onLight = ToneRamp.tone(color) < MIDDLE_TONE;
        return withAlphaOf(color, this.accents.colorAt(onLight ? CONTROL_TONE_ON_LIGHT : CONTROL_TONE_ON_DARK));
    }

    int recolorContainer(int color) {
        return hasColoredFills() ? containerColor(color, CONTAINER_TONE_ON_LIGHT, CONTAINER_TONE_ON_DARK)
                : recolor(color);
    }

    int recolorCard(int color) {
        return this.style.hasColoredCards() ? containerColor(color, CARD_TONE_ON_LIGHT, CARD_TONE_ON_DARK) : color;
    }

    private int containerColor(int color, double toneOnLight, double toneOnDark) {
        boolean onLight = ToneRamp.tone(color) > MIDDLE_TONE;
        return withAlphaOf(color, this.containers.colorAt(onLight ? toneOnLight : toneOnDark));
    }

    private double surfaceTone(double tone) {
        if (tone < DARK_RANGE_END) {
            return DARKEST_TONE + tone * (DARK_RANGE_END - DARKEST_TONE) / DARK_RANGE_END;
        }
        if (tone > LIGHT_RANGE_START) {
            return LIGHT_RANGE_START + (tone - LIGHT_RANGE_START)
                    * (this.style.lightestSurfaceTone() - LIGHT_RANGE_START) / (MAX_TONE - LIGHT_RANGE_START);
        }
        return tone;
    }

    private static boolean isGray(int color) {
        int blue = color & 0xFF;
        return ((color >> 8) & 0xFF) == blue && ((color >> 16) & 0xFF) == blue;
    }

    private static int withAlphaOf(int alphaSource, int color) {
        return (alphaSource & ~RGB_MASK) | (color & RGB_MASK);
    }

}
