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

import android.content.Context;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum PatchToggle implements PatchSwitch {

    REMOVE_SPONSORED_ITEMS(SettingSection.BROWSING, "removeSponsoredItems", AppliedPatches.REMOVE_SPONSORED_ITEMS,
            "hx_aliexpress_ic_sponsored", RestartPolicy.LIVE),
    REMOVE_BUNDLE_DEALS(SettingSection.BROWSING, "removeBundleDeals", AppliedPatches.REMOVE_BUNDLE_DEALS,
            "hx_aliexpress_ic_bundles", RestartPolicy.LIVE),
    SHOW_PRICE_RANGES(SettingSection.BROWSING, "showPriceRanges", AppliedPatches.SHOW_PRICE_RANGES,
            "hx_aliexpress_ic_price", RestartPolicy.LIVE),
    REMOVE_PROMOTIONAL_POPUPS(SettingSection.BROWSING, "removePromotionalPopups",
            AppliedPatches.REMOVE_PROMOTIONAL_POPUPS, "hx_aliexpress_ic_promotions", RestartPolicy.LIVE),
    REMOVE_PROMOTIONAL_NOTIFICATIONS(SettingSection.BROWSING, "removePromotionalNotifications",
            AppliedPatches.REMOVE_PROMOTIONAL_NOTIFICATIONS, "hx_aliexpress_ic_notifications", RestartPolicy.LIVE),
    ENABLE_IMAGE_SAVING(SettingSection.BROWSING, "enableImageSaving", AppliedPatches.ENABLE_IMAGE_SAVING,
            "hx_aliexpress_ic_images", RestartPolicy.LIVE),
    FIX_BACK_NAVIGATION(SettingSection.NAVIGATION, "fixBackNavigation", AppliedPatches.FIX_BACK_NAVIGATION,
            "hx_aliexpress_ic_back_navigation", RestartPolicy.LIVE),
    FLOATING_NAVIGATION_BAR(SettingSection.NAVIGATION, "floatingNavigationBar", AppliedPatches.FLOATING_NAVIGATION_BAR,
            "hx_aliexpress_ic_floating_navigation", RestartPolicy.REQUIRED),
    COLLECT_DAILY_COINS(SettingSection.REWARDS, "collectDailyCoins", AppliedPatches.COLLECT_DAILY_COINS,
            "hx_aliexpress_ic_coins", RestartPolicy.LIVE, AppliedPatches.COLLECT_DAILY_COINS,
            AppliedPatches.BROWSE_TASKS),
    USE_DAILY_SPIN(SettingSection.REWARDS, "useDailySpin", AppliedPatches.USE_DAILY_SPIN, "hx_aliexpress_ic_spin",
            RestartPolicy.LIVE, AppliedPatches.USE_DAILY_SPIN),
    CLAIM_GOGO_MATCH_CHECK_IN(SettingSection.REWARDS, "claimGoGoMatchCheckIn", AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN,
            "hx_aliexpress_ic_check_in", RestartPolicy.LIVE, AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN),
    SKIP_SPLASH_PROMOTIONS(SettingSection.LAUNCH, "skipSplashPromotions", AppliedPatches.SKIP_SPLASH_PROMOTIONS,
            "hx_aliexpress_ic_splash", RestartPolicy.LIVE),
    DISABLE_UPDATE_PROMPTS(SettingSection.LAUNCH, "disableUpdatePrompts", AppliedPatches.DISABLE_UPDATE_PROMPTS,
            "hx_aliexpress_ic_updates", RestartPolicy.LIVE),
    DISABLE_ANALYTICS(SettingSection.PRIVACY, "disableAnalytics", AppliedPatches.DISABLE_ANALYTICS,
            "hx_aliexpress_ic_analytics", RestartPolicy.LIVE),
    SANITIZE_SHARING_LINKS(SettingSection.PRIVACY, "sanitizeSharingLinks", AppliedPatches.SANITIZE_SHARING_LINKS,
            "hx_aliexpress_ic_link", RestartPolicy.LIVE);

    final SettingSection section;

    private final String patchKey;

    private final String preferenceKey;

    private final String icon;

    private final RestartPolicy policy;

    private final String[] resultKeys;

    PatchToggle(SettingSection section, String patchKey, String preferenceKey, String icon, RestartPolicy policy,
            String... resultKeys) {
        this.section = section;
        this.patchKey = patchKey;
        this.preferenceKey = preferenceKey;
        this.icon = icon;
        this.policy = policy;
        this.resultKeys = resultKeys;
    }

    @Override
    public boolean isApplied() {
        return AppliedPatches.isApplied(this.patchKey);
    }

    @Override
    public String patchName() {
        return AppliedPatches.name(this.patchKey);
    }

    @Override
    public String description(Context context) {
        StringBuilder description = new StringBuilder(
                MenuStrings.patchDescription(context, patchName(), AppliedPatches.description(this.patchKey)));
        for (String resultKey : this.resultKeys) {
            String result = PatchSettings.lastResult(resultKey);
            if (result != null) {
                description.append('\n').append(result);
            }
        }
        return description.toString();
    }

    @Override
    public String iconName() {
        return this.icon;
    }

    @Override
    public String key() {
        return this.preferenceKey;
    }

    @Override
    public RestartPolicy restartPolicy() {
        return this.policy;
    }

    @Override
    public boolean isEnabled(Context context) {
        return PatchSettings.isEnabled(this.preferenceKey);
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        return PatchSettings.setEnabled(this.preferenceKey, enabled);
    }

}
