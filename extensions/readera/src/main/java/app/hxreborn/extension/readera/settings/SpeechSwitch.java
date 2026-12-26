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
package app.hxreborn.extension.readera.settings;

import android.content.Context;

import app.hxreborn.extension.readera.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum SpeechSwitch implements PatchSwitch {

    FOOTNOTES("Read footnotes aloud", PatchSettings.FOOTNOTES),
    SKIP_HEADERS("Skip headers and footers", PatchSettings.SKIP_HEADERS);

    private final String patchName;

    private final String key;

    SpeechSwitch(String patchName, String key) {
        this.patchName = patchName;
        this.key = key;
    }

    @Override
    public boolean isApplied() {
        return PatchesSettingsActivity.appliedExplanations().containsKey(this.patchName);
    }

    @Override
    public String patchName() {
        return this.patchName;
    }

    @Override
    public String description(Context context) {
        return PatchesSettingsActivity.appliedExplanations().get(this.patchName);
    }

    @Override
    public String iconName() {
        return PatchIcons.of(this.patchName);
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
        return PatchSettings.nativeEnabled(this.key, true);
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        return PatchSettings.setNativeEnabled(this.key, enabled);
    }

}
