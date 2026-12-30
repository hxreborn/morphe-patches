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

import java.util.HashMap;
import java.util.Map;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@Implements(AppliedPatches.class)
@SuppressWarnings("unused")
public final class EveryPatchApplied {

    private static final Map<String, String[]> PATCHES = new HashMap<>();

    static {
        PATCHES.put("cloneApp", new String[] { "Clone app", null });
        PATCHES.put("downloadAiFiles", new String[] { "Download generated files", null });
        PATCHES.put("fixGoogleLogin", new String[] { "Fix Google login", null });
        PATCHES.put("fixTransfersOverVpn", new String[] { "Fix transfers over VPN", null });
        PATCHES.put("hideAds", new String[] { "Hide ads", "Removes ads." });
        PATCHES.put("hideConsentForm", new String[] { "Hide consent form", null });
        PATCHES.put("hideHomeFeed", new String[] { "Hide home feed", "Removes the feed." });
        PATCHES.put("hideHomeShortcuts", new String[] { "Hide home shortcuts", "Removes shortcuts." });
        PATCHES.put("hideNavigationButtons", new String[] { "Hide navigation buttons", null });
        PATCHES.put("hidePendingBackupCard", new String[] { "Hide pending backup card", "Removes the card." });
        PATCHES.put("hidePromotions", new String[] { "Hide promotions", "Removes offers." });
        PATCHES.put("hideReminders", new String[] { "Hide reminders and toolbar", "Removes the toolbar." });
        PATCHES.put("hideVideoRecommendations",
                new String[] { "Hide video recommendations", "Removes recommendations." });
        PATCHES.put("multiLineFileNames", new String[] { "Multi-line file names", "Wraps names." });
        PATCHES.put("removeRecentPanel", new String[] { "Remove recent panel", "Removes the panel." });
        PATCHES.put("showBackupCount", new String[] { "Show backup count", null });
        PATCHES.put("sortByOriginalDate", new String[] { "Sort by original date",
                "Sorts and displays files by their original modification dates." });
        PATCHES.put("startPage", new String[] { "Start page", null });
        PATCHES.put("unlockPremium", new String[] { "Unlock Premium Plus", "Unlocks Premium." });
    }

    @Implementation
    public static String metadata(String key, boolean description) {
        String[] patch = PATCHES.get(key);
        return (patch != null) ? patch[description ? 1 : 0] : null;
    }

}
