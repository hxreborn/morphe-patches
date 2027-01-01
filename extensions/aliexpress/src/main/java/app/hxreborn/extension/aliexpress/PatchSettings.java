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
package app.hxreborn.extension.aliexpress;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.text.TextUtils;
import android.text.format.DateUtils;

import app.hxreborn.extension.aliexpress.navigation.NavigationTab;
import app.hxreborn.extension.aliexpress.settings.AppliedPatches;
import app.hxreborn.extension.aliexpress.theme.DarkTheme;

@SuppressWarnings("unused")
public final class PatchSettings {

    public static final String LOG_TAG = "hxAliExpress";

    public static final String PREFERENCES_NAME = "hx_aliexpress_patches";

    public static final String CHECKOUT_CURRENCY_KEY = "checkout_currency";

    public static final String APP_CURRENCY = "";

    public static final List<String> CHECKOUT_CURRENCIES = List.of(APP_CURRENCY, "EUR", "GBP", "JPY", "PLN", "SEK",
            "USD");

    public static final String REWARD_CHECK_MINUTES_KEY = "reward_check_minutes";

    public static final int CHECK_ON_RETURN = 0;

    public static final List<Integer> REWARD_CHECK_MINUTES = List.of(CHECK_ON_RETURN, 15, 5, 1);

    private static final String RESULT_SUFFIX = ".result";

    private static final String RESULT_TIME_SUFFIX = ".result_time";

    private static final String CONFIRMED_TIME_SUFFIX = ".confirmed_time";

    private static final String NEXT_DAY_TIME_SUFFIX = ".next_day_time";

    private static final TimeZone SERVER_TIME_ZONE = TimeZone.getTimeZone("America/Los_Angeles");

    private static final String HIDDEN_TAB_PREFIX = "hidden_navigation_tab_";

    private static final String TAB_TITLE_PREFIX = "navigation_tab_title_";

    private static final String FLOATING_BAR_PREFIX = "floating_navigation_bar_";

    private static final Set<String> OFF_BY_DEFAULT = Set.of(AppliedPatches.COLLECT_DAILY_COINS,
            AppliedPatches.USE_DAILY_SPIN, AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN,
            AppliedPatches.FLOATING_NAVIGATION_BAR);

    private static final String PAY_IN_USD_AT_CHECKOUT = "Pay in USD at checkout";

    private static volatile SharedPreferences preferences;

    private static volatile Context applicationContext;

    private PatchSettings() {
    }

    public static Context applicationContext() {
        return applicationContext;
    }

    public static void initialize(Context context) {
        preferences = context.getApplicationContext().getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        applicationContext = context.getApplicationContext();
        if (DarkTheme.followsDarkMode()) {
            initializeNightMode();
        }
        if (AppliedPatches.isApplied("disableAnalytics")) {
            initializeAnalytics(applicationContext, !disableAnalytics());
        }
    }

    private static void initializeNightMode() {
    }

    private static void initializeAnalytics(Context context, boolean enabled) {
    }

    public static boolean collectDailyCoins() {
        return isFeatureEnabled(AppliedPatches.isApplied("collectDailyCoins"), AppliedPatches.COLLECT_DAILY_COINS);
    }

    public static boolean claimGoGoMatchCheckIn() {
        return isFeatureEnabled(AppliedPatches.isApplied("claimGoGoMatchCheckIn"),
                AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN);
    }

    public static boolean useDailySpin() {
        return isFeatureEnabled(AppliedPatches.isApplied("useDailySpin"), AppliedPatches.USE_DAILY_SPIN);
    }

    public static void saveLastResult(String key, String result, boolean confirmed) {
        saveLastResult(key, result, confirmed, 0);
    }

    public static void saveLastResult(String key, String result, boolean confirmed, long nextDayTime) {
        SharedPreferences stored = preferences;
        if (stored == null) {
            return;
        }
        long now = System.currentTimeMillis();
        SharedPreferences.Editor editor = stored.edit()
            .putString(key + RESULT_SUFFIX, result)
            .putLong(key + RESULT_TIME_SUFFIX, now);
        if (confirmed) {
            editor.putLong(key + CONFIRMED_TIME_SUFFIX, now).putLong(key + NEXT_DAY_TIME_SUFFIX, nextDayTime);
        }
        editor.apply();
    }

    public static boolean confirmedToday(String key) {
        SharedPreferences stored = preferences;
        if (stored == null) {
            return false;
        }
        long confirmedTime = stored.getLong(key + CONFIRMED_TIME_SUFFIX, 0);
        long nextDayTime = stored.getLong(key + NEXT_DAY_TIME_SUFFIX, 0);
        if (nextDayTime <= confirmedTime) {
            nextDayTime = earliestMidnightAfter(confirmedTime);
        }
        return System.currentTimeMillis() < nextDayTime;
    }

    static long earliestMidnightAfter(long timeMillis) {
        return Math.min(nextMidnight(timeMillis, SERVER_TIME_ZONE), nextMidnight(timeMillis, TimeZone.getDefault()));
    }

    private static long nextMidnight(long timeMillis, TimeZone zone) {
        Calendar calendar = Calendar.getInstance(zone);
        calendar.setTimeInMillis(timeMillis);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        return calendar.getTimeInMillis();
    }

    public static String lastResult(String key) {
        SharedPreferences stored = preferences;
        Context context = applicationContext;
        String result = (stored != null) ? stored.getString(key + RESULT_SUFFIX, null) : null;
        if (result == null || context == null) {
            return null;
        }
        long time = stored.getLong(key + RESULT_TIME_SUFFIX, 0);
        int fields = DateUtils.isToday(time) ? DateUtils.FORMAT_SHOW_TIME
                : DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME | DateUtils.FORMAT_ABBREV_MONTH;
        return "Checked " + DateUtils.formatDateTime(context, time, fields) + ": " + result;
    }

    public static boolean floatingNavigationBar() {
        return isFeatureEnabled(AppliedPatches.isApplied("floatingNavigationBar"),
                AppliedPatches.FLOATING_NAVIGATION_BAR);
    }

    public static boolean fixBackNavigation() {
        return isFeatureEnabled(AppliedPatches.isApplied("fixBackNavigation"), AppliedPatches.FIX_BACK_NAVIGATION);
    }

    public static boolean removeSponsoredItems() {
        return isFeatureEnabled(AppliedPatches.isApplied("removeSponsoredItems"),
                AppliedPatches.REMOVE_SPONSORED_ITEMS);
    }

    public static boolean removeBundleDeals() {
        return isFeatureEnabled(AppliedPatches.isApplied("removeBundleDeals"), AppliedPatches.REMOVE_BUNDLE_DEALS);
    }

    public static boolean showPriceRanges() {
        return isFeatureEnabled(AppliedPatches.isApplied("showPriceRanges"), AppliedPatches.SHOW_PRICE_RANGES);
    }

    public static boolean hideSuperDeals() {
        return isFeatureEnabled(AppliedPatches.isApplied("removeBundleDeals"), AppliedPatches.HIDE_SUPER_DEALS);
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean disableAnalytics() {
        return isFeatureEnabled(AppliedPatches.isApplied("disableAnalytics"), AppliedPatches.DISABLE_ANALYTICS);
    }

    public static boolean sanitizeSharingLinks() {
        return isFeatureEnabled(AppliedPatches.isApplied("sanitizeSharingLinks"),
                AppliedPatches.SANITIZE_SHARING_LINKS);
    }

    public static boolean disableUpdatePrompts() {
        return isFeatureEnabled(AppliedPatches.isApplied("disableUpdatePrompts"),
                AppliedPatches.DISABLE_UPDATE_PROMPTS);
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean enableImageSaving() {
        return isFeatureEnabled(AppliedPatches.isApplied("enableImageSaving"), AppliedPatches.ENABLE_IMAGE_SAVING);
    }

    public static boolean removePromotionalPopups() {
        return isFeatureEnabled(AppliedPatches.isApplied("removePromotionalPopups"),
                AppliedPatches.REMOVE_PROMOTIONAL_POPUPS);
    }

    public static boolean removePromotionalNotifications() {
        reloadPreferences();
        return isFeatureEnabled(AppliedPatches.isApplied("removePromotionalNotifications"),
                AppliedPatches.REMOVE_PROMOTIONAL_NOTIFICATIONS);
    }

    @SuppressWarnings("deprecation")
    private static void reloadPreferences() {
        Context context = applicationContext;
        if (context != null) {
            preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_MULTI_PROCESS);
        }
    }

    public static boolean skipSplashPromotions() {
        return isFeatureEnabled(AppliedPatches.isApplied("skipSplashPromotions"),
                AppliedPatches.SKIP_SPLASH_PROMOTIONS);
    }

    public static boolean skipSplashRequested(boolean requested) {
        return requested || skipSplashPromotions();
    }

    public static boolean darkTheme() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && AppliedPatches.isApplied("darkTheme");
    }

    public static boolean saveButtonHidden(boolean hidden) {
        return hidden && !enableImageSaving();
    }

    public static boolean isTabHidden(NavigationTab tab) {
        SharedPreferences stored = preferences;
        return stored != null && stored.getBoolean(HIDDEN_TAB_PREFIX + tab.name(), false);
    }

    public static EnumSet<NavigationTab> hiddenTabs() {
        EnumSet<NavigationTab> hidden = EnumSet.noneOf(NavigationTab.class);
        for (NavigationTab tab : NavigationTab.values()) {
            if (isTabHidden(tab)) {
                hidden.add(tab);
            }
        }
        return hidden;
    }

    public static void setHiddenTabs(Set<NavigationTab> hidden) {
        SharedPreferences stored = preferences;
        if (stored == null) {
            return;
        }
        SharedPreferences.Editor editor = stored.edit();
        for (NavigationTab tab : NavigationTab.values()) {
            editor.putBoolean(HIDDEN_TAB_PREFIX + tab.name(), hidden.contains(tab));
        }
        editor.apply();
    }

    public static void recordOfferedTab(NavigationTab tab, CharSequence title) {
        SharedPreferences stored = preferences;
        String text = (title != null) ? title.toString() : "";
        if (stored != null && !text.equals(stored.getString(TAB_TITLE_PREFIX + tab.name(), null))) {
            stored.edit().putString(TAB_TITLE_PREFIX + tab.name(), text).apply();
        }
    }

    public static List<NavigationTab> offeredTabs() {
        SharedPreferences stored = preferences;
        List<NavigationTab> offered = new ArrayList<>();
        for (NavigationTab tab : NavigationTab.values()) {
            if (stored != null && stored.contains(TAB_TITLE_PREFIX + tab.name())) {
                offered.add(tab);
            }
        }
        return offered.isEmpty() ? List.of(NavigationTab.values()) : offered;
    }

    public static String tabLabel(NavigationTab tab, Context context) {
        SharedPreferences stored = preferences;
        String title = (stored != null) ? stored.getString(TAB_TITLE_PREFIX + tab.name(), null) : null;
        return TextUtils.isEmpty(title) ? tab.label(context) : title;
    }

    public static String checkoutCurrency() {
        SharedPreferences stored = preferences;
        if (stored == null) {
            return APP_CURRENCY;
        }
        String fallback = stored.getBoolean(PAY_IN_USD_AT_CHECKOUT, false) ? "USD" : APP_CURRENCY;
        String currency = stored.getString(CHECKOUT_CURRENCY_KEY, fallback);
        return CHECKOUT_CURRENCIES.contains(currency) ? currency : APP_CURRENCY;
    }

    public static void setCheckoutCurrency(String currency) {
        SharedPreferences stored = preferences;
        if (stored != null) {
            stored.edit().putString(CHECKOUT_CURRENCY_KEY, currency).apply();
        }
    }

    public static int rewardCheckMinutes() {
        SharedPreferences stored = preferences;
        int minutes = (stored != null) ? stored.getInt(REWARD_CHECK_MINUTES_KEY, CHECK_ON_RETURN) : CHECK_ON_RETURN;
        return REWARD_CHECK_MINUTES.contains(minutes) ? minutes : CHECK_ON_RETURN;
    }

    public static void setRewardCheckMinutes(int minutes) {
        SharedPreferences stored = preferences;
        if (stored != null) {
            stored.edit().putInt(REWARD_CHECK_MINUTES_KEY, minutes).apply();
        }
    }

    static boolean isFeatureEnabled(boolean applied, String key) {
        return applied && isEnabled(key);
    }

    public static boolean isEnabled(String key) {
        SharedPreferences stored = preferences;
        boolean fallback = !OFF_BY_DEFAULT.contains(key);
        return (stored != null) ? stored.getBoolean(key, fallback) : fallback;
    }

    public static boolean setEnabled(String key, boolean enabled) {
        SharedPreferences stored = preferences;
        boolean saved = stored != null && stored.edit().putBoolean(key, enabled).commit();
        applyLive(key);
        return saved;
    }

    public static void resetToDefaults() {
        SharedPreferences stored = preferences;
        if (stored == null) {
            return;
        }
        SharedPreferences.Editor editor = stored.edit();
        for (String key : AppliedPatches.SWITCH_KEYS) {
            editor.remove(key);
        }
        for (NavigationTab tab : NavigationTab.values()) {
            editor.remove(HIDDEN_TAB_PREFIX + tab.name());
        }
        for (String key : stored.getAll().keySet()) {
            if (key.startsWith(FLOATING_BAR_PREFIX)) {
                editor.remove(key);
            }
        }
        editor.remove(CHECKOUT_CURRENCY_KEY);
        editor.remove(PAY_IN_USD_AT_CHECKOUT);
        editor.remove(REWARD_CHECK_MINUTES_KEY);
        editor.apply();
        applyLive(AppliedPatches.DISABLE_ANALYTICS);
    }

    private static void applyLive(String key) {
        Context context = applicationContext;
        if (AppliedPatches.DISABLE_ANALYTICS.equals(key) && context != null
                && AppliedPatches.isApplied("disableAnalytics")) {
            initializeAnalytics(context, !disableAnalytics());
        }
    }

}
