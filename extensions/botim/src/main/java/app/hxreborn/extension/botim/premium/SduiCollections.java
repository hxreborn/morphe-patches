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
package app.hxreborn.extension.botim.premium;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@SuppressWarnings("unused")
public final class SduiCollections {

    private static final Set<String> VIP_UPSELL_ITEM_IDS = Collections
        .unmodifiableSet(new HashSet<>(Arrays.asList("screen_vip.root", "slot.botim.home.vip")));

    private SduiCollections() {

    }

    public static List<Object> withoutVipUpsell(List<Object> items) {
        List<Object> visible = new ArrayList<>(items.size());
        for (Object item : items) {
            if (item instanceof Map && VIP_UPSELL_ITEM_IDS.contains(((Map<?, ?>) item).get("id"))) {
                continue;
            }
            visible.add(item);
        }
        return visible;
    }

}
