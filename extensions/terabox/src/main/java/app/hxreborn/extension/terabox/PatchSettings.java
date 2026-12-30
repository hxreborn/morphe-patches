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
package app.hxreborn.extension.terabox;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.terabox.notifications.NotificationToolbar;
import app.hxreborn.extension.terabox.settings.AppliedPatches;

@SuppressWarnings("unused")
public final class PatchSettings {

    public static final String LOG_TAG = "hxTeraBox";

    public static final String PREFERENCES_NAME = "hx_terabox_patches";

    private PatchSettings() {
    }

    public static boolean isAdsHidden() {
        return isFeatureEnabled(AppliedPatches.isApplied("hideAds"), AppliedPatches.HIDE_ADS);
    }

    public static boolean isPromotionsHidden() {
        return isFeatureEnabled(AppliedPatches.isApplied("hidePromotions"), AppliedPatches.HIDE_PROMOTIONS);
    }

    public static boolean isHomeFeedHidden() {
        return isFeatureEnabled(AppliedPatches.isApplied("hideHomeFeed"), AppliedPatches.HIDE_HOME_FEED);
    }

    public static boolean isHomeShortcutsHidden() {
        return isFeatureEnabled(AppliedPatches.isApplied("hideHomeShortcuts"), AppliedPatches.HIDE_HOME_SHORTCUTS);
    }

    public static boolean isVideoRecommendationsHidden() {
        return isFeatureEnabled(AppliedPatches.isApplied("hideVideoRecommendations"),
                AppliedPatches.HIDE_VIDEO_RECOMMENDATIONS);
    }

    public static boolean isPremiumUnlocked() {
        return isFeatureEnabled(AppliedPatches.isApplied("unlockPremium"), AppliedPatches.UNLOCK_PREMIUM);
    }

    public static boolean isRecentPanelRemoved() {
        return isFeatureEnabled(AppliedPatches.isApplied("removeRecentPanel"), AppliedPatches.REMOVE_RECENT_PANEL);
    }

    public static boolean isBackupCountShown() {
        return isFeatureEnabled(AppliedPatches.isApplied("showBackupCount"), AppliedPatches.SHOW_BACKUP_COUNT);
    }

    public static boolean isOriginalDateSorted() {
        return isFeatureEnabled(AppliedPatches.isApplied("sortByOriginalDate"), AppliedPatches.SORT_BY_ORIGINAL_DATE);
    }

    public static boolean isPendingBackupCardHidden() {
        return isFeatureEnabled(AppliedPatches.isApplied("hidePendingBackupCard"),
                AppliedPatches.HIDE_PENDING_BACKUP_CARD);
    }

    public static boolean isFileNamesMultiLine() {
        return isFeatureEnabled(AppliedPatches.isApplied("multiLineFileNames"), AppliedPatches.MULTI_LINE_FILE_NAMES);
    }

    public static boolean areRemindersHidden() {
        return isFeatureEnabled(AppliedPatches.isApplied("hideReminders"), AppliedPatches.HIDE_REMINDERS);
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
    public static boolean setEnabled(String key, boolean enabled) {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.edit().putBoolean(key, enabled).commit();
    }

    @SuppressLint("ApplySharedPref")
    public static void resetToDefaults() {
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().clear().commit();
            NotificationToolbar.refresh();
        }
    }

    private static SharedPreferences preferences() {
        Context context = Utils.getContext();
        return (context != null) ? context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE) : null;
    }

}
