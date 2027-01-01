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
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

public class BundleDealsTest {

    private static final String BUNDLE_CHANNEL = "channelProduct";

    private static final String BUNDLE_PAGE_URL = "https://www.aliexpress.com/ssr/300000512/BundleDealsDutyCovered"
            + "?disableNav=YES&pha_manifest=ssr";

    private static final String RENAMED_BUNDLE_PAGE_URL = "https://www.aliexpress.com/ssr/300000512/BundleDeals2"
            + "?disableNav=YES&pha_manifest=ssr";

    private static final String SUPER_DEALS_URL = "https://www.aliexpress.com/ssr/300003081/dYfhSPzDmR?disableNav=YES";

    @Test
    public void removeBundleDealsWhileKeepingOtherProductsInOrder() {
        Map<String, Object> first = product("first", null);
        Map<String, Object> middle = product("middle", null);
        Map<String, Object> last = product("last", null);
        List<Object> products = new ArrayList<>(Arrays.asList(product("bundle-first", channel(BUNDLE_CHANNEL)), first,
                product("bundle-adjacent", channel(BUNDLE_CHANNEL)), middle, last,
                product("bundle-last", channel(BUNDLE_CHANNEL))));
        Map<String, Object> source = source("content", products);

        BundleDeals.filter(source, "content");

        Assert.assertEquals(Arrays.asList(first, middle, last), source.get("content"));
    }

    @Test
    public void showBundleDealsAsOrdinaryProductsWhenNothingElseIsLeft() {
        Map<String, Object> header = Collections.singletonMap("title", "header");
        List<Object> products = Arrays.asList(header, homeBundleCard("1005012729326464"),
                homeBundleCard("1005005253204415"));
        Map<String, Object> source = source("listItems", products);

        BundleDeals.filter(source, "listItems");

        Assert.assertEquals(Arrays.asList(header, homeCard("1005012729326464"), homeCard("1005005253204415")),
                source.get("listItems"));
    }

    @Test
    public void filterEveryProductListKey() {
        for (String key : Arrays.asList("content", "listItems", "cells")) {
            Map<String, Object> organic = product("organic", null);
            Map<String, Object> source = source(key,
                    Arrays.asList(product("bundle", channel(BUNDLE_CHANNEL)), organic));

            BundleDeals.filter(source, key);

            Assert.assertEquals(Collections.singletonList(organic), source.get(key));
        }
    }

    @Test
    public void keepProductsFromOtherChannels() {
        List<Object> products = Arrays.asList(product("other-channel", channel("superDeals")),
                product("no-type", new HashMap<>()), product("text-label", "Bundle deals"));
        Map<String, Object> source = source("content", products);

        BundleDeals.filter(source, "content");

        Assert.assertSame(products, source.get("content"));
    }

    @Test
    public void keepNonProductRowsWithBundleChannel() {
        Map<String, Object> header = product(null, channel(BUNDLE_CHANNEL));
        List<Object> rows = Arrays.asList(header, null, "unrecognized row");
        Map<String, Object> source = source("content", rows);

        BundleDeals.filter(source, "content");

        Assert.assertSame(rows, source.get("content"));
    }

    @Test
    public void preserveOtherArraysContainingBundleDeals() {
        List<Object> images = Collections.singletonList(product("image", channel(BUNDLE_CHANNEL)));
        Map<String, Object> source = source("images", images);

        BundleDeals.filter(source, "images");

        Assert.assertSame(images, source.get("images"));
    }

    @Test
    public void ignoreMissingAndNonListValues() {
        Map<String, Object> source = new HashMap<>();
        source.put("cells", "not a list");

        BundleDeals.filter(source, "content");
        BundleDeals.filter(source, "cells");

        Assert.assertFalse(source.containsKey("content"));
        Assert.assertEquals("not a list", source.get("cells"));
    }

    @Test
    public void findHomeTileInEitherRowSlot() {
        Assert.assertEquals(0,
                BundleDeals.cellIndex(row(cell("nnJumpUrl", BUNDLE_PAGE_URL), cell("dealsJumpUrl", SUPER_DEALS_URL)),
                        BundleDeals.BUNDLE_PAGE));
        Assert.assertEquals(1,
                BundleDeals.cellIndex(row(cell("dealsJumpUrl", SUPER_DEALS_URL), cell("dealsJumpUrl", BUNDLE_PAGE_URL)),
                        BundleDeals.BUNDLE_PAGE));
    }

    @Test
    public void findRenamedBundleTileInEitherRowSlot() {
        Assert.assertEquals(0,
                BundleDeals.cellIndex(
                        row(cell("nnJumpUrl", RENAMED_BUNDLE_PAGE_URL), cell("dealsJumpUrl", SUPER_DEALS_URL)),
                        BundleDeals.BUNDLE_PAGE));
        Assert.assertEquals(1,
                BundleDeals.cellIndex(
                        row(cell("dealsJumpUrl", SUPER_DEALS_URL), cell("nnJumpUrl", RENAMED_BUNDLE_PAGE_URL)),
                        BundleDeals.BUNDLE_PAGE));
    }

    @Test
    public void findSuperDealsTileInEitherRowSlot() {
        Assert.assertEquals(1,
                BundleDeals.cellIndex(
                        row(cell("nnJumpUrl", RENAMED_BUNDLE_PAGE_URL), cell("dealsJumpUrl", SUPER_DEALS_URL)),
                        BundleDeals.SUPER_DEALS_PAGE));
        Assert.assertEquals(0,
                BundleDeals.cellIndex(row(cell("dealsJumpUrl", SUPER_DEALS_URL), cell("nnJumpUrl", BUNDLE_PAGE_URL)),
                        BundleDeals.SUPER_DEALS_PAGE));
        Assert.assertEquals(1, BundleDeals.homeTileIndex(tileRow(1, 1), BundleDeals.SUPER_DEALS_PAGE));
    }

    @Test
    public void keepRowsWithoutExactlyOneBundleTile() {
        Map<String, Object> bundleTile = cell("nnJumpUrl", BUNDLE_PAGE_URL);
        Map<String, Object> superDeals = cell("dealsJumpUrl", SUPER_DEALS_URL);

        Assert.assertEquals(BundleDeals.NO_TILE,
                BundleDeals.cellIndex(row(superDeals, cell("nnJumpUrl", SUPER_DEALS_URL)), BundleDeals.BUNDLE_PAGE));
        Assert.assertEquals(BundleDeals.NO_TILE,
                BundleDeals.cellIndex(row(bundleTile, cell("nnJumpUrl", BUNDLE_PAGE_URL)), BundleDeals.BUNDLE_PAGE));
        Assert.assertEquals(BundleDeals.NO_TILE,
                BundleDeals.cellIndex(row(bundleTile, superDeals, superDeals), BundleDeals.BUNDLE_PAGE));
        Assert.assertEquals(BundleDeals.NO_TILE, BundleDeals.cellIndex(row(bundleTile), BundleDeals.BUNDLE_PAGE));
        Assert.assertEquals(BundleDeals.NO_TILE,
                BundleDeals.cellIndex(row(cell("trackUrl", BUNDLE_PAGE_URL), superDeals), BundleDeals.BUNDLE_PAGE));
        Assert.assertEquals(BundleDeals.NO_TILE,
                BundleDeals.cellIndex(Collections.singletonMap("data", "not a list"), BundleDeals.BUNDLE_PAGE));
        Assert.assertEquals(BundleDeals.NO_TILE, BundleDeals.cellIndex(null, BundleDeals.BUNDLE_PAGE));
    }

    @Test
    public void findHomeTileInRowOfTwoWeightedCells() {
        Assert.assertEquals(0, BundleDeals.homeTileIndex(tileRow(1, 1), BundleDeals.BUNDLE_PAGE));
    }

    @Test
    public void ignoreRowsShapedUnlikeTheHomeRow() {
        Assert.assertEquals(BundleDeals.NO_TILE, BundleDeals.homeTileIndex(tileRow(0, 0), BundleDeals.BUNDLE_PAGE));
        Assert.assertEquals(BundleDeals.NO_TILE, BundleDeals.homeTileIndex(tileRow(0, 1), BundleDeals.BUNDLE_PAGE));
        Assert.assertEquals(BundleDeals.NO_TILE,
                BundleDeals.homeTileIndex(tileRow(1, 1).add(new FakeTemplateNode(1)), BundleDeals.BUNDLE_PAGE));
    }

    @Test
    public void recognizeHomeBundleFloorByItsLink() {
        Map<String, Object> bundleFloor = new HashMap<>();
        bundleFloor.put("title", "Bundle deals");
        bundleFloor.put("url", BUNDLE_PAGE_URL + "?disableNav=YES&businessCode=guide");
        Map<String, Object> superDeals = new HashMap<>();
        superDeals.put("url", SUPER_DEALS_URL);
        Map<String, Object> mentionsBundlePage = new HashMap<>();
        mentionsBundlePage.put("trackUrl", BUNDLE_PAGE_URL);
        Map<String, Object> renamedBundleFloor = Collections.singletonMap("url", RENAMED_BUNDLE_PAGE_URL);

        Assert.assertTrue(BundleDeals.isBundleFloor(bundleFloor));
        Assert.assertTrue(BundleDeals.isBundleFloor(renamedBundleFloor));
        Assert.assertFalse(BundleDeals.isBundleFloor(superDeals));
        Assert.assertFalse(BundleDeals.isBundleFloor(mentionsBundlePage));
        Assert.assertFalse(BundleDeals.isBundleFloor(new HashMap<>()));
        Assert.assertFalse(BundleDeals.isBundleFloor(null));
    }

    private static FakeTemplateNode tileRow(double firstWeight, double secondWeight) {
        return new FakeTemplateNode(0)
            .withTemplateData(row(cell("nnJumpUrl", BUNDLE_PAGE_URL), cell("dealsJumpUrl", SUPER_DEALS_URL)))
            .add(new FakeTemplateNode(firstWeight))
            .add(new FakeTemplateNode(secondWeight));
    }

    @SafeVarargs
    private static Map<String, Object> row(Map<String, Object>... cells) {
        Map<String, Object> result = new HashMap<>();
        result.put("data", new ArrayList<Object>(Arrays.asList(cells)));
        return result;
    }

    private static Map<String, Object> cell(String linkKey, String link) {
        Map<String, Object> fields = new HashMap<>();
        fields.put(linkKey, link);
        Map<String, Object> result = new HashMap<>();
        result.put("fields", fields);
        return result;
    }

    private static Map<String, Object> source(String key, List<Object> products) {
        Map<String, Object> result = new HashMap<>();
        result.put(key, products);
        return result;
    }

    private static Map<String, Object> product(String productId, Object channel) {
        Map<String, Object> result = new HashMap<>();
        result.put("productId", productId);
        result.put("rainbow", channel);
        return result;
    }

    private static Map<String, Object> homeCard(String productId) {
        Map<String, Object> result = new HashMap<>();
        result.put("itemCardType", "recommend_card");
        result.put("itemType", "rmdproductV3");
        result.put("productDetailUrl", "https://www.aliexpress.com/item/" + productId + ".html");
        result.put("productId", productId);
        result.put("productType", "natural");
        return result;
    }

    private static Map<String, Object> homeBundleCard(String productId) {
        String bundleLink = BUNDLE_PAGE_URL + "&productIds=" + productId + "&sourceName=RECOMMENDProduct";
        Map<String, Object> bundleOffer = channel(BUNDLE_CHANNEL);
        bundleOffer.put("needReplaceUrl", "true");
        bundleOffer.put("textColor", "#F00633");
        bundleOffer.put("title", "Bundle deals");
        bundleOffer.put("url", bundleLink);
        Map<String, Object> result = homeCard(productId);
        result.put("productDetailUrl", bundleLink);
        result.put("rainbow", bundleOffer);
        return result;
    }

    private static Map<String, Object> channel(String type) {
        Map<String, Object> result = new HashMap<>();
        result.put("rainbowType", type);
        return result;
    }

}
