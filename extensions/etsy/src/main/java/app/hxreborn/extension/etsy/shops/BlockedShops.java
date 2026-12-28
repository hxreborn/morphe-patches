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
package app.hxreborn.extension.etsy.shops;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import android.content.SharedPreferences;

final class BlockedShops {

    private static final String SHOP_IDS_KEY = "shop_ids";

    private final SharedPreferences preferences;

    BlockedShops(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    boolean contains(long shopId) {
        return shopIds().contains(Long.toString(shopId));
    }

    boolean toggle(long shopId) {
        Set<String> shopIds = new HashSet<>(shopIds());
        boolean blocked = shopIds.add(Long.toString(shopId));
        if (!blocked) {
            shopIds.remove(Long.toString(shopId));
        }
        this.preferences.edit().putStringSet(SHOP_IDS_KEY, shopIds).apply();
        return blocked;
    }

    ArrayList<?> removeListings(ArrayList<?> listings, ShopIdReader reader) {
        Set<String> shopIds = shopIds();
        if (shopIds.isEmpty()) {
            return listings;
        }
        ArrayList<Object> kept = new ArrayList<>(listings.size());
        for (Object listing : listings) {
            if (!shopIds.contains(Long.toString(reader.shopIdOf(listing)))) {
                kept.add(listing);
            }
        }
        return kept;
    }

    private Set<String> shopIds() {
        return this.preferences.getStringSet(SHOP_IDS_KEY, Collections.emptySet());
    }

}
