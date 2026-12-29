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
package app.hxreborn.extension.weather24.settings;

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.weather24.PatchSettings;

enum PatchToggle implements PatchSwitch {

    HIDE_FORECAST_VIDEOS(AppliedPatches.HIDE_FORECAST_VIDEOS, PatchSettings.HIDE_FORECAST_VIDEOS,
            RestartPolicy.REQUIRED, "hx_weather24_ic_video", "Hides the videos on the forecast page"),
    HIDE_SKI_AREAS(AppliedPatches.HIDE_SKI_AREAS, PatchSettings.HIDE_SKI_AREAS, RestartPolicy.REQUIRED, "ic_ski_area",
            "Hides the ski areas and the ski button"),
    REMEMBER_FORECAST_LIST(AppliedPatches.REMEMBER_FORECAST_LIST, PatchSettings.REMEMBER_FORECAST_LIST,
            RestartPolicy.LIVE, "hx_weather24_ic_history", "Opens the forecast details on your last list");

    private final String patchKey;

    private final String key;

    private final RestartPolicy restartPolicy;

    private final String iconName;

    private final String description;

    PatchToggle(String patchKey, String key, RestartPolicy restartPolicy, String iconName, String description) {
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
