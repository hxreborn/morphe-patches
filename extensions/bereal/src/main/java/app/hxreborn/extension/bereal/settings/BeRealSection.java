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
package app.hxreborn.extension.bereal.settings;

import app.hxreborn.extension.shared.patchesmenu.SectionInfo;
import app.hxreborn.extension.shared.patchesmenu.SettingsSection;

enum BeRealSection implements SettingsSection {

    POSTING("Your posts", "Gallery, location, retakes and the late flag", "ic_photo"),
    FRIENDS("Friends' posts", "Blur, downloads and backup", "ic_eyes"),
    FEED("Feed", "Ads, suggestions, prompts and labels", "ic_grid_view"),
    PRIVACY("Privacy", "View receipts, typing, data and contacts", "ic_eye_slash_fill"),
    UPDATES("Updates", "Update prompts", "ic_arrow_up_circle_fill");

    private final SectionInfo info;

    BeRealSection(String title, String summary, String iconName) {
        this.info = new SectionInfo(title, summary, iconName);
    }

    @Override
    public SectionInfo info() {
        return this.info;
    }

}
