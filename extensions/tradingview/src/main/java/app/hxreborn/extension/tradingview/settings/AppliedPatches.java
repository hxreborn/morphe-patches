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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused")
public final class AppliedPatches {

    public static final String HIDE_COMMUNITY_TAB = "hideCommunityTab";

    public static final String HIDE_BROKER_UI = "hideBrokerUi";

    public static final String HIDE_BUY_SELL_BAR = "hideBuySellBar";

    public static final String HIDE_MENU_ROWS = "hideMenuRows";

    public static final String HIDE_MINDS_IDEAS_TABS = "hideMindsIdeasTabs";

    public static final String FLOATING_NAVIGATION_BAR = "floatingNavigationBar";

    public static final String HIDE_UPGRADE_PROMOTIONS = "hideUpgradePromotions";

    public static final String HIDE_WATCHLIST_BAR = "hideWatchlistBar";

    public static final String MATERIAL_YOU_COLORS = "materialYouColors";

    public static final String REMOVE_RATING_PROMPT = "removeRatingPrompt";

    public static final String SHOW_ULTIMATE_BADGE = "showUltimateBadge";

    public static final String SKIP_CHART_TOUR = "skipChartTour";

    public static final String SKIP_SIGN_UP = "skipSignUp";

    public static final String START_TAB = "startTab";

    public static final String UNLOCK_CHART_FEATURES = "unlockChartFeatures";

    private static final List<String> KEYS = Collections.unmodifiableList(Arrays.asList("disableAnalytics",
            "fixGoogleSignIn", FLOATING_NAVIGATION_BAR, "gmsCoreSupport", "hideAds", HIDE_BROKER_UI, HIDE_BUY_SELL_BAR,
            HIDE_COMMUNITY_TAB, HIDE_MENU_ROWS, HIDE_MINDS_IDEAS_TABS, HIDE_UPGRADE_PROMOTIONS, HIDE_WATCHLIST_BAR,
            MATERIAL_YOU_COLORS, REMOVE_RATING_PROMPT, SHOW_ULTIMATE_BADGE, SKIP_CHART_TOUR, SKIP_SIGN_UP,
            "spoofSignature", START_TAB, UNLOCK_CHART_FEATURES));

    private AppliedPatches() {
    }

    private static String metadata(String key, boolean description) {
        return null;
    }

    public static List<String> keys() {
        return KEYS;
    }

    public static boolean isApplied(String key) {
        return name(key) != null;
    }

    public static String name(String key) {
        return metadata(key, false);
    }

    public static String description(String key) {
        return metadata(key, true);
    }

}
