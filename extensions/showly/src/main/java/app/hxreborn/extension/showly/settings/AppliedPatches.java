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
package app.hxreborn.extension.showly.settings;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SuppressWarnings("unused")
public final class AppliedPatches {

    private static final List<String> KEYS = Collections
        .unmodifiableList(Arrays.asList("amoledDarkTheme", "floatingNavigationBar", "unlockPremium"));

    private static final String NO_ICON = "";

    private static final Map<String, String> ICONS = new HashMap<>();

    static {
        ICONS.put("amoledDarkTheme", "hx_showly_ic_dark_mode");
        ICONS.put("floatingNavigationBar", "hx_showly_ic_bottom_navigation");
        ICONS.put("unlockPremium", "hx_showly_ic_premium");
    }

    private AppliedPatches() {
    }

    private static String metadata(String key, boolean description) {
        return null;
    }

    static List<String> keys() {
        return KEYS;
    }

    static String name(String key) {
        return metadata(key, false);
    }

    static String description(String key) {
        return metadata(key, true);
    }

    static String icon(String key) {
        String icon = ICONS.get(key);
        return (icon != null) ? icon : NO_ICON;
    }

}
