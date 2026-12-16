/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.deepseek.shumei;

import java.util.HashSet;
import java.util.Set;

import android.os.Process;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class DeviceCheckOptions {

    private static final String SU_PATHS_KEY = "b15";

    private static final String MAGISK_MOUNTS_KEY = "a135";

    private static final String UNSET_DEBUGGABLE_PROPERTY = "xo.debuggable";

    private DeviceCheckOptions() {
    }

    public static Set<String> withSuAndMagiskChecksNotCollected(Set<String> notCollect) {
        if (!PatchSettings.disableRootChecks()) {
            return notCollect;
        }
        Set<String> merged = new HashSet<>();
        if (notCollect != null) {
            merged.addAll(notCollect);
        }
        merged.add(MAGISK_MOUNTS_KEY);
        if (!Process.is64Bit()) {
            merged.add(SU_PATHS_KEY);
        }
        return merged;
    }

    public static String withDebuggablePropertyNotCollected(String property) {
        return PatchSettings.disableRootChecks() ? UNSET_DEBUGGABLE_PROPERTY : property;
    }

}
