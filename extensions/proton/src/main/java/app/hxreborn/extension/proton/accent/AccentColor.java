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
package app.hxreborn.extension.proton.accent;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.Color;
import android.graphics.ColorSpace;
import android.os.Build;
import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.proton.PatchSettings;

@SuppressLint("UseRequiresApi")
@SuppressWarnings("unused")
public final class AccentColor {

    public static final int STOCK_DARK_ACCENT = 0xFF9292F9;

    public static final int STOCK_LIGHT_ACCENT = 0xFF6D4AFF;

    static final String STOCK = "";
    static final String SYSTEM = "system";

    static final String PREFERENCE_KEY = "accent_color";

    private static final long ARGB_MASK = 0xFFFFFFFFL;

    private static final double MAX_CHROMA_SCALE = 2.5;

    private static final double MIN_PRESET_CHROMA = 1;

    private static final double MIN_LIGHTNESS_SCALE = 0.6;

    private static final double MAX_LIGHTNESS_SCALE = 1.4;

    private static final int LIGHTEST_FILL = 0xFF7350FF;

    private static final float MAX_LIGHTNESS = 100;

    private static final double GAMUT_TOLERANCE = 2;

    private static final int GAMUT_STEPS = 10;

    private static final Map<Integer, Integer> TRANSFORMED_BRAND_COLORS = new ConcurrentHashMap<>();

    private AccentColor() {

    }

    public static boolean isPatched() {
        return false;
    }

    static boolean isSystemAccentAvailable() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    static String getPreset() {
        return (isPatched()) ? PatchSettings.getString(PREFERENCE_KEY, STOCK) : STOCK;
    }

    public static void setPreset(String preset) {
        PatchSettings.setString(PREFERENCE_KEY, preset);
        TRANSFORMED_BRAND_COLORS.clear();
    }

    public static int getAccentColor(boolean dark) {
        return resolveAccentColor(getPreset(), dark);
    }

    static int resolveAccentColor(String preset, boolean dark) {
        return resolveBrandColor(preset, (dark) ? STOCK_DARK_ACCENT : STOCK_LIGHT_ACCENT);
    }

    static int resolveBrandColor(String preset, int stockColor) {
        final LabAdjustment adjustment = computeLabAdjustment(preset);
        return (adjustment != null) ? applyLabAdjustment(stockColor, adjustment) : stockColor;
    }

    static int resolvePresetColor(String preset) {
        return (SYSTEM.equals(preset)) ? getSystemAccentColor() : parseColorOrZero(preset);
    }

    public static long transformBrandColor(long original) {
        try {
            final LabAdjustment adjustment = computeLabAdjustment(getPreset());
            if (adjustment == null) {
                return original;
            }

            final int source = (int) original;
            Integer accentColor = TRANSFORMED_BRAND_COLORS.get(source);
            if (accentColor == null) {
                accentColor = applyLabAdjustment(source, adjustment);
                TRANSFORMED_BRAND_COLORS.put(source, accentColor);
            }

            return accentColor & ARGB_MASK;
        } catch (Throwable ex) {
            return original;
        }
    }

    public static int transformBrandColorArgb(int original) {
        return (int) transformBrandColor(original & ARGB_MASK);
    }

    public static long transformPackedBrandColor(long original) {
        final long argb = original >>> 32;
        final long transformed = transformBrandColor(argb);
        return (transformed != argb) ? (transformed << 32) | (original & ARGB_MASK) : original;
    }

    public static boolean hasCustomAccent() {
        return computeLabAdjustment(getPreset()) != null;
    }

    public static int transformedStockDarkAccent() {
        return resolveBrandColor(getPreset(), STOCK_DARK_ACCENT);
    }

    public static Map<Integer, Integer> transformedBrandColors() {
        return new HashMap<>(TRANSFORMED_BRAND_COLORS);
    }

    private static LabAdjustment computeLabAdjustment(String preset) {
        if (preset == null || preset.isEmpty()) {
            return null;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return null;
        }

        final int picked = resolvePresetColor(preset);
        if (picked == 0) {
            return null;
        }

        final float[] pickedLab = argbToLab(picked);
        final float[] stockLab = argbToLab(STOCK_DARK_ACCENT);
        final double pickedChroma = Math.hypot(pickedLab[1], pickedLab[2]);
        if (pickedChroma < MIN_PRESET_CHROMA) {
            return null;
        }

        final double stockChroma = Math.hypot(stockLab[1], stockLab[2]);
        final double lightnessScale = Math.min(MAX_LIGHTNESS_SCALE, pickedLab[0] / stockLab[0]);
        return new LabAdjustment(Math.atan2(pickedLab[2], pickedLab[1]),
                Math.min(MAX_CHROMA_SCALE, pickedChroma / stockChroma), Math.max(MIN_LIGHTNESS_SCALE, lightnessScale),
                Math.max(MIN_LIGHTNESS_SCALE * brightness(picked), lightnessScale), stockChroma);
    }

    private static float brightness(int argb) {
        return Math.max(Color.red(argb), Math.max(Color.green(argb), Color.blue(argb))) / 255f;
    }

    @TargetApi(Build.VERSION_CODES.S)
    private static int getSystemAccentColor() {
        if (!isSystemAccentAvailable()) {
            return 0;
        }

        final Context context = Utils.getContext();
        return (context != null) ? context.getColor(android.R.color.system_accent1_500) : 0;
    }

    private static int parseColorOrZero(String color) {
        try {
            return Color.parseColor(color);
        } catch (Throwable ex) {
            return 0;
        }
    }

    @TargetApi(Build.VERSION_CODES.O)
    private static int applyLabAdjustment(int argb, LabAdjustment adjustment) {
        final float[] labComponents = argbToLab(argb);
        final double lightnessScale = (labComponents[0] > argbToLab(LIGHTEST_FILL)[0]) ? adjustment.lightnessScale
                : adjustment.fillLightnessScale;
        final float lightness = (float) Math.max(0, Math.min(MAX_LIGHTNESS, labComponents[0] * lightnessScale));
        final double sourceChroma = Math.hypot(labComponents[1], labComponents[2]);
        final double boost = 1 + (adjustment.chromaScale - 1) * Math.min(1, sourceChroma / adjustment.stockChroma);
        final double requested = sourceChroma * boost;
        final double chroma = fitChromaToGamut(lightness, requested, adjustment.hueRadians, labComponents[3]);

        return labToArgb(lightness, chroma, adjustment.hueRadians, labComponents[3]);
    }

    @TargetApi(Build.VERSION_CODES.O)
    private static double fitChromaToGamut(float lightness, double chroma, double hue, float alpha) {
        if (isInGamut(lightness, chroma, hue, alpha)) {
            return chroma;
        }

        double low = 0;
        double high = chroma;
        for (int step = 0; step < GAMUT_STEPS; step++) {
            final double middle = (low + high) / 2;
            if (isInGamut(lightness, middle, hue, alpha)) {
                low = middle;
            } else {
                high = middle;
            }
        }

        return low;
    }

    @TargetApi(Build.VERSION_CODES.O)
    private static boolean isInGamut(float lightness, double chroma, double hue, float alpha) {
        final float[] roundTrip = argbToLab(labToArgb(lightness, chroma, hue, alpha));
        return Math.abs(roundTrip[0] - lightness) <= GAMUT_TOLERANCE
                && Math.hypot(roundTrip[1], roundTrip[2]) >= chroma - GAMUT_TOLERANCE;
    }

    @TargetApi(Build.VERSION_CODES.O)
    private static int labToArgb(float lightness, double chroma, double hue, float alpha) {
        return Color
            .valueOf(lightness, (float) (chroma * Math.cos(hue)), (float) (chroma * Math.sin(hue)), alpha,
                    getLabColorSpace())
            .convert(ColorSpace.get(ColorSpace.Named.SRGB))
            .toArgb();
    }

    @TargetApi(Build.VERSION_CODES.O)
    private static float[] argbToLab(int argb) {
        return Color.valueOf(argb).convert(getLabColorSpace()).getComponents();
    }

    @TargetApi(Build.VERSION_CODES.O)
    private static ColorSpace getLabColorSpace() {
        return ColorSpace.get(ColorSpace.Named.CIE_LAB);
    }

    private static final class LabAdjustment {

        final double hueRadians;

        final double chromaScale;

        final double lightnessScale;

        final double fillLightnessScale;

        final double stockChroma;

        LabAdjustment(double hueRadians, double chromaScale, double lightnessScale, double fillLightnessScale,
                double stockChroma) {
            this.hueRadians = hueRadians;
            this.chromaScale = chromaScale;
            this.lightnessScale = lightnessScale;
            this.fillLightnessScale = fillLightnessScale;
            this.stockChroma = stockChroma;
        }

    }

}
