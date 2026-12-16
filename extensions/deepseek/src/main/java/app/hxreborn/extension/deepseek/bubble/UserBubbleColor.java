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
package app.hxreborn.extension.deepseek.bubble;

import java.util.Locale;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class UserBubbleColor {

    static final int HEX_LENGTH = 6;

    static final String STOCK_LIGHT = "EDF3FE";

    static final String STOCK_DARK = "333333";

    private static final long COLOR_SPACE_MASK = 0x3FL;

    private static final int PACKED_COLOR_SHIFT = 32;

    private static final int OPAQUE_ALPHA = 0xFF000000;

    private static final int INVALID = -1;

    private static final int HEX_RADIX = 16;

    private static final int RED_SHIFT = 16;

    private static final int GREEN_SHIFT = 8;

    private static final int CHANNEL_MASK = 0xFF;

    private static final int ASCII_LIMIT = 128;

    private static final double CHANNEL_MAX = 255.0;

    private static final double LINEAR_CUTOFF = 0.03928;

    private static final double LINEAR_DIVISOR = 12.92;

    private static final double GAMMA_OFFSET = 0.055;

    private static final double GAMMA_DIVISOR = 1.055;

    private static final double GAMMA_EXPONENT = 2.4;

    private static final double RED_WEIGHT = 0.2126;

    private static final double GREEN_WEIGHT = 0.7152;

    private static final double BLUE_WEIGHT = 0.0722;

    private static final double LIGHT_LUMINANCE = 0.179;

    private static final long NEAR_BLACK = 0xFF0F0F0F00000000L;

    private static final long WHITE = 0xFFFFFFFF00000000L;

    private UserBubbleColor() {
    }

    public static long fill(long stock) {
        if (!isSrgb(stock)) {
            return stock;
        }
        int custom = parse(savedFor(isLight(rgb(stock))));
        return (custom == INVALID) ? stock : pack(custom);
    }

    public static long text(long stock) {
        if (!isSrgb(stock)) {
            return stock;
        }
        int custom = parse(savedFor(!isLight(rgb(stock))));
        if (custom == INVALID) {
            return stock;
        }
        return isLight(custom) ? NEAR_BLACK : WHITE;
    }

    static String savedLight() {
        return PatchSettings.text(PatchSettings.USER_BUBBLE_COLOR_LIGHT);
    }

    static String savedDark() {
        return PatchSettings.text(PatchSettings.USER_BUBBLE_COLOR_DARK);
    }

    static boolean save(String light, String dark) {
        String normalizedLight = normalize(light);
        String normalizedDark = normalize(dark);
        if (normalizedLight == null || normalizedDark == null) {
            return false;
        }
        return PatchSettings.setTexts(PatchSettings.USER_BUBBLE_COLOR_LIGHT, normalizedLight,
                PatchSettings.USER_BUBBLE_COLOR_DARK, normalizedDark);
    }

    static String normalize(String typed) {
        String digits = typed.trim().toUpperCase(Locale.ROOT);
        if (digits.isEmpty()) {
            return "";
        }
        return (parse(digits) == INVALID) ? null : digits;
    }

    static String keepHexDigits(CharSequence typed) {
        StringBuilder kept = new StringBuilder(typed.length());
        for (int index = 0; index < typed.length(); index++) {
            char character = typed.charAt(index);
            if (character < ASCII_LIMIT && Character.digit(character, HEX_RADIX) >= 0) {
                kept.append(character);
            }
        }
        return kept.toString();
    }

    static String summary(String light, String dark, String lightLabel, String darkLabel) {
        if (dark.isEmpty()) {
            return light.isEmpty() ? "" : lightLabel + " " + light;
        }
        if (light.isEmpty()) {
            return darkLabel + " " + dark;
        }
        return lightLabel + " " + light + ", " + darkLabel + " " + dark;
    }

    static int parse(String hex) {
        if (hex.length() != HEX_LENGTH || !keepHexDigits(hex).equals(hex)) {
            return INVALID;
        }
        return Integer.parseInt(hex, HEX_RADIX);
    }

    static boolean isLight(int rgb) {
        double luminance = RED_WEIGHT * channel(rgb >> RED_SHIFT) + GREEN_WEIGHT * channel(rgb >> GREEN_SHIFT)
                + BLUE_WEIGHT * channel(rgb);
        return luminance > LIGHT_LUMINANCE;
    }

    private static String savedFor(boolean light) {
        return PatchSettings.activeText(light ? PatchSettings.USER_BUBBLE_COLOR_LIGHT
                : PatchSettings.USER_BUBBLE_COLOR_DARK);
    }

    private static double channel(int shifted) {
        double value = (shifted & CHANNEL_MASK) / CHANNEL_MAX;
        return (value <= LINEAR_CUTOFF) ? value / LINEAR_DIVISOR
                : Math.pow((value + GAMMA_OFFSET) / GAMMA_DIVISOR, GAMMA_EXPONENT);
    }

    private static boolean isSrgb(long packed) {
        return (packed & COLOR_SPACE_MASK) == 0L;
    }

    private static int rgb(long packed) {
        return (int) (packed >>> PACKED_COLOR_SHIFT);
    }

    private static long pack(int rgb) {
        return ((long) (OPAQUE_ALPHA | rgb)) << PACKED_COLOR_SHIFT;
    }

}
