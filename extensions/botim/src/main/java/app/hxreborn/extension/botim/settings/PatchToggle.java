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
package app.hxreborn.extension.botim.settings;

import android.content.Context;

import app.hxreborn.extension.botim.PatchSettings;
import app.hxreborn.extension.botim.logging.LoggingServices;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum PatchToggle implements PatchSwitch {

    HIDE_HOME_TAB(SettingSection.NAVIGATION, AppliedPatches.HIDE_HOME_TAB, PatchSettings.HIDE_HOME_TAB,
            "hx_botim_ic_home_tab", "Hides Home and opens the app on Calls"),

    HIDE_ALL_TAB(SettingSection.NAVIGATION, AppliedPatches.HIDE_ALL_TAB, PatchSettings.HIDE_ALL_TAB,
            "hx_botim_ic_all_tab", "Hides All from the bottom bar"),

    REMOVE_HOME_SECTIONS(SettingSection.HOME, AppliedPatches.REMOVE_HOME_SECTIONS, PatchSettings.REMOVE_HOME_SECTIONS,
            "hx_botim_ic_home_sections", "Removes Services, Discover more and search"),

    REMOVE_BOTIM_AI(SettingSection.HOME, AppliedPatches.REMOVE_BOTIM_AI, PatchSettings.REMOVE_BOTIM_AI,
            "hx_botim_ic_ai", "Removes botim AI from New chat and New call"),

    DISABLE_BACKGROUND_LOGGING(SettingSection.BACKGROUND, AppliedPatches.DISABLE_BACKGROUND_LOGGING,
            "disable_background_logging", "hx_botim_ic_logging", "Stops the logging service and its process") {

        @Override
        public boolean isEnabled(Context context) {
            return LoggingServices.areDisabled(context);
        }

        @Override
        public boolean save(Context context, boolean enabled) {
            return LoggingServices.setDisabled(context, enabled);
        }

    };

    final SettingSection section;

    private final String patchKey;

    private final String preferenceKey;

    private final String iconName;

    private final String description;

    PatchToggle(SettingSection section, String patchKey, String preferenceKey, String iconName, String description) {
        this.section = section;
        this.patchKey = patchKey;
        this.preferenceKey = preferenceKey;
        this.iconName = iconName;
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
        return this.description;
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
        return PatchSettings.setEnabled(context, this.preferenceKey, enabled);
    }

}
