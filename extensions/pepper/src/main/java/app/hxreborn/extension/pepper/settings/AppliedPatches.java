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
package app.hxreborn.extension.pepper.settings;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class AppliedPatches {

    static final String MATERIAL_YOU_ACCENT = "materialYouAccent";

    private static final List<String> KEYS = Collections
        .unmodifiableList(Arrays.asList("amoledDarkTheme", "compactDealCards", "disableAnalytics",
                "disableBrowsingHistory", "disableTrackingVendorStartup", "disableTrackingVendors", "enableDebugMenu",
                "floatingNavigationBar", "keepEventIcon", "localKeywordAlerts", "material3LoadingIndicator",
                "material3Switches", MATERIAL_YOU_ACCENT, "openDealLinksDirectly", "randomizeHardwareId", "removeAds",
                "removeDealLinkIdentifiers", "showEventIcons", "skipConsentScreen", "unlockTierIcons"));

    private AppliedPatches() {
    }

    private static String metadata(String key, boolean description) {
        return null;
    }

    static List<String> keys() {
        return KEYS;
    }

    static String icon(String key) {
        switch (key) {
            case "amoledDarkTheme":
                return "hx_pepper_ic_dark_mode";
            case "compactDealCards":
                return "hx_pepper_ic_view_agenda";
            case "disableAnalytics":
                return "hx_pepper_ic_analytics";
            case "disableBrowsingHistory":
                return "hx_pepper_ic_history_toggle_off";
            case "disableTrackingVendorStartup":
                return "hx_pepper_ic_rocket_launch";
            case "disableTrackingVendors":
                return "hx_pepper_ic_block";
            case "enableDebugMenu":
                return "hx_pepper_ic_bug_report";
            case "floatingNavigationBar":
                return "hx_pepper_ic_bottom_navigation";
            case "keepEventIcon":
                return "hx_pepper_ic_event";
            case "localKeywordAlerts":
                return "hx_pepper_ic_notifications";
            case "material3LoadingIndicator":
                return "hx_pepper_ic_progress_activity";
            case "material3Switches":
                return "hx_pepper_ic_toggle_on";
            case MATERIAL_YOU_ACCENT:
                return "hx_pepper_ic_accent";
            case "openDealLinksDirectly":
                return "hx_pepper_ic_open_in_new";
            case "randomizeHardwareId":
                return "hx_pepper_ic_shuffle";
            case "removeAds":
                return "hx_pepper_ic_ad_off";
            case "removeDealLinkIdentifiers":
                return "hx_pepper_ic_link_off";
            case "showEventIcons":
                return "hx_pepper_ic_calendar_month";
            case "skipConsentScreen":
                return "hx_pepper_ic_skip_next";
            case "unlockTierIcons":
                return "hx_pepper_ic_workspace_premium";
            default:
                throw new IllegalArgumentException("Unknown applied patch " + key);
        }
    }

    static String name(String key) {
        return metadata(key, false);
    }

    static String description(String key) {
        return metadata(key, true);
    }

}
