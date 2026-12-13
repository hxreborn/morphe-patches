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
package app.hxreborn.extension.protonauthenticator.loading;

import android.annotation.TargetApi;
import android.graphics.Color;
import android.graphics.ColorSpace;
import android.os.Build;

import app.hxreborn.extension.proton.loading.LoadingIndicator;

@SuppressWarnings("unused")
public final class LoadingIndicatorContainer {

    private static final float PRIMARY_MAX_CHROMA = 36f;

    private static final float LIGHT_PRIMARY_CONTAINER_TONE = 90f;

    private static final float DARK_PRIMARY_CONTAINER_TONE = 30f;

    private static final float RED_LUMA = 0.299f;

    private static final float GREEN_LUMA = 0.587f;

    private static final float BLUE_LUMA = 0.114f;

    private static final float LIGHT_SURFACE_MIN_LUMA = 127.5f;

    private static final long ARGB_MASK = 0xFFFFFFFFL;

    private LoadingIndicatorContainer() {

    }

    public static long containerColor(long surfaceColor, long accentColor) {
        if (!LoadingIndicator.isEnabled() || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return surfaceColor;
        }

        final float tone = (isLight(argb(surfaceColor))) ? LIGHT_PRIMARY_CONTAINER_TONE : DARK_PRIMARY_CONTAINER_TONE;
        final int container = toneWithMaxChroma(argb(accentColor), PRIMARY_MAX_CHROMA, tone);
        return (container & ARGB_MASK) << 32;
    }

    @SuppressWarnings("SameParameterValue")
    @TargetApi(Build.VERSION_CODES.O)
    static int toneWithMaxChroma(int argb, float maxChroma, float tone) {
        final ColorSpace lab = ColorSpace.get(ColorSpace.Named.CIE_LAB);
        final float[] components = Color.valueOf(argb).convert(lab).getComponents();
        final double chroma = Math.hypot(components[1], components[2]);
        final float scale = (chroma > maxChroma) ? (float) (maxChroma / chroma) : 1f;
        return Color.valueOf(tone, components[1] * scale, components[2] * scale, 1f, lab)
            .convert(ColorSpace.get(ColorSpace.Named.SRGB))
            .toArgb();
    }

    private static boolean isLight(int argb) {
        return RED_LUMA * Color.red(argb) + GREEN_LUMA * Color.green(argb)
                + BLUE_LUMA * Color.blue(argb) >= LIGHT_SURFACE_MIN_LUMA;
    }

    private static int argb(long packedColor) {
        return (int) (packedColor >>> 32);
    }

}
