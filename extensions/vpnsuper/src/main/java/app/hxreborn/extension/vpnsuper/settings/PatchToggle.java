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
package app.hxreborn.extension.vpnsuper.settings;

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.vpnsuper.PatchSettings;

enum PatchToggle implements PatchSwitch {

    DISCONNECT_FROM_NOTIFICATION(AppliedPatches.DISCONNECT_FROM_NOTIFICATION,
            PatchSettings.DISCONNECT_FROM_NOTIFICATION, "hx_vpnsuper_ic_notifications",
            "Skips opening the app on Disconnect");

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
        return RestartPolicy.LIVE;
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
