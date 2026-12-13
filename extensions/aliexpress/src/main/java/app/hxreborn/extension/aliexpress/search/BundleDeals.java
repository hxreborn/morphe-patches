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
package app.hxreborn.extension.aliexpress.search;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.hxreborn.extension.aliexpress.PatchSettings;

@SuppressWarnings("unused")
public final class BundleDeals {

    private static final Set<String> PRODUCT_LISTS = Set.of("content", "listItems", "cells");

    private static final String PRODUCT_ID = "productId";

    private static final String CHANNEL = "rainbow";

    private static final String CHANNEL_TYPE = "rainbowType";

    private static final String BUNDLE_CHANNEL = "channelProduct";

    private static final String BUNDLE_PAGE = "/BundleDealsDutyCovered";

    private static final String FLOOR_LINK = "url";

    private BundleDeals() {
    }

    public static void filterIfEnabled(Map<String, Object> source, String key) {
        if (PatchSettings.removeBundleDeals()) {
            filter(source, key);
        }
    }

    public static boolean isHiddenHomeFloor(Map<String, Object> fields) {
        return isBundleFloor(fields) && PatchSettings.removeBundleDeals();
    }

    static boolean isBundleFloor(Map<String, Object> fields) {
        return fields != null && fields.get(FLOOR_LINK) instanceof String link && link.contains(BUNDLE_PAGE);
    }

    static void filter(Map<String, Object> source, String key) {
        if (!PRODUCT_LISTS.contains(key)) {
            return;
        }
        Object value = source.get(key);
        if (!(value instanceof List<?> products)) {
            return;
        }
        if (!containsBundleDeal(products) || !containsOtherProduct(products)) {
            return;
        }
        List<Object> filtered = new ArrayList<>(products.size());
        for (Object item : products) {
            if (!isBundleDeal(item)) {
                filtered.add(item);
            }
        }
        source.put(key, filtered);
    }

    private static boolean containsOtherProduct(List<?> products) {
        for (Object product : products) {
            if (isProduct(product) && !isBundleDeal(product)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsBundleDeal(List<?> products) {
        for (Object product : products) {
            if (isBundleDeal(product)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isProduct(Object item) {
        return item instanceof Map<?, ?> product && product.get(PRODUCT_ID) != null;
    }

    private static boolean isBundleDeal(Object item) {
        if (!(item instanceof Map<?, ?> product) || product.get(PRODUCT_ID) == null) {
            return false;
        }
        return product.get(CHANNEL) instanceof Map<?, ?> channel && BUNDLE_CHANNEL.equals(channel.get(CHANNEL_TYPE));
    }

}
