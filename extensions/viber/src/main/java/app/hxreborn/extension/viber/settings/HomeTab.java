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
package app.hxreborn.extension.viber.settings;

import java.util.Locale;

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

public enum HomeTab {

    CALLS("Calls", false), CHATGPT("ChatGPT", true), EXPLORE("Explore", true), MARKETPLACE("Marketplace", true),
    PAY("Pay", true), SHORTICA("Shortica", true);

    private static final String LABEL_PREFIX = "hx_viber_tab_";

    private final String label;

    private final boolean hiddenByDefault;

    HomeTab(String label, boolean hiddenByDefault) {
        this.label = label;
        this.hiddenByDefault = hiddenByDefault;
    }

    public String key() {
        return "hide_" + name().toLowerCase(Locale.ROOT) + "_tab";
    }

    public boolean isHiddenByDefault() {
        return this.hiddenByDefault;
    }

    String label(Context context) {
        return MenuStrings.text(context, MenuStrings.resourceName(LABEL_PREFIX, name()), this.label);
    }

}
