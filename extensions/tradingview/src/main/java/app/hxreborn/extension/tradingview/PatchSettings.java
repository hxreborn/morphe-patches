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
package app.hxreborn.extension.tradingview;

import java.util.Set;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import app.hxreborn.extension.tradingview.chart.ChartRefreshRate;
import app.hxreborn.extension.tradingview.navigation.StartTab;
import app.hxreborn.extension.tradingview.theme.ColorStyle;

public final class PatchSettings {

    public static final String LOG_TAG = "hxTradingView";

    public static final String HIDE_COMMUNITY_TAB = "hide_community_tab";

    public static final String HIDE_BROKER_UI = "hide_broker_ui";

    public static final String HIDE_BUY_SELL_BAR = "hide_buy_sell_bar";

    public static final String HIDE_REFER_FRIEND = "hide_refer_friend";

    public static final String HIDE_RATE_US = "hide_rate_us";

    public static final String HIDE_MINDS_IDEAS_TABS = "hide_minds_ideas_tabs";

    public static final String FLOATING_NAVIGATION_BAR = "floating_navigation_bar";

    public static final String HIDE_WATCHLIST_BAR = "hide_watchlist_bar";

    public static final String SHOW_ULTIMATE_BADGE = "show_ultimate_badge";

    public static final String HIDE_UPGRADE_PROMOTIONS = "hide_upgrade_promotions";

    public static final String SKIP_CHART_TOUR = "skip_chart_tour";

    public static final String REMOVE_RATING_PROMPT = "remove_rating_prompt";

    public static final String SKIP_SIGN_UP = "skip_sign_up";

    public static final String MATERIAL_YOU_COLORS = "material_you_colors";

    public static final String CHART_REFRESH_RATE = "chart_refresh_rate";

    public static final String START_TAB = "start_tab";

    static final String PREFERENCES_NAME = "hx_tradingview_patches";

    private static final Set<String> OFF_BY_DEFAULT = Set.of(HIDE_BUY_SELL_BAR, HIDE_COMMUNITY_TAB,
            HIDE_MINDS_IDEAS_TABS, FLOATING_NAVIGATION_BAR, HIDE_WATCHLIST_BAR, SHOW_ULTIMATE_BADGE);

    private PatchSettings() {
    }

    public static boolean isEnabled(Context context, String key) {
        return preferences(context).getBoolean(key, isEnabledByDefault(key));
    }

    public static boolean isEnabledByDefault(String key) {
        return !OFF_BY_DEFAULT.contains(key);
    }

    @SuppressLint("ApplySharedPref")
    public static boolean setEnabled(Context context, String key, boolean enabled) {
        return preferences(context).edit().putBoolean(key, enabled).commit();
    }

    public static ColorStyle colorStyle(Context context) {
        return ColorStyle.fromName(preferences(context).getString(MATERIAL_YOU_COLORS, ColorStyle.OFF.name()));
    }

    @SuppressLint("ApplySharedPref")
    public static void setColorStyle(Context context, ColorStyle style) {
        preferences(context).edit().putString(MATERIAL_YOU_COLORS, style.name()).commit();
    }

    public static ChartRefreshRate chartRefreshRate(Context context) {
        return ChartRefreshRate
            .fromName(preferences(context).getString(CHART_REFRESH_RATE, ChartRefreshRate.EVERY_SECOND.name()));
    }

    @SuppressLint("ApplySharedPref")
    public static void setChartRefreshRate(Context context, ChartRefreshRate rate) {
        preferences(context).edit().putString(CHART_REFRESH_RATE, rate.name()).commit();
    }

    public static StartTab startTab(Context context) {
        return StartTab.fromName(preferences(context).getString(START_TAB, StartTab.WATCHLIST.name()));
    }

    @SuppressLint("ApplySharedPref")
    public static void setStartTab(Context context, StartTab tab) {
        preferences(context).edit().putString(START_TAB, tab.name()).commit();
    }

    @SuppressLint("ApplySharedPref")
    public static void resetToDefaults(Context context) {
        preferences(context).edit().clear().commit();
    }

    @SuppressLint({ "PrivateApi", "DiscouragedPrivateApi" })
    public static Context application() {
        try {
            return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
        } catch (ReflectiveOperationException ex) {
            Log.w(LOG_TAG, "ActivityThread.currentApplication failed", ex);
            return null;
        }
    }

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

}
