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
package app.hxreborn.extension.tradingview.chart;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import android.content.Context;
import android.webkit.WebView;

import app.hxreborn.extension.tradingview.PatchSettings;

public final class ChartRefresh {

    static final Set<String> ANY_ORIGIN_RULES = Collections.singleton("*");

    private static final Set<WebView> PAGES = Collections.newSetFromMap(new WeakHashMap<>());

    private ChartRefresh() {
    }

    static void attach(WebView page) {
        PAGES.add(page);
        addStartScript(page, PatchSettings.chartRefreshRate(page.getContext()).script(), ANY_ORIGIN_RULES);
    }

    public static void applySavedRate(Context context) {
        String script = PatchSettings.chartRefreshRate(context).script();
        for (WebView page : PAGES) {
            addStartScript(page, script, ANY_ORIGIN_RULES);
            page.evaluateJavascript(script, null);
        }
    }

    public static boolean supportsStartScripts() {
        return false;
    }

    public static void addStartScript(WebView page, String script, Set<String> originRules) {
    }

}
