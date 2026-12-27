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
package app.hxreborn.extension.viber.settings;

import app.hxreborn.extension.shared.patchesmenu.SectionInfo;
import app.hxreborn.extension.shared.patchesmenu.SettingsSection;

enum SettingSection implements SettingsSection {

    CHATS("Chats", "Deleted messages, backups, AI, business chats", "select_business_chats"),
    FOLDERS("Folders", "Start folder, unfiled chats, folder limit", "raise_folder_limit"),
    ADS("Ads", "Ads, Viber Out and channel promotions", "hide_ads"),
    NAVIGATION("Navigation", "Bottom tabs, floating bar, More screen", "hide_navigation_buttons"),
    PRIVACY("Privacy", "Online status, media, analytics", "disable_analytics"),
    APP("App", "Linked devices, Viber Plus", "tune");

    private final SectionInfo info;

    SettingSection(String title, String summary, String icon) {
        this.info = new SectionInfo("hx_viber_section_", title, summary, "hx_viber_ic_" + icon);
    }

    @Override
    public SectionInfo info() {
        return this.info;
    }

}
