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
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

public class SponsoredProductsTest {

    private static final Map<String, Object> CAPTURED_CHOICE = capturedProduct("1005009536242976", "gem");

    private static final Map<String, Object> CAPTURED_ORGANIC = capturedOrganic("1005013760955589");

    private static final Map<String, Object> CAPTURED_SPONSORED = capturedSponsored("1005012792773530");

    private static final Map<String, Object> CAPTURED_PROMOTED = capturedPromoted("1005008849299964");

    private static final Map<String, Object> CAPTURED_LAST_ORGANIC = capturedOrganic("1005009716817412");

    @Test
    public void removeCapturedSearchAdsFromContentWhileKeepingOrder() {
        List<Object> products = new ArrayList<>(Arrays.asList(CAPTURED_CHOICE, CAPTURED_ORGANIC, CAPTURED_SPONSORED,
                CAPTURED_PROMOTED, CAPTURED_LAST_ORGANIC));
        Map<String, Object> source = new HashMap<>();
        source.put("content", products);

        SponsoredProducts.filter(source, "content");

        Assert.assertEquals(Arrays.asList(CAPTURED_CHOICE, CAPTURED_ORGANIC, CAPTURED_LAST_ORGANIC),
                source.get("content"));
    }

    @Test
    public void removePromotedProductsFromListItems() {
        Map<String, Object> source = new HashMap<>();
        source.put("listItems", Arrays.asList(CAPTURED_PROMOTED, CAPTURED_ORGANIC));

        SponsoredProducts.filter(source, "listItems");

        Assert.assertEquals(Collections.singletonList(CAPTURED_ORGANIC), source.get("listItems"));
    }

    @Test
    public void retainProductsWithoutAdTagObject() {
        Map<String, Object> textTag = capturedProduct("1005000000000001", "natural");
        textTag.put("allPlatformInfo", Collections.singletonMap("adTag", "Ad"));
        Map<String, Object> otherInfo = capturedProduct("1005000000000002", "natural");
        otherInfo.put("allPlatformInfo", Collections.singletonMap("clickUrl", "//click"));
        List<Object> products = Arrays.asList(CAPTURED_ORGANIC, textTag, otherInfo);
        Map<String, Object> source = new HashMap<>();
        source.put("content", products);

        SponsoredProducts.filter(source, "content");

        Assert.assertSame(products, source.get("content"));
    }

    @Test
    public void retainContentRowsWithoutProductId() {
        Map<String, Object> filterGroup = new HashMap<>();
        filterGroup.put("paramName", "sortType");
        filterGroup.put("allPlatformInfo", Collections.singletonMap("adTag", adTag()));
        List<Object> rows = Arrays.asList(filterGroup, null);
        Map<String, Object> source = new HashMap<>();
        source.put("content", rows);

        SponsoredProducts.filter(source, "content");

        Assert.assertSame(rows, source.get("content"));
    }

    @Test
    public void removeAdjacentSponsoredProductsWhileKeepingOrganicOrder() {
        Map<String, Object> firstProduct = product("first", null);
        Map<String, Object> lastProduct = product("last", null);
        List<Object> products = new ArrayList<>(Arrays.asList(firstProduct, product("sponsored-first", new HashMap<>()),
                product("sponsored-last", new HashMap<>()), lastProduct));

        Map<String, Object> source = new HashMap<>();
        source.put("listItems", products);
        SponsoredProducts.filter(source, "listItems");

        Assert.assertEquals(Arrays.asList(firstProduct, lastProduct), source.get("listItems"));
    }

    @Test
    public void keepPageWhenEveryProductIsSponsored() {
        List<Object> products = new ArrayList<>(Arrays.asList(Collections.singletonMap("title", "header"),
                CAPTURED_PROMOTED, product("sponsored", new HashMap<>())));
        Map<String, Object> source = new HashMap<>();
        source.put("listItems", products);

        SponsoredProducts.filter(source, "listItems");

        Assert.assertSame(products, source.get("listItems"));
        Assert.assertEquals(3, products.size());
    }

    @Test
    public void retainNonProductRowsWithSponsorshipMetadata() {
        Map<String, Object> header = product(null, new HashMap<>());
        header.remove("productId");
        List<Object> products = new ArrayList<>(Arrays.asList(header, null, "unrecognized row"));

        Map<String, Object> source = new HashMap<>();
        source.put("listItems", products);
        SponsoredProducts.filter(source, "listItems");

        Assert.assertEquals(Arrays.asList(header, null, "unrecognized row"), source.get("listItems"));
    }

    @Test
    public void retainProductsWithNonObjectSponsorshipValues() {
        Map<String, Object> product = product("organic", "false");
        List<Object> products = new ArrayList<>(Collections.singletonList(product));

        Map<String, Object> source = new HashMap<>();
        source.put("listItems", products);
        SponsoredProducts.filter(source, "listItems");

        Assert.assertEquals(Collections.singletonList(product), source.get("listItems"));
    }

    @Test
    public void preserveOtherArraysContainingSponsoredProducts() {
        List<Object> images = Collections.singletonList(product("image", new HashMap<>()));
        Map<String, Object> source = new HashMap<>();
        source.put("images", images);

        SponsoredProducts.filter(source, "images");

        Assert.assertSame(images, source.get("images"));
    }

    @Test
    public void filterImmutableProductLists() {
        Map<String, Object> organic = product("organic", null);
        List<Object> products = Collections
            .unmodifiableList(Arrays.asList(product("sponsored", new HashMap<>()), organic));
        Map<String, Object> source = new HashMap<>();
        source.put("cells", products);

        SponsoredProducts.filter(source, "cells");

        Assert.assertEquals(Collections.singletonList(organic), source.get("cells"));
    }

    private static Map<String, Object> capturedProduct(String productId, String productType) {
        Map<String, Object> result = new HashMap<>();
        result.put("productId", productId);
        result.put("productType", productType);
        result.put("itemType", "productV3");
        return result;
    }

    private static Map<String, Object> capturedOrganic(String productId) {
        Map<String, Object> result = capturedProduct(productId, "natural");
        result.put("allPlatformInfo", new HashMap<>());
        return result;
    }

    private static Map<String, Object> capturedSponsored(String productId) {
        Map<String, Object> sponsorship = new HashMap<>();
        sponsorship.put("adTag", adTag());
        sponsorship.put("clickUrl", "//us-click.aliexpress.com/ci_bb");
        sponsorship.put("sessionId", "session");
        Map<String, Object> result = capturedProduct(productId, "ad");
        result.put("p4p", sponsorship);
        return result;
    }

    private static Map<String, Object> capturedPromoted(String productId) {
        Map<String, Object> promotion = new HashMap<>();
        promotion.put("adTag", adTag());
        promotion.put("clickUrl", "//us-click.aliexpress.com/ci_bb");
        Map<String, Object> result = capturedProduct(productId, "natural");
        result.put("allPlatformInfo", promotion);
        return result;
    }

    private static Map<String, Object> adTag() {
        Map<String, Object> result = new HashMap<>();
        result.put("displayTagType", "text");
        result.put("tagText", "Ad");
        return result;
    }

    private static Map<String, Object> product(String productId, Object sponsorship) {
        Map<String, Object> result = new HashMap<>();
        result.put("productId", productId);
        result.put("p4p", sponsorship);
        return result;
    }

}
