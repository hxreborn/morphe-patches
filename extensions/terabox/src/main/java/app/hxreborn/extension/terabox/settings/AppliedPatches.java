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
package app.hxreborn.extension.terabox.settings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused")
public final class AppliedPatches {

    public static final String HIDE_ADS = "Hide ads";

    public static final String HIDE_HOME_SHORTCUTS = "Hide home shortcuts";

    public static final String HIDE_PROMOTIONS = "Hide promotions";

    public static final String HIDE_VIDEO_RECOMMENDATIONS = "Hide video recommendations";

    public static final String REMOVE_RECENT_PANEL = "Remove recent panel";

    public static final String SHOW_BACKUP_COUNT = "Show backup count";

    public static final String SORT_BY_ORIGINAL_DATE = "Sort by original date";

    public static final String UNLOCK_PREMIUM = "Unlock Premium Plus";

    private AppliedPatches() {
    }

    public static List<AppliedPatch> applied() {
        List<AppliedPatch> applied = new ArrayList<>();
        add(applied, cloneApp(), cloneAppName(), cloneAppDescription(), "hx_terabox_ic_clone");
        add(applied, fixGoogleLogin(), fixGoogleLoginName(), fixGoogleLoginDescription(), "hx_terabox_ic_login");
        add(applied, fixTransfersOverVpn(), fixTransfersOverVpnName(), fixTransfersOverVpnDescription(),
                "hx_terabox_ic_vpn");
        add(applied, gmsCoreSupport(), gmsCoreSupportName(), gmsCoreSupportDescription(), "hx_terabox_ic_gms");
        add(applied, hideAds(), hideAdsName(), hideAdsDescription(), "hx_terabox_ic_ads");
        add(applied, hideConsentForm(), hideConsentFormName(), hideConsentFormDescription(), "hx_terabox_ic_consent");
        add(applied, hideHomeShortcuts(), hideHomeShortcutsName(), hideHomeShortcutsDescription(),
                "hx_terabox_ic_shortcuts");
        add(applied, hideNavigationButtons(), hideNavigationButtonsName(), hideNavigationButtonsDescription(),
                "hx_terabox_ic_navigation");
        add(applied, hidePromotions(), hidePromotionsName(), hidePromotionsDescription(), "hx_terabox_ic_promotions");
        add(applied, hideVideoRecommendations(), hideVideoRecommendationsName(), hideVideoRecommendationsDescription(),
                "hx_terabox_ic_video");
        add(applied, removeRecentPanel(), removeRecentPanelName(), removeRecentPanelDescription(),
                "hx_terabox_ic_recent");
        add(applied, showBackupCount(), showBackupCountName(), showBackupCountDescription(), "hx_terabox_ic_backup");
        add(applied, sortByOriginalDate(), sortByOriginalDateName(), sortByOriginalDateDescription(),
                "hx_terabox_ic_sort");
        add(applied, startPage(), startPageName(), startPageDescription(), "hx_terabox_ic_start_page");
        add(applied, unlockPremium(), unlockPremiumName(), unlockPremiumDescription(), "hx_terabox_ic_premium");
        Collections.sort(applied, (first, second) -> first.name.compareToIgnoreCase(second.name));
        return applied;
    }

    private static void add(List<AppliedPatch> applied, boolean patchApplied, String name, String description,
            String icon) {
        if (patchApplied) {
            applied.add(new AppliedPatch(name, description, icon));
        }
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

    public static boolean cloneApp() {
        return isApplied("cloneApp");
    }

    public static String cloneAppName() {
        return name("cloneApp");
    }

    public static String cloneAppDescription() {
        return description("cloneApp");
    }

    public static boolean fixGoogleLogin() {
        return isApplied("fixGoogleLogin");
    }

    public static String fixGoogleLoginName() {
        return name("fixGoogleLogin");
    }

    public static String fixGoogleLoginDescription() {
        return description("fixGoogleLogin");
    }

    public static boolean fixTransfersOverVpn() {
        return isApplied("fixTransfersOverVpn");
    }

    public static String fixTransfersOverVpnName() {
        return name("fixTransfersOverVpn");
    }

    public static String fixTransfersOverVpnDescription() {
        return description("fixTransfersOverVpn");
    }

    public static boolean gmsCoreSupport() {
        return isApplied("gmsCoreSupport");
    }

    public static String gmsCoreSupportName() {
        return name("gmsCoreSupport");
    }

    public static String gmsCoreSupportDescription() {
        return description("gmsCoreSupport");
    }

    public static boolean hideAds() {
        return isApplied("hideAds");
    }

    public static String hideAdsName() {
        return name("hideAds");
    }

    public static String hideAdsDescription() {
        return description("hideAds");
    }

    public static boolean hideConsentForm() {
        return isApplied("hideConsentForm");
    }

    public static String hideConsentFormName() {
        return name("hideConsentForm");
    }

    public static String hideConsentFormDescription() {
        return description("hideConsentForm");
    }

    public static boolean hideHomeShortcuts() {
        return isApplied("hideHomeShortcuts");
    }

    public static String hideHomeShortcutsName() {
        return name("hideHomeShortcuts");
    }

    public static String hideHomeShortcutsDescription() {
        return description("hideHomeShortcuts");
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

    public static boolean hidePromotions() {
        return isApplied("hidePromotions");
    }

    public static String hidePromotionsName() {
        return name("hidePromotions");
    }

    public static String hidePromotionsDescription() {
        return description("hidePromotions");
    }

    public static boolean hideVideoRecommendations() {
        return isApplied("hideVideoRecommendations");
    }

    public static String hideVideoRecommendationsName() {
        return name("hideVideoRecommendations");
    }

    public static String hideVideoRecommendationsDescription() {
        return description("hideVideoRecommendations");
    }

    public static boolean removeRecentPanel() {
        return isApplied("removeRecentPanel");
    }

    public static String removeRecentPanelName() {
        return name("removeRecentPanel");
    }

    public static String removeRecentPanelDescription() {
        return description("removeRecentPanel");
    }

    public static boolean showBackupCount() {
        return isApplied("showBackupCount");
    }

    public static String showBackupCountName() {
        return name("showBackupCount");
    }

    public static String showBackupCountDescription() {
        return description("showBackupCount");
    }

    public static boolean sortByOriginalDate() {
        return isApplied("sortByOriginalDate");
    }

    public static String sortByOriginalDateName() {
        return name("sortByOriginalDate");
    }

    public static String sortByOriginalDateDescription() {
        return description("sortByOriginalDate");
    }

    public static boolean startPage() {
        return isApplied("startPage");
    }

    public static String startPageName() {
        return name("startPage");
    }

    public static String startPageDescription() {
        return description("startPage");
    }

    public static boolean unlockPremium() {
        return isApplied("unlockPremium");
    }

    public static String unlockPremiumName() {
        return name("unlockPremium");
    }

    public static String unlockPremiumDescription() {
        return description("unlockPremium");
    }

    public static final class AppliedPatch {

        public final String name;

        public final String description;

        public final String icon;

        AppliedPatch(String name, String description, String icon) {
            this.name = name;
            this.description = description;
            this.icon = icon;
        }

    }

}
