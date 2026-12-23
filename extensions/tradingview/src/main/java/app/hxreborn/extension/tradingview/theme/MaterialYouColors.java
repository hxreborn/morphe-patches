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

import java.io.IOException;
import java.util.Collections;
import java.util.Set;

import android.annotation.TargetApi;
import android.app.Application;
import android.content.res.Resources;
import android.content.res.loader.ResourcesLoader;
import android.os.Build;
import android.util.Log;
import android.webkit.WebView;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;

import app.hxreborn.extension.tradingview.PatchSettings;

@SuppressWarnings("unused")
public final class MaterialYouColors {

    private static final int BUY_BLUE = 0xFF2962FF;

    private static final int COMPOSE_ARGB_SHIFT = 32;

    private static final long COMPOSE_NON_ARGB_MASK = 0xFFFFFFFFL;

    private static final Set<String> CHART_ORIGINS = Collections.singleton("https://*.tradingview.com");

    private static volatile HostColorMapper mapper;

    private MaterialYouColors() {
    }

    public static void initialize(Application application) {
        ColorStyle style = PatchSettings.colorStyle(application);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && style != ColorStyle.OFF) {
            loadColors(application, style);
        }
    }

    public static long recolor(long composeColor) {
        return canRecolor(composeColor) ? toCompose(mapper.recolor(toArgb(composeColor))) : composeColor;
    }

    public static long recolorControl(long composeColor) {
        return (canRecolor(composeColor) && mapper.hasColoredFills())
                ? toCompose(mapper.recolorControl(toArgb(composeColor))) : composeColor;
    }

    public static long recolorCard(long composeColor) {
        return canRecolor(composeColor) ? toCompose(mapper.recolorCard(toArgb(composeColor))) : composeColor;
    }

    public static long restoreBuyBlue(long composeColor) {
        return (mapper != null) ? toCompose(BUY_BLUE) : composeColor;
    }

    public static void addChartFrameStyle(WebView view) {
        if (mapper == null) {
            return;
        }
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            Log.w(PatchSettings.LOG_TAG, "WebView does not support document start scripts, chart frame not recolored");
            return;
        }
        WebViewCompat.addDocumentStartJavaScript(view, ChartFrameStyle.script(mapper), CHART_ORIGINS);
    }

    @TargetApi(Build.VERSION_CODES.S)
    private static void loadColors(Application application, ColorStyle style) {
        Resources resources = application.getResources();
        HostColorMapper styleMapper = new HostColorMapper(style, ToneRamp.of(resources, style.surfaceShadeIds()),
                ToneRamp.of(resources, style.accentShadeIds()), ToneRamp.of(resources, style.containerShadeIds()));
        try {
            ResourcesLoader loader = HostColorTable.createLoader(application, styleMapper);
            resources.addLoaders(loader);
            application.registerActivityLifecycleCallbacks(new ColorLoaderCallbacks(loader));
            mapper = styleMapper;
        } catch (IOException | RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Cannot load Material You colors", ex);
        }
    }

    private static boolean canRecolor(long composeColor) {
        return mapper != null && (composeColor & COMPOSE_NON_ARGB_MASK) == 0;
    }

    private static int toArgb(long composeColor) {
        return (int) (composeColor >>> COMPOSE_ARGB_SHIFT);
    }

    private static long toCompose(int argb) {
        return (long) argb << COMPOSE_ARGB_SHIFT;
    }

}
