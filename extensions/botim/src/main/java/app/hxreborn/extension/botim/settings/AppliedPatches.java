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
package app.hxreborn.extension.botim.settings;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused")
public final class AppliedPatches {

    public static final String REMOVE_BOTIM_AI = "removeBotimAi";

    public static final String REMOVE_HOME_SECTIONS = "removeHomeSections";

    public static final String HIDE_ALL_TAB = "hideAllTab";

    public static final String HIDE_HOME_TAB = "hideHomeTab";

    public static final String DISABLE_BACKGROUND_LOGGING = "disableBackgroundLogging";

    private static final List<String> KEYS = Collections.unmodifiableList(Arrays.asList(REMOVE_BOTIM_AI,
            REMOVE_HOME_SECTIONS, HIDE_ALL_TAB, HIDE_HOME_TAB, DISABLE_BACKGROUND_LOGGING, "disableTracking",
            "fixSignIn", "removeUnusedPermissions", "spoofSignature", "unlockVip"));

    private AppliedPatches() {
    }

    private static String metadata(String key, boolean description) {
        return null;
    }

    public static List<String> keys() {
        return KEYS;
    }

    public static boolean isApplied(String key) {
        return name(key) != null;
    }

    public static String name(String key) {
        return metadata(key, false);
    }

}
