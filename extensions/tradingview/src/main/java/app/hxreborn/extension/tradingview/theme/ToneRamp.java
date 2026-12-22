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

import android.content.res.Resources;

final class ToneRamp {

    private static final int CHANNEL_MAX = 255;

    private static final double RED_WEIGHT = 0.2126;

    private static final double GREEN_WEIGHT = 0.7152;

    private static final double BLUE_WEIGHT = 0.0722;

    private final int[] shades;

    private final double[] luminances;

    ToneRamp(int[] lightestFirst) {
        this.shades = lightestFirst;
        this.luminances = new double[lightestFirst.length];
        for (int index = 0; index < lightestFirst.length; index++) {
            this.luminances[index] = luminance(lightestFirst[index]);
        }
    }

    static ToneRamp of(Resources resources, int[] shadeIds) {
        int[] shades = new int[shadeIds.length];
        for (int index = 0; index < shadeIds.length; index++) {
            shades[index] = resources.getColor(shadeIds[index], null);
        }
        return new ToneRamp(shades);
    }

    int colorAt(double tone) {
        double target = luminanceOfTone(tone);
        for (int index = 1; index < this.shades.length; index++) {
            double darker = this.luminances[index];
            if (target >= darker) {
                double lighter = this.luminances[index - 1];
                double lighterShare = (lighter > darker) ? Math.min(1, (target - darker) / (lighter - darker)) : 0;
                return mix(this.shades[index], this.shades[index - 1], lighterShare);
            }
        }
        return this.shades[this.shades.length - 1];
    }

    static double tone(int color) {
        double luminance = luminance(color);
        return (luminance > 216.0 / 24389) ? 116 * Math.cbrt(luminance) - 16 : luminance * 24389 / 27;
    }

    private static double luminanceOfTone(double tone) {
        return (tone > 8) ? Math.pow((tone + 16) / 116, 3) : tone * 27 / 24389;
    }

    private static double luminance(int color) {
        return RED_WEIGHT * linear(color >> 16) + GREEN_WEIGHT * linear(color >> 8) + BLUE_WEIGHT * linear(color);
    }

    private static int mix(int darker, int lighter, double lighterShare) {
        int mixed = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            double channel = linear(darker >> shift) * (1 - lighterShare) + linear(lighter >> shift) * lighterShare;
            mixed |= gammaEncoded(channel) << shift;
        }
        return mixed;
    }

    private static double linear(int channel) {
        double value = (double) (channel & CHANNEL_MAX) / CHANNEL_MAX;
        return (value <= 0.04045) ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
    }

    private static int gammaEncoded(double linear) {
        double value = (linear <= 0.0031308) ? linear * 12.92 : 1.055 * Math.pow(linear, 1 / 2.4) - 0.055;
        return (int) Math.round(Math.max(0, Math.min(1, value)) * CHANNEL_MAX);
    }

}
