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
package app.hxreborn.extension.snapseed.settings;

import app.hxreborn.extension.shared.patchesmenu.SectionInfo;
import app.hxreborn.extension.shared.patchesmenu.SettingsSection;

enum SettingSection implements SettingsSection {

    PHOTOS(new SectionInfo("Photos", "File browser, recent photos", "hx_snapseed_ic_folder_open")),
    EDITOR(new SectionInfo("Editor", "Crop ratios, Auto button", "hx_snapseed_ic_crop")),
    EXPORT(new SectionInfo("Export", "Folder, sizes", "hx_snapseed_ic_folder")),
    APP(new SectionInfo("App", "Features, font, prompts, analytics", "hx_snapseed_ic_hidden_features"));

    private final SectionInfo info;

    SettingSection(SectionInfo info) {
        this.info = info;
    }

    @Override
    public SectionInfo info() {
        return this.info;
    }

}
