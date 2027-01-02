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
package app.hxreborn.extension.proton.settings;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import app.hxreborn.extension.proton.accent.AccentColor;
import app.hxreborn.extension.proton.materialswitch.MaterialSwitches;
import app.hxreborn.extension.proton.theme.AmoledTheme;
import app.hxreborn.extension.protonvpn.recents.RecentsTaskDescription;

@SuppressWarnings("unused")
public final class AppliedPatches {

    public static final String ACCENT_COLOR = "accentColor";

    public static final String AMOLED_DARK_THEME = "amoledDarkTheme";

    public static final String HIDE_UPGRADE_PROMOTIONS = "hideUpgradePromotions";

    public static final String MATERIAL_SWITCHES = "materialSwitches";

    public static final String LOADING_INDICATOR = "loadingIndicator";

    public static final String HIDE_LAYOUT_COMPONENTS = "hideLayoutComponents";

    public static final String FLOATING_NAVIGATION_BAR = "floatingNavigationBar";

    public static final String RECENTS_TASK_DESCRIPTION = "fixRecentsLabelAndIcon";

    private AppliedPatches() {

    }

    private static String metadata(String key, boolean description) {
        return null;
    }

    public static boolean hideUpgradePromotions() {
        return false;
    }

    public static boolean loadingIndicator() {
        return false;
    }

    public static boolean floatingNavigationBar() {
        return false;
    }

    public static Set<String> appliedNames() {
        final Set<String> names = new LinkedHashSet<>();
        for (String name : iconsByName().keySet()) {
            if (name != null) {
                names.add(name);
            }
        }
        return names;
    }

    static Map<String, String> iconsByName() {
        final Map<String, String> icons = new LinkedHashMap<>();
        if (AccentColor.isPatched()) {
            icons.put(name(ACCENT_COLOR), PatchesIcons.PALETTE);
        }
        if (AmoledTheme.isPatched()) {
            icons.put(name(AMOLED_DARK_THEME), PatchesIcons.DARK_MODE);
        }
        if (hideUpgradePromotions()) {
            icons.put(name(HIDE_UPGRADE_PROMOTIONS), PatchesIcons.REMOVE_SHOPPING_CART);
        }
        if (MaterialSwitches.isPatched()) {
            icons.put(name(MATERIAL_SWITCHES), PatchesIcons.TOGGLE_ON);
        }
        if (loadingIndicator()) {
            icons.put(name(LOADING_INDICATOR), PatchesIcons.PROGRESS_ACTIVITY);
        }
        final AppSettings appSettings = AppSettingsBinding.current();
        if (appSettings.hasLayoutComponents()) {
            icons.put(name(HIDE_LAYOUT_COMPONENTS), PatchesIcons.VISIBILITY_OFF);
        }
        if (floatingNavigationBar()) {
            icons.put(name(FLOATING_NAVIGATION_BAR), PatchesIcons.BOTTOM_NAVIGATION);
        }
        if (RecentsTaskDescription.isPatched()) {
            icons.put(name(RECENTS_TASK_DESCRIPTION), PatchesIcons.APPS);
        }
        icons.putAll(appSettings.appliedPatchIcons());
        return icons;
    }

    public static String name(String key) {
        return metadata(key, false);
    }

    public static String description(String key) {
        return metadata(key, true);
    }

}
