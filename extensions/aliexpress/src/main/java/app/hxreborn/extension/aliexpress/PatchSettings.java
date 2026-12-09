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
package app.hxreborn.extension.aliexpress;

import java.util.Set;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.text.format.DateUtils;

import app.hxreborn.extension.aliexpress.settings.AppliedPatches;
import app.hxreborn.extension.aliexpress.theme.DarkTheme;

@SuppressWarnings("unused")
public final class PatchSettings {

    public static final String LOG_TAG = "hxAliExpress";

    public static final String PREFERENCES_NAME = "hx_aliexpress_patches";

    private static final String RESULT_SUFFIX = ".result";

    private static final String RESULT_TIME_SUFFIX = ".result_time";

    private static final String CONFIRMED_TIME_SUFFIX = ".confirmed_time";

    private static final Set<String> OFF_BY_DEFAULT = Set.of(AppliedPatches.COLLECT_DAILY_COINS,
            AppliedPatches.USE_DAILY_SPIN);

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
        if (AppliedPatches.disableAnalytics()) {
            initializeAnalytics(applicationContext, !disableAnalytics());
        }
    }

    private static void initializeNightMode() {
    }

    private static void initializeAnalytics(Context context, boolean enabled) {
    }

    public static boolean collectDailyCoins() {
        return isFeatureEnabled(AppliedPatches.collectDailyCoins(), AppliedPatches.COLLECT_DAILY_COINS);
    }

    public static boolean useDailySpin() {
        return isFeatureEnabled(AppliedPatches.useDailySpin(), AppliedPatches.USE_DAILY_SPIN);
    }

    public static void saveLastResult(String key, String result, boolean confirmed) {
        SharedPreferences stored = preferences;
        if (stored == null) {
            return;
        }
        long now = System.currentTimeMillis();
        SharedPreferences.Editor editor = stored.edit()
            .putString(key + RESULT_SUFFIX, result)
            .putLong(key + RESULT_TIME_SUFFIX, now);
        if (confirmed) {
            editor.putLong(key + CONFIRMED_TIME_SUFFIX, now);
        }
        editor.apply();
    }

    public static boolean confirmedToday(String key) {
        SharedPreferences stored = preferences;
        return stored != null && DateUtils.isToday(stored.getLong(key + CONFIRMED_TIME_SUFFIX, 0));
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
        return isFeatureEnabled(AppliedPatches.floatingNavigationBar(), AppliedPatches.FLOATING_NAVIGATION_BAR);
    }

    public static boolean removeSponsoredItems() {
        return isFeatureEnabled(AppliedPatches.removeSponsoredItems(), AppliedPatches.REMOVE_SPONSORED_ITEMS);
    }

    public static boolean removeBundleDeals() {
        return isFeatureEnabled(AppliedPatches.removeBundleDeals(), AppliedPatches.REMOVE_BUNDLE_DEALS);
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean disableAnalytics() {
        return isFeatureEnabled(AppliedPatches.disableAnalytics(), AppliedPatches.DISABLE_ANALYTICS);
    }

    public static boolean disableUpdatePrompts() {
        return isFeatureEnabled(AppliedPatches.disableUpdatePrompts(), AppliedPatches.DISABLE_UPDATE_PROMPTS);
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean enableImageSaving() {
        return isFeatureEnabled(AppliedPatches.enableImageSaving(), AppliedPatches.ENABLE_IMAGE_SAVING);
    }

    public static boolean removePromotionalPopups() {
        return isFeatureEnabled(AppliedPatches.removePromotionalPopups(), AppliedPatches.REMOVE_PROMOTIONAL_POPUPS);
    }

    public static boolean skipSplashPromotions() {
        return isFeatureEnabled(AppliedPatches.skipSplashPromotions(), AppliedPatches.SKIP_SPLASH_PROMOTIONS);
    }

    public static boolean skipSplashRequested(boolean requested) {
        return requested || skipSplashPromotions();
    }

    public static boolean darkTheme() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && AppliedPatches.darkTheme();
    }

    public static boolean saveButtonHidden(boolean hidden) {
        return hidden && !enableImageSaving();
    }

    static boolean isFeatureEnabled(boolean applied, String key) {
        return applied && isEnabled(key);
    }

    public static boolean isEnabled(String key) {
        SharedPreferences stored = preferences;
        boolean fallback = !OFF_BY_DEFAULT.contains(key);
        return (stored != null) ? stored.getBoolean(key, fallback) : fallback;
    }

    public static void setEnabled(String key, boolean enabled) {
        SharedPreferences stored = preferences;
        if (stored != null) {
            stored.edit().putBoolean(key, enabled).apply();
        }
        applyLive(key);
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
        editor.apply();
        applyLive(AppliedPatches.DISABLE_ANALYTICS);
    }

    private static void applyLive(String key) {
        Context context = applicationContext;
        if (AppliedPatches.DISABLE_ANALYTICS.equals(key) && context != null && AppliedPatches.disableAnalytics()) {
            initializeAnalytics(context, !disableAnalytics());
        }
    }

}
