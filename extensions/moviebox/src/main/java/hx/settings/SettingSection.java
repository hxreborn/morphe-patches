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
package hx.settings;

import app.hxreborn.extension.shared.patchesmenu.SectionInfo;
import app.hxreborn.extension.shared.patchesmenu.SettingsSection;

enum SettingSection implements SettingsSection {

    PATCHES("Patches", "Tabs, Home items and downloads", "hx_moviebox_ic_tune"),
    CONTENT("Content", "Country for titles and dubs", "hx_moviebox_ic_language"),
    SUBTITLES("Subtitles", "Own files and languages", "hx_moviebox_ic_subtitles"),

    SUPPORT("Support", "Debug info to share", "hx_moviebox_ic_debug");

    private final SectionInfo info;

    SettingSection(String title, String summary, String iconName) {
        this.info = new SectionInfo("hx_moviebox_section_", title, summary, iconName);
    }

    @Override
    public SectionInfo info() {
        return this.info;
    }

}
