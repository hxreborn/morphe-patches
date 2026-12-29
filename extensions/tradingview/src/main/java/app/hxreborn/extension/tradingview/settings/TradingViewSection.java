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
package app.hxreborn.extension.tradingview.settings;

import app.hxreborn.extension.shared.patchesmenu.SectionInfo;
import app.hxreborn.extension.shared.patchesmenu.SettingsSection;

enum TradingViewSection implements SettingsSection {

    APPEARANCE("Appearance", "Material You color style", "hx_tradingview_ic_colors"),
    CHART("Chart", "Refresh speed and the Buy and Sell bar", "hx_tradingview_ic_refresh"),
    INTERFACE("Interface", "Start tab, hidden tabs and navigation bar", "hx_tradingview_ic_navigation"),
    MENU_TAB("Menu tab", "Ultimate badge and menu rows", "hx_tradingview_ic_badge"),
    PROMPTS("Prompts", "Upgrade offers, tour, rating and sign-up", "hx_tradingview_ic_promotions");

    private final SectionInfo info;

    TradingViewSection(String title, String summary, String iconName) {
        this.info = new SectionInfo(title, summary, iconName);
    }

    @Override
    public SectionInfo info() {
        return this.info;
    }

}
