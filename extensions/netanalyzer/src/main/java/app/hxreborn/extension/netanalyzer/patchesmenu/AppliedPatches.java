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
package app.hxreborn.extension.netanalyzer.patchesmenu;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
final class AppliedPatches {

    private static final String NAME_SEPARATOR = "\n";

    private AppliedPatches() {
    }

    private static String entries() {
        return "";
    }

    static List<String> names() {
        List<String> names = new ArrayList<>();
        for (String name : entries().split(NAME_SEPARATOR)) {
            if (!name.isEmpty()) {
                names.add(name);
            }
        }
        return names;
    }

}
