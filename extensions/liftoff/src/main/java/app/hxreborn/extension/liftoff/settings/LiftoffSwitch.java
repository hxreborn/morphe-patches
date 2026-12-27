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
package app.hxreborn.extension.liftoff.settings;

import android.content.Context;

import app.hxreborn.extension.liftoff.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum LiftoffSwitch implements PatchSwitch {

    UNLOCK_PREMIUM(AppliedPatches.UNLOCK_PREMIUM_PATCH, AppliedPatches.UNLOCK_PREMIUM, "hx_liftoff_ic_premium"),
    UNLOCK_CUSTOMIZATIONS(AppliedPatches.UNLOCK_CUSTOMIZATIONS_PATCH, AppliedPatches.UNLOCK_CUSTOMIZATIONS,
            "hx_liftoff_ic_customizations");

    private final String patchKey;

    private final String key;

    private final String iconName;

    LiftoffSwitch(String patchKey, String key, String iconName) {
        this.patchKey = patchKey;
        this.key = key;
        this.iconName = iconName;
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
        return AppliedPatches.description(this.patchKey);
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
        return RestartPolicy.REQUIRED;
    }

    @Override
    public boolean isEnabled(Context context) {
        return PatchSettings.isEnabled(this.key);
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        return PatchSettings.setEnabled(this.key, enabled);
    }

}
