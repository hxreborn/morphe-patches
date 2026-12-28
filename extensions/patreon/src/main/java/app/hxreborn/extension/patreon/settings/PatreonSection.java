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
package app.hxreborn.extension.patreon.settings;

import app.hxreborn.extension.shared.patchesmenu.SectionInfo;
import app.hxreborn.extension.shared.patchesmenu.SettingsSection;

enum PatreonSection implements SettingsSection {

    FEED("Feed", "Recommended creators, Home tab, Quips", "hx_patreon_ic_home_tab"),
    PLAYBACK("Playback", "Opened posts and the next item", "hx_patreon_ic_playback"),
    SEARCH("Search", "Search page suggestions", "hx_patreon_ic_search"),
    NAVIGATION_BAR("Navigation bar", "Bottom bar tabs to hide", "hx_patreon_ic_library"),
    APP("App", "Promotions, prompts and tracking", "hx_patreon_ic_tracking");

    private final SectionInfo info;

    PatreonSection(String title, String summary, String iconName) {
        this.info = new SectionInfo(title, summary, iconName);
    }

    @Override
    public SectionInfo info() {
        return this.info;
    }

}
