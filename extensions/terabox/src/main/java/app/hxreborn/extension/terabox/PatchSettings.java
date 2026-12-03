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
package app.hxreborn.extension.terabox;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.terabox.settings.AppliedPatches;

@SuppressWarnings("unused")
public final class PatchSettings {

    public static final String LOG_TAG = "hxTeraBox";

    public static final String PREFERENCES_NAME = "hx_terabox_patches";

    private PatchSettings() {
    }

    public static boolean isAdsHidden() {
        return isFeatureEnabled(AppliedPatches.hideAds(), AppliedPatches.HIDE_ADS);
    }

    public static boolean isPromotionsHidden() {
        return isFeatureEnabled(AppliedPatches.hidePromotions(), AppliedPatches.HIDE_PROMOTIONS);
    }

    public static boolean isHomeShortcutsHidden() {
        return isFeatureEnabled(AppliedPatches.hideHomeShortcuts(), AppliedPatches.HIDE_HOME_SHORTCUTS);
    }

    public static boolean isVideoRecommendationsHidden() {
        return isFeatureEnabled(AppliedPatches.hideVideoRecommendations(), AppliedPatches.HIDE_VIDEO_RECOMMENDATIONS);
    }

    public static boolean isPremiumUnlocked() {
        return isFeatureEnabled(AppliedPatches.unlockPremium(), AppliedPatches.UNLOCK_PREMIUM);
    }

    public static boolean isRecentPanelRemoved() {
        return isFeatureEnabled(AppliedPatches.removeRecentPanel(), AppliedPatches.REMOVE_RECENT_PANEL);
    }

    public static boolean isBackupCountShown() {
        return isFeatureEnabled(AppliedPatches.showBackupCount(), AppliedPatches.SHOW_BACKUP_COUNT);
    }

    public static boolean isOriginalDateSorted() {
        return isFeatureEnabled(AppliedPatches.sortByOriginalDate(), AppliedPatches.SORT_BY_ORIGINAL_DATE);
    }

    public static long promotionAutoShow(long configured) {
        return isPromotionsHidden() ? 0 : configured;
    }

    static boolean isFeatureEnabled(boolean patched, String key) {
        return patched && isEnabled(key);
    }

    public static boolean hasGmsCoreSignIn() {
        return false;
    }

    public static void startGmsCoreSignIn(Activity activity, String clientId, Object listener) {
    }

    public static boolean isEnabled(String key) {
        return isEnabled(key, true);
    }

    public static boolean isEnabled(String key, boolean defaultValue) {
        SharedPreferences preferences = preferences();
        return (preferences != null) ? preferences.getBoolean(key, defaultValue) : defaultValue;
    }

    public static String getString(String key, String defaultValue) {
        SharedPreferences preferences = preferences();
        return (preferences != null) ? preferences.getString(key, defaultValue) : defaultValue;
    }

    @SuppressLint("ApplySharedPref")
    public static void setString(String key, String value) {
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putString(key, value).commit();
        }
    }

    @SuppressLint("ApplySharedPref")
    public static void setEnabled(String key, boolean enabled) {
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putBoolean(key, enabled).commit();
        }
    }

    @SuppressLint("ApplySharedPref")
    public static void resetToDefaults() {
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().clear().commit();
        }
    }

    private static SharedPreferences preferences() {
        Context context = Utils.getContext();
        return (context != null) ? context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE) : null;
    }

}
