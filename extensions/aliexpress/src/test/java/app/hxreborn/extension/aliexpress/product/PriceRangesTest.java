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
package app.hxreborn.extension.aliexpress.product;

import java.util.HashMap;
import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

public class PriceRangesTest {

    @Test
    public void showRangeWhenHighestPriceIsAtLeastTwiceTheShownPrice() {
        assertRange("1,41€ - 41,59€", page("1,41€|1|41", "41.59", "41,59€"));
        assertRange("2,00€ - 4,00€", page("2,00€|2|00", "4.0", "4,00€"));
    }

    @Test
    public void keepPriceWhenNoOptionCostsMuchMore() {
        assertRange(null, page("2,63€|2|63", "4.29", "4,29€"));
        assertRange(null, page("39,39€|39|39", "41.59", "41,59€"));
    }

    @Test
    public void keepPriceWhenReplyHasNoOptionPrices() {
        Map<String, Object> page = page("44,79€|44|79", "116.99", "116,99€");
        nested(page, "global", "bizContext").remove("localSyncInfo");

        assertRange(null, page);
    }

    @Test
    public void readPricesWithThousandsMark() {
        assertRange("199,00€ - 1.006,69€", page("199,00€|199|00", "1006.69", "1.006,69€"));
        assertRange(null, page("1.006,69€|1006|69", "1200.0", "1.200,00€"));
    }

    @Test
    public void readPricesWithoutDecimals() {
        assertRange("¥300 - ¥4,500", page("¥300|300|", "4500.0", "¥4,500"));
    }

    @Test
    public void keepUnreadablePrices() {
        assertRange(null, page("Sold out", "41.59", "41,59€"));
        assertRange(null, page("1,41€|1|41", "", "41,59€"));
        assertRange(null, page("1,41€|1|41", null, null));
    }

    @Test
    public void ignoreOtherReplies() {
        PriceRanges.show(null);
        PriceRanges.show(new HashMap<>());
    }

    private static void assertRange(String expected, Map<String, Object> page) {
        PriceRanges.show(page);

        Assert.assertEquals(expected, nested(page, "data", "price_banner", "fields", "price").get("rangePrice"));
    }

    private static Map<String, Object> page(String shownPrice, String highestValue, String highestFormatted) {
        Map<String, Object> page = new HashMap<>();
        Map<String, Object> price = nested(page, "data", "price_banner", "fields", "price");
        price.put("sellPriceLocal", shownPrice);
        nested(page, "data", "title", "fields").put("text", "Mini drone");
        Map<String, Object> highestPrice = nested(page, "global", "bizContext", "priceInfo", "saleMaxPrice");
        highestPrice.put("value", highestValue);
        highestPrice.put("amountCent", highestFormatted);
        nested(page, "global", "bizContext", "localSyncInfo", "skuPriceMap");
        return page;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> nested(Map<String, Object> root, String... keys) {
        Map<String, Object> current = root;
        for (String key : keys) {
            if (!current.containsKey(key)) {
                current.put(key, new HashMap<>());
            }
            current = (Map<String, Object>) current.get(key);
        }
        return current;
    }

}
