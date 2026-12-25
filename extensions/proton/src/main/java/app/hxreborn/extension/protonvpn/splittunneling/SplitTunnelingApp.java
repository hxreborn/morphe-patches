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
package app.hxreborn.extension.protonvpn.splittunneling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

final class SplitTunnelingApp {

    final String packageName;

    final String label;

    final int category;

    final Set<SplitTunnelingCategory> detected;

    final Set<String> words;

    final boolean fullyRead;

    SplitTunnelingApp(String packageName, String label, int category, Set<SplitTunnelingCategory> detected) {
        this(packageName, label, category, detected, Collections.emptySet());
    }

    SplitTunnelingApp(String packageName, String label, int category, Set<SplitTunnelingCategory> detected,
            Set<String> words) {
        this(packageName, label, category, detected, words, true);
    }

    SplitTunnelingApp(String packageName, String label, int category, Set<SplitTunnelingCategory> detected,
            Set<String> words, boolean fullyRead) {
        this.packageName = packageName;
        this.label = label;
        this.category = category;
        this.detected = detected;
        this.words = words;
        this.fullyRead = fullyRead;
    }

    static boolean allFullyRead(List<SplitTunnelingApp> apps) {
        for (SplitTunnelingApp app : apps) {
            if (!app.fullyRead) {
                return false;
            }
        }
        return true;
    }

    static List<String> packageNames(List<SplitTunnelingApp> apps) {
        final List<String> packageNames = new ArrayList<>();
        for (SplitTunnelingApp app : apps) {
            packageNames.add(app.packageName);
        }
        return packageNames;
    }

}
