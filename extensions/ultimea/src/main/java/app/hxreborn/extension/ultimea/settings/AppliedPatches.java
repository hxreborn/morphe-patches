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
package app.hxreborn.extension.ultimea.settings;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused")
public final class AppliedPatches {

    public static final String REMOVE_DISTRACTIONS = "removeDistractions";

    public static final String REMOVE_POPUPS = "removePopups";

    public static final String STOP_FIRMWARE_REMINDERS = "stopFirmwareReminders";

    public static final String FINE_EQUALIZER = "fineEqualizer";

    public static final String LOCAL_EQUALIZER_PRESETS = "localEqualizerPresets";

    public static final String ACCENT_COLOR = "accentColor";

    private static final List<String> KEYS = Collections
        .unmodifiableList(Arrays.asList("disableTracking", REMOVE_DISTRACTIONS, REMOVE_POPUPS, STOP_FIRMWARE_REMINDERS,
                "xupmix", FINE_EQUALIZER, LOCAL_EQUALIZER_PRESETS, ACCENT_COLOR, "darkTheme"));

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

    public static boolean disableTracking() {
        return isApplied("disableTracking");
    }

}
