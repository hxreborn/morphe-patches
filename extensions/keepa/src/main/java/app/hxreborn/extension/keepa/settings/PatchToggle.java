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

import android.app.Activity;
import android.content.Context;

import app.hxreborn.extension.keepa.PatchSettings;
import app.hxreborn.extension.keepa.theme.StartupTheme;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum PatchToggle implements PatchSwitch {

    AMOLED_THEME(SettingSection.APPEARANCE, AppliedPatches.AMOLED_THEME, PatchSettings.AMOLED_THEME,
            "hx_keepa_ic_amoled", "hx_keepa_menu_amoled_description", "Uses pure black in the dark theme"),
    OFFER_COUNTS(SettingSection.PRODUCTS, AppliedPatches.OFFER_COUNTS, PatchSettings.OFFER_COUNTS,
            "hx_keepa_ic_offer_counts", "hx_keepa_menu_offer_counts_description", "Shows new and used offer counts"),
    PRICE_INCREASE(SettingSection.PRODUCTS, AppliedPatches.PRICE_INCREASE, PatchSettings.PRICE_INCREASE,
            "hx_keepa_ic_price_increase", "hx_keepa_menu_price_increase_description",
            "Adds the rise option to price watches");

    final SettingSection section;

    private final String patchKey;

    private final String preferenceKey;

    private final String iconName;

    private final String descriptionName;

    private final String description;

    PatchToggle(SettingSection section, String patchKey, String preferenceKey, String iconName, String descriptionName,
            String description) {
        this.section = section;
        this.patchKey = patchKey;
        this.preferenceKey = preferenceKey;
        this.iconName = iconName;
        this.descriptionName = descriptionName;
        this.description = description;
    }

    @Override
    public boolean isApplied() {
        return AppliedPatches.isApplied(this.patchKey);
    }

    @Override
    public String patchName() {
        return AppliedPatches.name(this.patchKey);
    }

    @Override
    public String description(Context context) {
        return MenuStrings.text(context, this.descriptionName, this.description);
    }

    @Override
    public String iconName() {
        return this.iconName;
    }

    @Override
    public String key() {
        return this.preferenceKey;
    }

    @Override
    public RestartPolicy restartPolicy() {
        return RestartPolicy.REQUIRED;
    }

    @Override
    public boolean isEnabled(Context context) {
        return PatchSettings.isEnabled(context, this.preferenceKey);
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        boolean saved = PatchSettings.setEnabled(context, this.preferenceKey, enabled);
        StartupTheme.selectLaunchScreen((Activity) context);
        return saved;
    }

}
