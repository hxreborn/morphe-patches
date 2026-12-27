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
package app.hxreborn.extension.keepa.settings;

import app.hxreborn.extension.shared.patchesmenu.SectionInfo;
import app.hxreborn.extension.shared.patchesmenu.SettingsSection;

enum SettingSection implements SettingsSection {

    TRACKING("Tracking", "Accounts and Amazon wishlist", "hx_keepa_ic_accounts"),
    APPEARANCE("Appearance", "Pure black dark theme", "hx_keepa_ic_amoled"),
    PRODUCTS("Products", "Offer counts and price alerts", "hx_keepa_ic_offer_counts");

    private final SectionInfo info;

    SettingSection(String title, String summary, String iconName) {
        this.info = new SectionInfo("hx_keepa_menu_", title, summary, iconName);
    }

    @Override
    public SectionInfo info() {
        return this.info;
    }

}
