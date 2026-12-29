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
package app.hxreborn.extension.aliexpress.settings;

import app.hxreborn.extension.shared.patchesmenu.SectionInfo;
import app.hxreborn.extension.shared.patchesmenu.SettingsSection;

enum SettingSection implements SettingsSection {

    BROWSING("Browsing", "sponsored", "Ads, popups, notifications, images"),
    NAVIGATION("Navigation", "bottom_navigation", "Back button, floating bar, bottom buttons"),
    REWARDS("Rewards", "coins", "Daily coins, spin, GoGo Match"),
    CHECKOUT("Checkout", "currency", "Currency used for payment"),
    LAUNCH("Launch", "splash", "Splash promotions and update prompts"),
    PRIVACY("Privacy", "analytics", "Analytics and shared links");

    private static final String RESOURCE_PREFIX = "hx_aliexpress_section_";

    private static final String ICON_PREFIX = "hx_aliexpress_ic_";

    private final SectionInfo info;

    SettingSection(String title, String icon, String summary) {
        this.info = new SectionInfo(RESOURCE_PREFIX, title, summary, ICON_PREFIX + icon);
    }

    @Override
    public SectionInfo info() {
        return this.info;
    }

}
