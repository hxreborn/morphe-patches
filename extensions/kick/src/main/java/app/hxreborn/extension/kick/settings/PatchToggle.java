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
package app.hxreborn.extension.kick.settings;

import android.content.Context;

import app.hxreborn.extension.kick.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum PatchToggle implements PatchSwitch {

    KEEP_PLAYING(AppliedPatches.KEEP_PLAYING, PatchSettings.KEEP_PLAYING, "hx_kick_ic_keep_playing",
            "Plays at the same time as other apps' videos, pauses for calls"),
    REMEMBER_VIDEO_QUALITY(AppliedPatches.REMEMBER_VIDEO_QUALITY, PatchSettings.REMEMBER_VIDEO_QUALITY,
            "hx_kick_ic_video_quality", "Keeps your choice in new streams");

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
