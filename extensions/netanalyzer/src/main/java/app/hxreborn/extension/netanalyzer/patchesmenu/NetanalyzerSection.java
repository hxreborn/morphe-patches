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
package app.hxreborn.extension.netanalyzer.patchesmenu;

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.SectionInfo;
import app.hxreborn.extension.shared.patchesmenu.SettingsSection;

enum NetanalyzerSection implements SettingsSection {

    NETWORK("Network", "Device discovery, channels and scans", "Bonjour Browser"),
    TOOLS("Tools", "Speed, ping and route tools", "Speed Test"),
    SETTINGS("Settings", "Ports, tool options and appearance", "Settings");

    private final SectionInfo info;

    NetanalyzerSection(String title, String summary, String iconName) {
        this.info = new SectionInfo(title, summary, iconName);
    }

    static NetanalyzerSection titled(Context context, String title) {
        for (NetanalyzerSection section : values()) {
            if (section.info.title(context).equals(title)) {
                return section;
            }
        }
        return SETTINGS;
    }

    @Override
    public SectionInfo info() {
        return this.info;
    }

}
