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

    public static final String FLOATING_NAVIGATION_BAR = "Floating navigation bar";

    public static final String HIDE_NAVIGATION_BUTTONS = "Hide navigation buttons";

    public static final String REMOVE_PROMOTIONAL_POPUPS = "Remove promotional popups";

    public static final String REMOVE_BUNDLE_DEALS = "Remove bundle deals";

    public static final String HIDE_SUPER_DEALS = "Hide SuperDeals";

    public static final String REMOVE_SPONSORED_ITEMS = "Remove sponsored items";

    public static final String SKIP_SPLASH_PROMOTIONS = "Skip splash promotions";

    public static final String USE_DAILY_SPIN = "Use daily spin";

    public static final String CLAIM_GOGO_MATCH_CHECK_IN = "Claim GoGo Match check-in";

    public static final String PAY_IN_USD_AT_CHECKOUT = "Pay in USD at checkout";

    public static final List<String> SWITCH_KEYS = Collections.unmodifiableList(Arrays.asList(REMOVE_SPONSORED_ITEMS,
            REMOVE_BUNDLE_DEALS, HIDE_SUPER_DEALS, DISABLE_ANALYTICS, DISABLE_UPDATE_PROMPTS, ENABLE_IMAGE_SAVING,
            REMOVE_PROMOTIONAL_POPUPS, SKIP_SPLASH_PROMOTIONS, COLLECT_DAILY_COINS, USE_DAILY_SPIN,
            CLAIM_GOGO_MATCH_CHECK_IN, PAY_IN_USD_AT_CHECKOUT, FLOATING_NAVIGATION_BAR));

    private AppliedPatches() {
    }

    static List<String> patchNames() {
        return Arrays.asList(collectDailyCoinsName(), disableAnalyticsName(), disableUpdatePromptsName(),
                enableImageSavingName(), darkThemeName(), floatingNavigationBarName(), gmsCoreSupportName(),
                hideNavigationButtonsName(), removePromotionalPopupsName(), removeBundleDealsName(),
                removeSponsoredItemsName(), skipSplashPromotionsName(), spoofSignatureName(), useDailySpinName(),
                claimGoGoMatchCheckInName(), payInUsdAtCheckoutName());
    }

    private static String metadata(String key, boolean description) {
        return null;
    }

    static boolean isApplied(String key) {
        return name(key) != null;
    }

    static String name(String key) {
        return metadata(key, false);
    }

    static String description(String key) {
        return metadata(key, true);
    }

    public static boolean collectDailyCoins() {
        return isApplied("collectDailyCoins");
    }

    public static String collectDailyCoinsName() {
        return name("collectDailyCoins");
    }

    public static String collectDailyCoinsDescription() {
        return description("collectDailyCoins");
    }

    public static boolean disableAnalytics() {
        return isApplied("disableAnalytics");
    }

    public static String disableAnalyticsName() {
        return name("disableAnalytics");
    }

    public static String disableAnalyticsDescription() {
        return description("disableAnalytics");
    }

    public static boolean disableUpdatePrompts() {
        return isApplied("disableUpdatePrompts");
    }

    public static String disableUpdatePromptsName() {
        return name("disableUpdatePrompts");
    }

    public static String disableUpdatePromptsDescription() {
        return description("disableUpdatePrompts");
    }

    public static boolean enableImageSaving() {
        return isApplied("enableImageSaving");
    }

    public static String enableImageSavingName() {
        return name("enableImageSaving");
    }

    public static String enableImageSavingDescription() {
        return description("enableImageSaving");
    }

    public static boolean darkTheme() {
        return isApplied("darkTheme");
    }

    public static String darkThemeName() {
        return name("darkTheme");
    }

    public static String darkThemeDescription() {
        return description("darkTheme");
    }

    public static boolean floatingNavigationBar() {
        return isApplied("floatingNavigationBar");
    }

    public static String floatingNavigationBarName() {
        return name("floatingNavigationBar");
    }

    public static String floatingNavigationBarDescription() {
        return description("floatingNavigationBar");
    }

    public static boolean hideNavigationButtons() {
        return isApplied("hideNavigationButtons");
    }

    public static String hideNavigationButtonsName() {
        return name("hideNavigationButtons");
    }

    public static String hideNavigationButtonsDescription() {
        return description("hideNavigationButtons");
    }

    public static String gmsCoreSupportName() {
        return name("gmsCoreSupport");
    }

    public static boolean removePromotionalPopups() {
        return isApplied("removePromotionalPopups");
    }

    public static String removePromotionalPopupsName() {
        return name("removePromotionalPopups");
    }

    public static String removePromotionalPopupsDescription() {
        return description("removePromotionalPopups");
    }

    public static boolean removeBundleDeals() {
        return isApplied("removeBundleDeals");
    }

    public static String removeBundleDealsName() {
        return name("removeBundleDeals");
    }

    public static String removeBundleDealsDescription() {
        return description("removeBundleDeals");
    }

    public static boolean removeSponsoredItems() {
        return isApplied("removeSponsoredItems");
    }

    public static String removeSponsoredItemsName() {
        return name("removeSponsoredItems");
    }

    public static String removeSponsoredItemsDescription() {
        return description("removeSponsoredItems");
    }

    public static boolean skipSplashPromotions() {
        return isApplied("skipSplashPromotions");
    }

    public static String skipSplashPromotionsName() {
        return name("skipSplashPromotions");
    }

    public static String skipSplashPromotionsDescription() {
        return description("skipSplashPromotions");
    }

    public static String spoofSignatureName() {
        return name("spoofSignature");
    }

    public static boolean claimGoGoMatchCheckIn() {
        return isApplied("claimGoGoMatchCheckIn");
    }

    public static String claimGoGoMatchCheckInName() {
        return name("claimGoGoMatchCheckIn");
    }

    public static String claimGoGoMatchCheckInDescription() {
        return description("claimGoGoMatchCheckIn");
    }

    public static boolean payInUsdAtCheckout() {
        return isApplied("payInUsdAtCheckout");
    }

    public static String payInUsdAtCheckoutName() {
        return name("payInUsdAtCheckout");
    }

    public static String payInUsdAtCheckoutDescription() {
        return description("payInUsdAtCheckout");
    }

    public static boolean useDailySpin() {
        return isApplied("useDailySpin");
    }

    public static String useDailySpinName() {
        return name("useDailySpin");
    }

    public static String useDailySpinDescription() {
        return description("useDailySpin");
    }

}
