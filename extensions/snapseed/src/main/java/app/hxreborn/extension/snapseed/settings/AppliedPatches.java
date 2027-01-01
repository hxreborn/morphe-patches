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

@SuppressWarnings("unused")
public final class AppliedPatches {

    static final String FILE_BROWSER = "fileBrowser";

    static final String CROP_RATIOS = "cropRatios";

    static final String EXPORT_FOLDER = "exportFolder";

    static final String EXPORT_SIZES = "exportSizes";

    static final String HIDDEN_FEATURES = "hiddenFeatures";

    static final String MISSING_FEATURES = "missingFeatures";

    static final String PLAIN_FONT = "plainFont";

    static final String DISABLE_PROMPTS = "disablePrompts";

    static final String DISABLE_ANALYTICS = "disableAnalytics";

    private static final List<String> KEYS = List.of(FILE_BROWSER, CROP_RATIOS, EXPORT_FOLDER, EXPORT_SIZES,
            HIDDEN_FEATURES, MISSING_FEATURES, PLAIN_FONT, DISABLE_PROMPTS, DISABLE_ANALYTICS);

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
