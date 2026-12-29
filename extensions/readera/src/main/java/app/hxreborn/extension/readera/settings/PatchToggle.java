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
import app.hxreborn.extension.readera.files.OpenWithEntries;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum PatchToggle implements PatchSwitch {

    FOOTNOTES("Read footnotes aloud", PatchSettings.FOOTNOTES),
    SKIP_HEADERS("Skip headers and footers", PatchSettings.SKIP_HEADERS),
    PAUSE_FOR_SHORT_SOUNDS("Pause Read aloud for short sounds", PatchSettings.PAUSE_FOR_SHORT_SOUNDS),
    IMPORT_LOG_NAMED_TEXT("Import log-named text files", PatchSettings.IMPORT_LOG_NAMED_TEXT),
    OPEN_ONLY_BOOKS("Open only books and documents", OpenWithEntries.SETTING);

    private final String patchName;

    private final String key;

    PatchToggle(String patchName, String key) {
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
        return switch (this) {
            case FOOTNOTES, SKIP_HEADERS -> PatchSettings.nativeEnabled(this.key, true);
            case PAUSE_FOR_SHORT_SOUNDS, IMPORT_LOG_NAMED_TEXT -> PatchSettings.isEnabled(this.key);
            case OPEN_ONLY_BOOKS -> OpenWithEntries.onlyBooks(context);
        };
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        return switch (this) {
            case FOOTNOTES, SKIP_HEADERS -> PatchSettings.setNativeEnabled(this.key, enabled);
            case PAUSE_FOR_SHORT_SOUNDS, IMPORT_LOG_NAMED_TEXT -> PatchSettings.setEnabled(this.key, enabled);
            case OPEN_ONLY_BOOKS -> OpenWithEntries.setOnlyBooks(context, enabled);
        };
    }

}
