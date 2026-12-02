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
package app.hxreborn.extension.proton.settings;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import app.hxreborn.extension.proton.accent.AccentColor;
import app.hxreborn.extension.proton.materialswitch.MaterialSwitches;
import app.hxreborn.extension.proton.theme.AmoledTheme;

@SuppressWarnings("unused")
public final class AppliedPatches {

    private AppliedPatches() {

    }

    private static String metadata(String key, boolean description) {
        return null;
    }

    public static boolean accentColor() {
        return AccentColor.isPatched();
    }

    public static boolean amoledDarkTheme() {
        return AmoledTheme.isPatched();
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
        if (accentColor()) {
            icons.put(accentColorName(), PatchesIcons.PALETTE);
        }
        if (amoledDarkTheme()) {
            icons.put(amoledDarkThemeName(), PatchesIcons.DARK_MODE);
        }
        if (hideUpgradePromotions()) {
            icons.put(hideUpgradePromotionsName(), PatchesIcons.REMOVE_SHOPPING_CART);
        }
        if (MaterialSwitches.isPatched()) {
            icons.put(materialSwitchesName(), PatchesIcons.TOGGLE_ON);
        }
        if (loadingIndicator()) {
            icons.put(loadingIndicatorName(), PatchesIcons.PROGRESS_ACTIVITY);
        }
        final AppSettings appSettings = AppSettingsBinding.current();
        if (appSettings.hasLayoutComponents()) {
            icons.put(hideLayoutComponentsName(), PatchesIcons.VISIBILITY_OFF);
        }
        if (floatingNavigationBar()) {
            icons.put(floatingNavigationBarName(), PatchesIcons.BOTTOM_NAVIGATION);
        }
        icons.putAll(appSettings.appliedPatchIcons());
        return icons;
    }

    public static String accentColorName() {
        return metadata("accentColor", false);
    }

    public static String amoledDarkThemeDescription() {
        return metadata("amoledDarkTheme", true);
    }

    public static String amoledDarkThemeName() {
        return metadata("amoledDarkTheme", false);
    }

    public static String hideUpgradePromotionsDescription() {
        return metadata("hideUpgradePromotions", true);
    }

    public static String hideUpgradePromotionsName() {
        return metadata("hideUpgradePromotions", false);
    }

    public static String materialSwitchesDescription() {
        return metadata("materialSwitches", true);
    }

    public static String materialSwitchesName() {
        return metadata("materialSwitches", false);
    }

    public static String loadingIndicatorDescription() {
        return metadata("loadingIndicator", true);
    }

    public static String loadingIndicatorName() {
        return metadata("loadingIndicator", false);
    }

    public static String hideLayoutComponentsName() {
        return metadata("hideLayoutComponents", false);
    }

    public static String floatingNavigationBarName() {
        return metadata("floatingNavigationBar", false);
    }

}
