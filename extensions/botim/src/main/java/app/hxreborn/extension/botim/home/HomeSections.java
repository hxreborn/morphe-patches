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
package app.hxreborn.extension.botim.home;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.hxreborn.extension.botim.PatchSettings;

@SuppressWarnings("unused")
public final class HomeSections {

    private static final Set<String> SERVICES_AND_DISCOVER_ITEM_IDS = Collections.unmodifiableSet(new HashSet<>(
            Arrays.asList("services.root", "discover.root", "slot.botim.home.services", "slot.botim.home.discover")));

    private static final String ITEM_ID_KEY = "id";

    private HomeSections() {

    }

    public static boolean showsSearchBar(boolean shownByHost) {
        return shownByHost && !PatchSettings.areHomeSectionsRemoved();
    }

    public static List<Object> withoutServicesAndDiscover(List<Object> items) {
        if (!PatchSettings.areHomeSectionsRemoved()) {
            return items;
        }
        List<Object> visible = new ArrayList<>(items.size());
        for (Object item : items) {
            if (item instanceof Map && SERVICES_AND_DISCOVER_ITEM_IDS.contains(((Map<?, ?>) item).get(ITEM_ID_KEY))) {
                continue;
            }
            visible.add(item);
        }
        return visible;
    }

}
