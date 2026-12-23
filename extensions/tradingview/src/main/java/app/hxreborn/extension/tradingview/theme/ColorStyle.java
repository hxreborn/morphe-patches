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

import android.annotation.TargetApi;
import android.os.Build;

public enum ColorStyle {

    OFF("Off"),

    NEUTRAL("Neutral"),

    BALANCE("Balance"),

    VIVID("Vivid");

    private final String label;

    ColorStyle(String label) {
        this.label = label;
    }

    public String label() {
        return this.label;
    }

    public static ColorStyle fromName(String name) {
        for (ColorStyle style : values()) {
            if (style.name().equals(name)) {
                return style;
            }
        }
        return OFF;
    }

    boolean hasColoredFills() {
        return this != NEUTRAL;
    }

    boolean hasColoredCards() {
        return this == BALANCE;
    }

    double lightestSurfaceTone() {
        return (this == VIVID) ? 98.5 : 98;
    }

    @TargetApi(Build.VERSION_CODES.S)
    int[] surfaceShadeIds() {
        return switch (this) {
            case VIVID -> SystemShades.accent2();
            case BALANCE -> SystemShades.neutral2();
            default -> SystemShades.neutral1();
        };
    }

    @TargetApi(Build.VERSION_CODES.S)
    int[] accentShadeIds() {
        return (this == NEUTRAL) ? SystemShades.accent2() : SystemShades.accent1();
    }

    @TargetApi(Build.VERSION_CODES.S)
    int[] containerShadeIds() {
        return (this == VIVID) ? SystemShades.accent1() : SystemShades.accent2();
    }

}
