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
import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused")
public final class AppliedPatches {

    public static final String HIDE_ADS = "Hide ads";

    public static final String HIDE_HOME_FEED = "Hide home feed";

    public static final String HIDE_HOME_SHORTCUTS = "Hide home shortcuts";

    public static final String HIDE_PENDING_BACKUP_CARD = "Hide pending backup card";

    public static final String HIDE_PROMOTIONS = "Hide promotions";

    public static final String HIDE_REMINDERS = "Hide reminders and toolbar";

    public static final String HIDE_VIDEO_RECOMMENDATIONS = "Hide video recommendations";

    public static final String MULTI_LINE_FILE_NAMES = "Multi-line file names";

    public static final String REMOVE_RECENT_PANEL = "Remove recent panel";

    public static final String SHOW_BACKUP_COUNT = "Show backup count";

    public static final String SORT_BY_ORIGINAL_DATE = "Sort by original date";

    public static final String UNLOCK_PREMIUM = "Unlock Premium Plus";

    private static final List<String> KEYS = Collections.unmodifiableList(Arrays.asList("cloneApp", "downloadAiFiles",
            "fixGoogleLogin", "fixTransfersOverVpn", "gmsCoreSupport", "hideAds", "hideConsentForm", "hideHomeFeed",
            "hideHomeShortcuts", "hideNavigationButtons", "hidePendingBackupCard", "hidePromotions", "hideReminders",
            "hideVideoRecommendations", "multiLineFileNames", "removeRecentPanel", "showBackupCount",
            "sortByOriginalDate", "startPage", "unlockPremium"));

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
