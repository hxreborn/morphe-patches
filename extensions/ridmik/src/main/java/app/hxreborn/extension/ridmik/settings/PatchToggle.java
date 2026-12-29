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
package app.hxreborn.extension.ridmik.settings;

import android.content.Context;

import app.hxreborn.extension.ridmik.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum PatchToggle implements PatchSwitch {

    DISABLE_LONG_PRESS_EDITING(AppliedPatches.DISABLE_LONG_PRESS_EDITING, PatchSettings.DISABLE_LONG_PRESS_EDITING,
            "hx_ridmik_ic_cut", "Types X, C and V when held"),
    DISABLE_SPACE_BAR_CURSOR(AppliedPatches.DISABLE_SPACE_BAR_CURSOR, PatchSettings.DISABLE_SPACE_BAR_CURSOR,
            "hx_ridmik_ic_space_bar", "Types a space when held");

    private final String patchKey;

    private final String key;

    private final String iconName;

    private final String description;

    PatchToggle(String patchKey, String key, String iconName, String description) {
        this.patchKey = patchKey;
        this.key = key;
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
        return RestartPolicy.LIVE;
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
