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
package app.hxreborn.extension.snapseed.settings;

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.snapseed.PatchSettings;

enum PatchToggle implements PatchSwitch {

    FILE_BROWSER(SettingSection.PHOTOS, AppliedPatches.FILE_BROWSER, PatchSettings.FILE_BROWSER, RestartPolicy.LIVE,
            "hx_snapseed_ic_folder_open", "Opens every folder and SD card"),
    CROP_RATIOS(SettingSection.EDITOR, AppliedPatches.CROP_RATIOS, PatchSettings.CROP_RATIOS, RestartPolicy.LIVE,
            "hx_snapseed_ic_crop", "Adds 65:24, 20:9 and 8:7"),
    HIDDEN_FEATURES(SettingSection.APP, AppliedPatches.HIDDEN_FEATURES, PatchSettings.HIDDEN_FEATURES,
            RestartPolicy.REQUIRED, "hx_snapseed_ic_hidden_features", "Shows unreleased Google tools"),
    MISSING_FEATURES(SettingSection.APP, AppliedPatches.MISSING_FEATURES, PatchSettings.MISSING_FEATURES,
            RestartPolicy.REQUIRED, "hx_snapseed_ic_missing_features", "Keeps Layouts, Denoise and RAW"),
    PLAIN_FONT(SettingSection.APP, AppliedPatches.PLAIN_FONT, PatchSettings.PLAIN_FONT, RestartPolicy.REQUIRED,
            "hx_snapseed_ic_font", "Replaces the typewriter font"),
    DISABLE_PROMPTS(SettingSection.APP, AppliedPatches.DISABLE_PROMPTS, PatchSettings.DISABLE_PROMPTS,
            RestartPolicy.REQUIRED, "hx_snapseed_ic_prompts", "Removes update and rating screens"),
    DISABLE_ANALYTICS(SettingSection.APP, AppliedPatches.DISABLE_ANALYTICS, PatchSettings.DISABLE_ANALYTICS,
            RestartPolicy.LIVE, "hx_snapseed_ic_analytics", "Stops usage and crash reports");

    final SettingSection section;

    private final String patchKey;

    private final String key;

    private final RestartPolicy restartPolicy;

    private final String iconName;

    private final String description;

    PatchToggle(SettingSection section, String patchKey, String key, RestartPolicy restartPolicy, String iconName,
            String description) {
        this.section = section;
        this.patchKey = patchKey;
        this.key = key;
        this.restartPolicy = restartPolicy;
        this.iconName = iconName;
        this.description = description;
    }

    @Override
    public boolean isApplied() {
        return patchName() != null;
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
        return this.key;
    }

    @Override
    public RestartPolicy restartPolicy() {
        return this.restartPolicy;
    }

    @Override
    public boolean isEnabled(Context context) {
        return PatchSettings.isEnabled(context, this.key);
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        return PatchSettings.setEnabled(context, this.key, enabled);
    }

}
