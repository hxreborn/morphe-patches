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
package app.hxreborn.extension.pepper.settings;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class AppliedPatches {

    static final String MATERIAL_YOU_ACCENT = "materialYouAccent";

    static final String MARK_ALERTS_READ_ON_OPEN = "markAlertsReadOnOpen";

    private static final List<String> KEYS = Collections.unmodifiableList(Arrays.asList("amoledDarkTheme",
            "compactDealCards", "disableAnalytics", "disableBrowsingHistory", "disableTrackingVendorStartup",
            "disableTrackingVendors", "enableDebugMenu", "exactTimes", "filterDeals", "floatingNavigationBar",
            "hideClubPopups", "hideDealPagePrompts", "hideDealSuggestions", "keepEventIcon", "localKeywordAlerts",
            MARK_ALERTS_READ_ON_OPEN, "material3LoadingIndicator", "material3Switches", MATERIAL_YOU_ACCENT,
            "openDealLinksDirectly", "randomizeHardwareId", "removeAds", "removeDealLinkIdentifiers", "showEventIcons",
            "showPriceWithShipping", "skipConsentScreen", "startOnAlertsTab", "unlockTierIcons"));

    private AppliedPatches() {
    }

    private static String metadata(String key, boolean description) {
        return null;
    }

    static List<String> keys() {
        return KEYS;
    }

    static String name(String key) {
        return metadata(key, false);
    }

    static String description(String key) {
        return metadata(key, true);
    }

}
