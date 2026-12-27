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
package app.hxreborn.extension.pepper.settings;

import android.content.Context;

import app.hxreborn.extension.pepper.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum RuntimePatch implements PatchSwitch {

    MATERIAL3_SWITCHES(PepperSection.APPEARANCE, "material3Switches", PatchSettings.MATERIAL3_SWITCHES,
            "hx_pepper_ic_toggle_on", RestartPolicy.REQUIRED, true),

    MATERIAL3_LOADING_INDICATOR(PepperSection.APPEARANCE, "material3LoadingIndicator",
            PatchSettings.MATERIAL3_LOADING_INDICATOR, "hx_pepper_ic_progress_activity", RestartPolicy.REQUIRED, true),

    MARK_ALERTS_READ_ON_OPEN(PepperSection.ALERTS, AppliedPatches.MARK_ALERTS_READ_ON_OPEN,
            PatchSettings.MARK_ALERTS_READ_ON_OPEN, "hx_pepper_ic_done_all", RestartPolicy.LIVE, false);

    final PepperSection section;

    private final String appliedKey;

    private final String preferenceKey;

    private final String iconName;

    private final RestartPolicy restartPolicy;

    private final boolean enabledByDefault;

    RuntimePatch(PepperSection section, String appliedKey, String preferenceKey, String iconName,
            RestartPolicy restartPolicy, boolean enabledByDefault) {
        this.section = section;
        this.appliedKey = appliedKey;
        this.preferenceKey = preferenceKey;
        this.iconName = iconName;
        this.restartPolicy = restartPolicy;
        this.enabledByDefault = enabledByDefault;
    }

    @Override
    public boolean isApplied() {
        return patchName() != null;
    }

    @Override
    public String patchName() {
        return AppliedPatches.name(this.appliedKey);
    }

    @Override
    public String description(Context context) {
        return AppliedPatches.description(this.appliedKey);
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
        return this.restartPolicy;
    }

    @Override
    public boolean isEnabled(Context context) {
        return PatchSettings.preferences(context).getBoolean(this.preferenceKey, this.enabledByDefault);
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        if (PatchSettings.setEnabled(context, this.preferenceKey, enabled)) {
            return true;
        }
        PatchSettings.setEnabled(context, this.preferenceKey, !enabled);
        return false;
    }

}
