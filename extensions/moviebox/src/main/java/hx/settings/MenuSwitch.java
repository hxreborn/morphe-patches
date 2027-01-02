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
package hx.settings;

import android.content.Context;
import hx.platform.PatchSwitches;

import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum MenuSwitch implements PatchSwitch {

    HIDE_MIDNIGHT_TAB("Hide Midnight tab", "Removes the Midnight 18+ tab", "hx_moviebox_ic_visibility_off",
            PatchSwitches.HIDE_MIDNIGHT_TAB),
    PORTRAIT_QUALITY("Portrait quality menu", "Adds the quality list to the player", "hx_moviebox_ic_video_quality",
            PatchSwitches.PORTRAIT_QUALITY),
    SAVE_DOWNLOADS("Save downloads to phone", "Adds Save to phone to Downloads", "hx_moviebox_ic_download",
            PatchSwitches.SAVE_DOWNLOADS),

    OPEN_SUBTITLE_FILES("Open subtitle files", "Adds Open .srt file to the player", "hx_moviebox_ic_subtitles",
            PatchSwitches.OPEN_SUBTITLE_FILES);

    private final String patchName;

    private final String description;

    private final String iconName;

    private final String key;

    MenuSwitch(String patchName, String description, String iconName, String key) {
        this.patchName = patchName;
        this.description = description;
        this.iconName = iconName;
        this.key = key;
    }

    @Override
    public boolean isApplied() {
        return AppliedPatches.names().contains(this.patchName);
    }

    @Override
    public String patchName() {
        return this.patchName;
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
        return RestartPolicy.REQUIRED;
    }

    @Override
    public boolean isEnabled(Context context) {
        return PatchSwitches.isEnabled(context, this.key);
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        return PatchSettings.setEnabled(context, this.key, enabled);
    }

}
