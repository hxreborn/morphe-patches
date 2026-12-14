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
package app.hxreborn.extension.tradingview.settings;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused")
public final class AppliedPatches {

    public static final String HIDE_COMMUNITY_TAB = "hideCommunityTab";

    public static final String HIDE_BROKER_UI = "hideBrokerUi";

    public static final String HIDE_MENU_ROWS = "hideMenuRows";

    public static final String HIDE_MINDS_IDEAS_TABS = "hideMindsIdeasTabs";

    public static final String FLOATING_NAVIGATION_BAR = "floatingNavigationBar";

    private static final List<String> KEYS = Collections.unmodifiableList(
            Arrays.asList("disableAnalytics", "fixGoogleSignIn", FLOATING_NAVIGATION_BAR, "gmsCoreSupport", "hideAds",
                    HIDE_BROKER_UI, HIDE_COMMUNITY_TAB, HIDE_MENU_ROWS, HIDE_MINDS_IDEAS_TABS, "hideUpgradePromotions",
                    "hideWatchlistBar", "skipChartTour", "skipSignUp", "spoofSignature", "unlockChartFeatures"));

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
