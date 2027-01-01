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
package app.hxreborn.extension.snapseed.settings;

import java.util.List;

import app.hxreborn.extension.snapseed.PatchSettings;

@SuppressWarnings("unused")
public final class AppliedPatches {

    private static final List<String> KEYS = List.of(PatchSettings.FILE_BROWSER, PatchSettings.CROP_RATIOS,
            PatchSettings.EXPORT_FOLDER, PatchSettings.EXPORT_SIZES, PatchSettings.HIDDEN_FEATURES,
            PatchSettings.MISSING_FEATURES, PatchSettings.PLAIN_FONT, PatchSettings.DISABLE_PROMPTS,
            PatchSettings.DISABLE_ANALYTICS);

    private AppliedPatches() {
    }

    private static String metadata(String key, boolean description) {
        return null;
    }

    static List<String> keys() {
        return KEYS;
    }

    static String name(String key) {
        return metadata(key, false);
    }

    static boolean isApplied(String key) {
        return name(key) != null;
    }

}
