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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class AppliedPatches {

    static final String AMOLED_THEME = "amoledTheme";

    static final String DOWNLOAD_VIDEOS = "downloadVideos";

    static final String KEEP_PLAYING = "keepPlaying";

    static final String REMEMBER_VIDEO_QUALITY = "rememberVideoQuality";

    private static final List<String> KEYS = Collections
        .unmodifiableList(Arrays.asList(DOWNLOAD_VIDEOS, KEEP_PLAYING, AMOLED_THEME, REMEMBER_VIDEO_QUALITY));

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

}
