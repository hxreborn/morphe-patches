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
package app.hxreborn.extension.protonmail.theme.webview;

import java.util.Map;

import android.graphics.Color;
import android.view.View;
import android.webkit.WebView;
import app.morphe.extension.shared.Logger;

import app.hxreborn.extension.proton.WebAssets;
import app.hxreborn.extension.proton.accent.AccentColor;
import app.hxreborn.extension.proton.theme.AmoledTheme;
import app.hxreborn.extension.proton.theme.PatchesTheme;

@SuppressWarnings("unused")
public final class WebSettingsTheme {

    private static final int STYLE_CHECK_INTERVAL_MS = 100;

    private static final int WEBVIEW_VISIBILITY_TIMEOUT_MS = 2500;

    private WebSettingsTheme() {

    }

    public static void hideBeforeStyling(WebView view) {
        try {
            if (view == null || !hasEnabledStyle(view)) {
                return;
            }

            view.setVisibility(View.INVISIBLE);
            view.postDelayed(() -> view.setVisibility(View.VISIBLE), WEBVIEW_VISIBILITY_TIMEOUT_MS);
        } catch (Throwable ex) {
            Logger.printException(() -> "Could not hide the settings web view before styling", ex);
        }
    }

    public static void injectEnabledStyles(WebView view) {
        try {
            if (view == null) {
                return;
            }

            injectAmoledStyle(view);
            injectAccentStyle(view);
            if (AccentColor.hasCustomAccent()) {
                showWhenAccentStyled(view);
            } else {
                view.setVisibility(View.VISIBLE);
            }
        } catch (Throwable ex) {
            Logger.printException(() -> "Could not style the settings web view", ex);
        }
    }

    private static boolean hasEnabledStyle(WebView view) {
        return isAmoledActive(view) || AccentColor.hasCustomAccent();
    }

    private static boolean isAmoledActive(WebView view) {
        return AmoledTheme.isEnabled() && PatchesTheme.isAppNightMode(view.getContext());
    }

    private static void injectAmoledStyle(WebView view) {
        if (!isAmoledActive(view)) {
            return;
        }
        view.evaluateJavascript(WebAssets.AMOLED_WEBVIEW, null);
    }

    private static void injectAccentStyle(WebView view) {
        try {
            if (!AccentColor.hasCustomAccent()) {
                return;
            }

            final float[] stockHsl = argbToHsl(AccentColor.STOCK_DARK_ACCENT);
            final float[] accentHsl = argbToHsl(AccentColor.transformedStockDarkAccent());
            final float saturationScale = (stockHsl[1] != 0) ? accentHsl[1] / stockHsl[1] : 1;

            view.evaluateJavascript(WebAssets.ACCENT_RECOLOR.replace("__TONES__", serializeColorMap())
                .replace("__SHIFT__", Float.toString(accentHsl[0] - stockHsl[0]))
                .replace("__SATURATION__", Float.toString(saturationScale)), null);
        } catch (Throwable ex) {
            Logger.printException(() -> "Could not style the settings web view", ex);
        }
    }

    private static float[] argbToHsl(int argb) {
        final float red = Color.red(argb) / 255f;
        final float green = Color.green(argb) / 255f;
        final float blue = Color.blue(argb) / 255f;
        final float max = Math.max(red, Math.max(green, blue));
        final float min = Math.min(red, Math.min(green, blue));
        final float delta = max - min;
        final float lightness = (max + min) / 2f;
        if (delta == 0) {
            return new float[] { 0, 0, lightness };
        }

        final float saturation = (lightness > 0.5f) ? delta / (2f - max - min) : delta / (max + min);
        final float hue;
        if (max == red) {
            hue = (green - blue) / delta + ((green < blue) ? 6 : 0);
        } else if (max == green) {
            hue = (blue - red) / delta + 2;
        } else {
            hue = (red - green) / delta + 4;
        }

        return new float[] { hue * 60f, saturation, lightness };
    }

    private static String serializeColorMap() {
        final StringBuilder map = new StringBuilder("{");
        for (Map.Entry<Integer, Integer> entry : AccentColor.transformedBrandColors().entrySet()) {
            if (map.length() > 1) {
                map.append(',');
            }
            map.append('\'')
                .append(rgbChannelString(entry.getKey()))
                .append("':'")
                .append(rgbChannelString(entry.getValue()))
                .append('\'');
        }

        return map.append('}').toString();
    }

    private static String rgbChannelString(int argb) {
        return Color.red(argb) + "," + Color.green(argb) + "," + Color.blue(argb);
    }

    private static void showWhenAccentStyled(WebView view) {
        if (view.getVisibility() == View.VISIBLE) {
            return;
        }

        view.evaluateJavascript(WebAssets.ACCENT_STYLE_READY, (ready) -> {
            if (Boolean.parseBoolean(ready)) {
                view.setVisibility(View.VISIBLE);
            } else {
                view.postDelayed(() -> showWhenAccentStyled(view), STYLE_CHECK_INTERVAL_MS);
            }
        });
    }

}
