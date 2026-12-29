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
package app.hxreborn.extension.kick.settings;

import app.hxreborn.extension.shared.patchesmenu.SectionInfo;
import app.hxreborn.extension.shared.patchesmenu.SettingsSection;

enum SettingSection implements SettingsSection {

    PLAYER(new SectionInfo("Player", "Sound of other apps, video quality", "hx_kick_ic_keep_playing")),
    APPEARANCE(new SectionInfo("Appearance", "AMOLED theme", "hx_kick_ic_amoled"));

    private final SectionInfo info;

    SettingSection(SectionInfo info) {
        this.info = info;
    }

    @Override
    public SectionInfo info() {
        return this.info;
    }

}
