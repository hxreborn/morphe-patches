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
package app.hxreborn.extension.shared.patchesmenu;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class AppliedPatchNames {

    private AppliedPatchNames() {
    }

    public static Set<String> of(List<String> keys, PatchNameLookup lookup) {
        Set<String> names = new LinkedHashSet<>();
        for (String key : keys) {
            String name = lookup.name(key);
            if (name != null) {
                names.add(name);
            }
        }
        return names;
    }

}
