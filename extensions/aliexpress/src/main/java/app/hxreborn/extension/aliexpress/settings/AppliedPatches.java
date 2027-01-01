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
package app.hxreborn.extension.aliexpress.settings;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused")
public final class AppliedPatches {

    public static final String COLLECT_DAILY_COINS = "Collect daily coins";

    public static final String BROWSE_TASKS = "Browse tasks";

    public static final String DISABLE_ANALYTICS = "Disable analytics";

    public static final String DISABLE_UPDATE_PROMPTS = "Disable update prompts";

    public static final String ENABLE_IMAGE_SAVING = "Enable image saving";

    public static final String FIX_BACK_NAVIGATION = "Fix back navigation";

    public static final String FLOATING_NAVIGATION_BAR = "Floating navigation bar";

    public static final String HIDE_NAVIGATION_BUTTONS = "Hide navigation buttons";

    public static final String REMOVE_PROMOTIONAL_POPUPS = "Remove promotional popups";

    public static final String REMOVE_PROMOTIONAL_NOTIFICATIONS = "Remove promotional notifications";

    public static final String REMOVE_BUNDLE_DEALS = "Remove bundle deals";

    public static final String HIDE_SUPER_DEALS = "Hide SuperDeals";

    public static final String REMOVE_SPONSORED_ITEMS = "Remove sponsored items";

    public static final String SANITIZE_SHARING_LINKS = "Sanitize sharing links";

    public static final String SHOW_PRICE_RANGES = "Show price ranges";

    public static final String SKIP_SPLASH_PROMOTIONS = "Skip splash promotions";

    public static final String USE_DAILY_SPIN = "Use daily spin";

    public static final String CLAIM_GOGO_MATCH_CHECK_IN = "Claim GoGo Match check-in";

    public static final String SHOW_REWARD_MESSAGES = "Show reward messages";

    public static final List<String> SWITCH_KEYS = Collections.unmodifiableList(Arrays.asList(REMOVE_SPONSORED_ITEMS,
            REMOVE_BUNDLE_DEALS, HIDE_SUPER_DEALS, DISABLE_ANALYTICS, DISABLE_UPDATE_PROMPTS, ENABLE_IMAGE_SAVING,
            REMOVE_PROMOTIONAL_POPUPS, SKIP_SPLASH_PROMOTIONS, COLLECT_DAILY_COINS, USE_DAILY_SPIN,
            CLAIM_GOGO_MATCH_CHECK_IN, SHOW_REWARD_MESSAGES, FLOATING_NAVIGATION_BAR, SANITIZE_SHARING_LINKS,
            REMOVE_PROMOTIONAL_NOTIFICATIONS, FIX_BACK_NAVIGATION, SHOW_PRICE_RANGES));

    private static final List<String> KEYS = Collections.unmodifiableList(Arrays.asList("collectDailyCoins",
            "disableAnalytics", "disableUpdatePrompts", "enableImageSaving", "darkTheme", "fixBackNavigation",
            "floatingNavigationBar", "gmsCoreSupport", "hideNavigationButtons", "removePromotionalNotifications",
            "removePromotionalPopups", "removeBundleDeals", "removeSponsoredItems", "sanitizeSharingLinks",
            "skipSplashPromotions", "spoofSignature", "useDailySpin", "claimGoGoMatchCheckIn", "chooseCheckoutCurrency",
            "cloneApp", "showPriceRanges"));

    private AppliedPatches() {
    }

    private static String metadata(String key, boolean description) {
        return null;
    }

    static List<String> keys() {
        return KEYS;
    }

    public static boolean isApplied(String key) {
        return name(key) != null;
    }

    static String name(String key) {
        return metadata(key, false);
    }

    static String description(String key) {
        return metadata(key, true);
    }

}
