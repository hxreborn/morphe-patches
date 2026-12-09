/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.aliexpress.navigation;

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

public enum NavigationTab {

    CATEGORIES("hx_aliexpress_tab_categories", "Categories"), CHOICE("hx_aliexpress_tab_choice", "Choice"),
    CART("hx_aliexpress_tab_cart", "Cart"), ACCOUNT("hx_aliexpress_tab_account", "Account");

    private final String labelKey;

    private final String fallbackLabel;

    NavigationTab(String labelKey, String fallbackLabel) {
        this.labelKey = labelKey;
        this.fallbackLabel = fallbackLabel;
    }

    public String label(Context context) {
        return MenuStrings.text(context, this.labelKey, this.fallbackLabel);
    }

}
