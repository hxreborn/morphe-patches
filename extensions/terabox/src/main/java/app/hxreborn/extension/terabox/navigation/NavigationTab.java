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
package app.hxreborn.extension.terabox.navigation;

import java.util.Arrays;
import java.util.Locale;

import app.hxreborn.extension.terabox.PatchSettings;
import app.hxreborn.extension.terabox.settings.AppliedPatches;

@SuppressWarnings("unused")
public enum NavigationTab {

    HOME("Home", "hx_terabox_ic_home"),

    TERA_AI("Tera AI", "hx_terabox_ic_tera_ai"),

    DISCOVER("Discover", "hx_terabox_ic_discover");

    private static final String KEY_PREFIX = "hide_navigation_tab_";

    public final String icon;

    private final String label;

    NavigationTab(String label, String icon) {
        this.label = label;
        this.icon = icon;
    }

    public String key() {
        return KEY_PREFIX + name().toLowerCase(Locale.ROOT);
    }

    public String title() {
        return "Hide " + this.label;
    }

    public String description() {
        return "Removes " + this.label + " from the bottom bar.";
    }

    public boolean isHidden() {
        return AppliedPatches.hideNavigationButtons()
                && PatchSettings.isEnabled(key(), Arrays.asList(defaultHiddenTabs().split(",")).contains(name()));
    }

    public void setHidden(boolean hidden) {
        PatchSettings.setEnabled(key(), hidden);
    }

    static String defaultHiddenTabs() {
        return "";
    }

}
