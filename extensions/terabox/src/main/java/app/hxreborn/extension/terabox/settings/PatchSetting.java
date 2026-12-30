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

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.terabox.PatchSettings;
import app.hxreborn.extension.terabox.notifications.NotificationToolbar;

enum PatchSetting implements PatchSwitch {

    HIDE_HOME_SHORTCUTS(SettingSection.HOME, "hideHomeShortcuts", AppliedPatches.HIDE_HOME_SHORTCUTS,
            "hx_terabox_ic_shortcuts", RestartPolicy.REQUIRED),

    HIDE_HOME_FEED(SettingSection.HOME, "hideHomeFeed", AppliedPatches.HIDE_HOME_FEED, "hx_terabox_ic_home_feed",
            RestartPolicy.REQUIRED),

    REMOVE_RECENT_PANEL(SettingSection.HOME, "removeRecentPanel", AppliedPatches.REMOVE_RECENT_PANEL,
            "hx_terabox_ic_recent", RestartPolicy.LIVE),

    SHOW_BACKUP_COUNT(SettingSection.BACKUP, "showBackupCount", AppliedPatches.SHOW_BACKUP_COUNT,
            "hx_terabox_ic_backup", RestartPolicy.REQUIRED),

    HIDE_PENDING_BACKUP_CARD(SettingSection.BACKUP, "hidePendingBackupCard", AppliedPatches.HIDE_PENDING_BACKUP_CARD,
            "hx_terabox_ic_pending_backup", RestartPolicy.LIVE),

    MULTI_LINE_FILE_NAMES(SettingSection.FILES, "multiLineFileNames", AppliedPatches.MULTI_LINE_FILE_NAMES,
            "hx_terabox_ic_multi_line", RestartPolicy.REQUIRED),

    SORT_BY_ORIGINAL_DATE(SettingSection.FILES, "sortByOriginalDate", AppliedPatches.SORT_BY_ORIGINAL_DATE,
            "hx_terabox_ic_sort", RestartPolicy.REQUIRED),

    HIDE_VIDEO_RECOMMENDATIONS(SettingSection.VIDEOS, "hideVideoRecommendations",
            AppliedPatches.HIDE_VIDEO_RECOMMENDATIONS, "hx_terabox_ic_video", RestartPolicy.LIVE),

    UNLOCK_PREMIUM(SettingSection.VIDEOS, "unlockPremium", AppliedPatches.UNLOCK_PREMIUM, "hx_terabox_ic_premium",
            RestartPolicy.LIVE),

    HIDE_REMINDERS(SettingSection.NOTIFICATIONS, "hideReminders", AppliedPatches.HIDE_REMINDERS,
            "hx_terabox_ic_notifications_off", RestartPolicy.LIVE),

    HIDE_ADS(SettingSection.ADS, "hideAds", AppliedPatches.HIDE_ADS, "hx_terabox_ic_ads", RestartPolicy.LIVE),

    HIDE_PROMOTIONS(SettingSection.ADS, "hidePromotions", AppliedPatches.HIDE_PROMOTIONS, "hx_terabox_ic_promotions",
            RestartPolicy.LIVE);

    final SettingSection section;

    private final String patch;

    private final String key;

    private final String iconName;

    private final RestartPolicy restartPolicy;

    PatchSetting(SettingSection section, String patch, String key, String iconName, RestartPolicy restartPolicy) {
        this.section = section;
        this.patch = patch;
        this.key = key;
        this.iconName = iconName;
        this.restartPolicy = restartPolicy;
    }

    @Override
    public boolean isApplied() {
        return AppliedPatches.isApplied(this.patch);
    }

    @Override
    public String patchName() {
        return AppliedPatches.name(this.patch);
    }

    @Override
    public String description(Context context) {
        return switch (this) {
            case SHOW_BACKUP_COUNT -> "Shows remaining backup files";
            case HIDE_PENDING_BACKUP_CARD -> "Removes the backup prompt from Transfer List";
            case MULTI_LINE_FILE_NAMES -> "Shows long names on up to three lines";
            case HIDE_REMINDERS -> "Removes the toolbar and reminders from notifications";
            default -> AppliedPatches.description(this.patch);
        };
    }

    @Override
    public String iconName() {
        return this.iconName;
    }

    @Override
    public String key() {
        return this.key;
    }

    @Override
    public RestartPolicy restartPolicy() {
        return this.restartPolicy;
    }

    @Override
    public boolean isEnabled(Context context) {
        return PatchSettings.isEnabled(this.key);
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        boolean saved = PatchSettings.setEnabled(this.key, enabled);
        if (saved && this == HIDE_REMINDERS) {
            NotificationToolbar.refresh();
        }
        return saved;
    }

}
