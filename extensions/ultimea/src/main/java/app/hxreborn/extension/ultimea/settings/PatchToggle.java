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
package app.hxreborn.extension.ultimea.settings;

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.ultimea.PatchSettings;

enum PatchToggle implements PatchSwitch {

    REMOVE_DISTRACTIONS(AppliedPatches.REMOVE_DISTRACTIONS, PatchSettings.REMOVE_DISTRACTIONS,
            "hx_ultimea_ic_distractions", "Removes social and support entries"),
    REMOVE_POPUPS(AppliedPatches.REMOVE_POPUPS, PatchSettings.REMOVE_POPUPS, "hx_ultimea_ic_popups",
            "Removes promotions and ratings"),
    STOP_FIRMWARE_REMINDERS(AppliedPatches.STOP_FIRMWARE_REMINDERS, PatchSettings.STOP_FIRMWARE_REMINDERS,
            "hx_ultimea_ic_firmware", "Stops automatic update reminders");

    private final String patchKey;

    private final String preferenceKey;

    private final String iconName;

    private final String description;

    PatchToggle(String patchKey, String preferenceKey, String iconName, String description) {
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
        return PatchSettings.isEnabled(this.preferenceKey, true);
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        return PatchSettings.setEnabled(this.preferenceKey, enabled);
    }

}
