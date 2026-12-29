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
package app.hxreborn.extension.tradingview.settings;

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.tradingview.PatchSettings;

enum TradingViewSwitch implements app.hxreborn.extension.shared.patchesmenu.PatchSwitch {

    HIDE_BUY_SELL_BAR(TradingViewSection.CHART, AppliedPatches.HIDE_BUY_SELL_BAR, PatchSettings.HIDE_BUY_SELL_BAR,
            "hx_tradingview_ic_buy_sell_bar", RestartPolicy.REQUIRED),

    HIDE_COMMUNITY_TAB(TradingViewSection.INTERFACE, AppliedPatches.HIDE_COMMUNITY_TAB,
            PatchSettings.HIDE_COMMUNITY_TAB, "hx_tradingview_ic_community", RestartPolicy.REQUIRED),

    HIDE_BROKER_UI(TradingViewSection.INTERFACE, AppliedPatches.HIDE_BROKER_UI, PatchSettings.HIDE_BROKER_UI,
            "hx_tradingview_ic_brokers", RestartPolicy.REQUIRED),

    HIDE_MINDS_IDEAS_TABS(TradingViewSection.INTERFACE, AppliedPatches.HIDE_MINDS_IDEAS_TABS,
            PatchSettings.HIDE_MINDS_IDEAS_TABS, "hx_tradingview_ic_ideas", RestartPolicy.REQUIRED),

    HIDE_WATCHLIST_BAR(TradingViewSection.INTERFACE, AppliedPatches.HIDE_WATCHLIST_BAR,
            PatchSettings.HIDE_WATCHLIST_BAR, "hx_tradingview_ic_watchlist", RestartPolicy.REQUIRED),

    FLOATING_NAVIGATION_BAR(TradingViewSection.INTERFACE, AppliedPatches.FLOATING_NAVIGATION_BAR,
            PatchSettings.FLOATING_NAVIGATION_BAR, "hx_tradingview_ic_navigation", RestartPolicy.ON_LEAVE),

    SHOW_ULTIMATE_BADGE(TradingViewSection.MENU_TAB, AppliedPatches.SHOW_ULTIMATE_BADGE,
            PatchSettings.SHOW_ULTIMATE_BADGE, "hx_tradingview_ic_badge", RestartPolicy.REQUIRED),

    HIDE_UPGRADE_PROMOTIONS(TradingViewSection.PROMPTS, AppliedPatches.HIDE_UPGRADE_PROMOTIONS,
            PatchSettings.HIDE_UPGRADE_PROMOTIONS, "hx_tradingview_ic_promotions", RestartPolicy.REQUIRED),

    SKIP_CHART_TOUR(TradingViewSection.PROMPTS, AppliedPatches.SKIP_CHART_TOUR, PatchSettings.SKIP_CHART_TOUR,
            "hx_tradingview_ic_tour", RestartPolicy.REQUIRED),

    REMOVE_RATING_PROMPT(TradingViewSection.PROMPTS, AppliedPatches.REMOVE_RATING_PROMPT,
            PatchSettings.REMOVE_RATING_PROMPT, "hx_tradingview_ic_rating_prompt", RestartPolicy.REQUIRED),

    SKIP_SIGN_UP(TradingViewSection.PROMPTS, AppliedPatches.SKIP_SIGN_UP, PatchSettings.SKIP_SIGN_UP,
            "hx_tradingview_ic_sign_up", RestartPolicy.REQUIRED);

    final TradingViewSection section;

    private final String appliedKey;

    private final String preferenceKey;

    private final String iconName;

    private final RestartPolicy restartPolicy;

    TradingViewSwitch(TradingViewSection section, String appliedKey, String preferenceKey, String iconName,
            RestartPolicy restartPolicy) {
        this.section = section;
        this.appliedKey = appliedKey;
        this.preferenceKey = preferenceKey;
        this.iconName = iconName;
        this.restartPolicy = restartPolicy;
    }

    @Override
    public boolean isApplied() {
        return AppliedPatches.isApplied(this.appliedKey);
    }

    @Override
    public String patchName() {
        return AppliedPatches.name(this.appliedKey);
    }

    @Override
    public String description(Context context) {
        return AppliedPatches.description(this.appliedKey);
    }

    @Override
    public String iconName() {
        return this.iconName;
    }

    @Override
    public String key() {
        return this.preferenceKey;
    }

    @Override
    public RestartPolicy restartPolicy() {
        return this.restartPolicy;
    }

    @Override
    public boolean isEnabled(Context context) {
        return PatchSettings.isEnabled(context, this.preferenceKey);
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        if (PatchSettings.setEnabled(context, this.preferenceKey, enabled)) {
            return true;
        }
        PatchSettings.setEnabled(context, this.preferenceKey, !enabled);
        return false;
    }

}
