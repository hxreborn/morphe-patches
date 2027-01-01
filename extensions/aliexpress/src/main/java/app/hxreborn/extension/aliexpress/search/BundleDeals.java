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
package app.hxreborn.extension.aliexpress.search;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.hxreborn.extension.aliexpress.PatchSettings;

@SuppressWarnings("unused")
public final class BundleDeals {

    static final int NO_TILE = -1;

    static final String BUNDLE_PAGE = "/ssr/300000512/";

    static final String SUPER_DEALS_PAGE = "/ssr/300003081/";

    private static final Set<String> PRODUCT_LISTS = Set.of("content", "listItems", "cells");

    private static final String PRODUCT_ID = "productId";

    private static final String CHANNEL = "rainbow";

    private static final String CHANNEL_TYPE = "rainbowType";

    private static final String BUNDLE_CHANNEL = "channelProduct";

    private static final String PRODUCT_LINK = "productDetailUrl";

    private static final String PRODUCT_PAGE = "https://www.aliexpress.com/item/";

    private static final String FLOOR_LINK = "url";

    private static final String ROW_CELLS = "data";

    private static final String CELL_FIELDS = "fields";

    private static final String CELL_LINK_SUFFIX = "JumpUrl";

    private static final int ROW_CELL_COUNT = 2;

    private static final int NODE_GONE = 2;

    private static final int HORIZONTAL = 0;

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

    public static void hideHomeTileIfEnabled(Object node, int orientation) {
        if (orientation != HORIZONTAL || !(node instanceof TemplateNode row)) {
            return;
        }
        if (PatchSettings.removeBundleDeals()) {
            hideHomeTile(row, BUNDLE_PAGE);
        }
        if (PatchSettings.hideSuperDeals()) {
            hideHomeTile(row, SUPER_DEALS_PAGE);
        }
    }

    private static void hideHomeTile(TemplateNode row, String page) {
        int tile = homeTileIndex(row, page);
        if (tile != NO_TILE) {
            ((TemplateNode) row.patch_getChildren().get(tile)).patch_setVisibility(NODE_GONE);
        }
    }

    static int homeTileIndex(TemplateNode row, String page) {
        List<?> cells = row.patch_getChildren();
        if (cells == null || cells.size() != ROW_CELL_COUNT) {
            return NO_TILE;
        }
        for (Object cell : cells) {
            if (!(cell instanceof TemplateNode node) || node.patch_getWeight() <= 0) {
                return NO_TILE;
            }
        }
        return cellIndex(row.patch_getTemplateData(), page);
    }

    static int cellIndex(Map<String, Object> floor, String page) {
        if (floor == null || !(floor.get(ROW_CELLS) instanceof List<?> cells) || cells.size() != ROW_CELL_COUNT) {
            return NO_TILE;
        }
        boolean firstLinksPage = linksTo(cells.get(0), page);
        if (firstLinksPage == linksTo(cells.get(1), page)) {
            return NO_TILE;
        }
        return firstLinksPage ? 0 : 1;
    }

    private static boolean linksTo(Object cell, String page) {
        if (!(cell instanceof Map<?, ?> cellData) || !(cellData.get(CELL_FIELDS) instanceof Map<?, ?> fields)) {
            return false;
        }
        for (Map.Entry<?, ?> field : fields.entrySet()) {
            if (field.getKey() instanceof String key && key.endsWith(CELL_LINK_SUFFIX)
                    && field.getValue() instanceof String link && link.contains(page)) {
                return true;
            }
        }
        return false;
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
        if (!containsBundleDeal(products)) {
            return;
        }
        if (!containsOtherProduct(products)) {
            showAsOrdinaryProducts(products);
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

    @SuppressWarnings("unchecked")
    private static void showAsOrdinaryProducts(List<?> products) {
        for (Object item : products) {
            if (isBundleDeal(item)) {
                Map<String, Object> product = (Map<String, Object>) item;
                product.remove(CHANNEL);
                product.put(PRODUCT_LINK, PRODUCT_PAGE + product.get(PRODUCT_ID) + ".html");
            }
        }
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
