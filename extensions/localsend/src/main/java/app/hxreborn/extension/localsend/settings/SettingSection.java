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
package app.hxreborn.extension.localsend.settings;

import app.hxreborn.extension.shared.patchesmenu.SectionInfo;
import app.hxreborn.extension.shared.patchesmenu.SettingsSection;

enum SettingSection implements SettingsSection {

    RECEIVING("Receiving", "Background receiving, notifications, saved files", "hx_localsend_ic_receive"),
    TRANSFERS("Transfers", "Screen during transfers", "hx_localsend_ic_light_mode"),
    SENDING("Sending", "Text selection menu, clipboard shortcut", "hx_localsend_ic_text"),
    CONNECTING("Connecting", "Hotspot sharing and network addresses", "hx_localsend_ic_hotspot");

    private final SectionInfo info;

    SettingSection(String title, String summary, String iconName) {
        this.info = new SectionInfo("hx_localsend_menu_", title, summary, iconName);
    }

    @Override
    public SectionInfo info() {
        return this.info;
    }

}
