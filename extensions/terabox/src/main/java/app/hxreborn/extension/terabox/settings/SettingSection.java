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

import app.hxreborn.extension.shared.patchesmenu.SectionInfo;
import app.hxreborn.extension.shared.patchesmenu.SettingsSection;

enum SettingSection implements SettingsSection {

    NAVIGATION("Navigation", "Start page and bottom tabs", "hx_terabox_ic_start_page"),

    HOME("Home", "Shortcuts, video feed and recent panel", "hx_terabox_ic_shortcuts"),

    BACKUP("Backup", "Remaining files and pending backup card", "hx_terabox_ic_backup"),

    FILES("Files", "Long file names and original dates", "hx_terabox_ic_sort"),

    VIDEOS("Videos", "Video recommendations and Premium Plus", "hx_terabox_ic_video"),

    NOTIFICATIONS("Notifications", "Reminders and permanent toolbar", "hx_terabox_ic_notifications_off"),

    ADS("Ads", "Ads and promotions", "hx_terabox_ic_ads");

    private final SectionInfo info;

    SettingSection(String title, String summary, String iconName) {
        this.info = new SectionInfo(title, summary, iconName);
    }

    @Override
    public SectionInfo info() {
        return this.info;
    }

}
