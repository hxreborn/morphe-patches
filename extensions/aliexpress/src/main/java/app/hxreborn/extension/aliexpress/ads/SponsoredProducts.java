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
package app.hxreborn.extension.aliexpress.ads;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.hxreborn.extension.aliexpress.PatchSettings;

@SuppressWarnings("unused")
public final class SponsoredProducts {

    private static final Set<String> PRODUCT_LISTS = Set.of("listItems", "cells", "content");

    private static final String PRODUCT_ID = "productId";

    private static final String SPONSORSHIP = "p4p";

    private static final String PLATFORM_PROMOTION = "allPlatformInfo";

    private static final String AD_TAG = "adTag";

    private SponsoredProducts() {
    }

    public static void filterIfEnabled(Map<String, Object> source, String key) {
        if (PatchSettings.removeSponsoredItems()) {
            filter(source, key);
        }
    }

    static void filter(Map<String, Object> source, String key) {
        if (!PRODUCT_LISTS.contains(key)) {
            return;
        }
        Object value = source.get(key);
        if (!(value instanceof List<?> products)) {
            return;
        }
        if (!containsSponsoredProduct(products) || !containsOrganicProduct(products)) {
            return;
        }
        List<Object> filtered = new ArrayList<>(products.size());
        for (Object item : products) {
            if (isSponsoredProduct(item)) {
                continue;
            }
            filtered.add(item);
        }
        source.put(key, filtered);
    }

    private static boolean containsOrganicProduct(List<?> products) {
        for (Object product : products) {
            if (isProduct(product) && !isSponsoredProduct(product)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsSponsoredProduct(List<?> products) {
        for (Object product : products) {
            if (isSponsoredProduct(product)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isProduct(Object item) {
        return item instanceof Map<?, ?> product && product.get(PRODUCT_ID) != null;
    }

    private static boolean isSponsoredProduct(Object item) {
        if (!(item instanceof Map<?, ?> product)) {
            return false;
        }
        if (product.get(PRODUCT_ID) == null) {
            return false;
        }
        if (product.get(SPONSORSHIP) instanceof Map<?, ?>) {
            return true;
        }
        return product.get(PLATFORM_PROMOTION) instanceof Map<?, ?> promotion
                && promotion.get(AD_TAG) instanceof Map<?, ?>;
    }

}
