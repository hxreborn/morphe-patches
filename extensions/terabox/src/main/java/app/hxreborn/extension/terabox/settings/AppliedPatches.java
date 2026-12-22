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
package app.hxreborn.extension.terabox.settings;

import java.util.Arrays;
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

    static List<String> patchNames() {
        return Arrays.asList(cloneAppName(), downloadAiFilesName(), fixGoogleLoginName(), fixTransfersOverVpnName(),
                gmsCoreSupportName(), hideAdsName(), hideConsentFormName(), hideHomeShortcutsName(),
                hideNavigationButtonsName(), hidePendingBackupCardName(), hidePromotionsName(),
                hideVideoRecommendationsName(), multiLineFileNamesName(), removeRecentPanelName(),
                showBackupCountName(), sortByOriginalDateName(), startPageName(), unlockPremiumName());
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

    public static String cloneAppName() {
        return name("cloneApp");
    }

    public static String downloadAiFilesName() {
        return name("downloadAiFiles");
    }

    public static String fixGoogleLoginName() {
        return name("fixGoogleLogin");
    }

    public static String fixTransfersOverVpnName() {
        return name("fixTransfersOverVpn");
    }

    public static String gmsCoreSupportName() {
        return name("gmsCoreSupport");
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

    public static String hideConsentFormName() {
        return name("hideConsentForm");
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

    public static String hidePendingBackupCardName() {
        return name("hidePendingBackupCard");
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

    public static String multiLineFileNamesName() {
        return name("multiLineFileNames");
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

    public static boolean unlockPremium() {
        return isApplied("unlockPremium");
    }

    public static String unlockPremiumName() {
        return name("unlockPremium");
    }

    public static String unlockPremiumDescription() {
        return description("unlockPremium");
    }

}
