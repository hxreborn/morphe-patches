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
package app.hxreborn.extension.keepa.wishlist;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class AmazonSiteTest {

    @Test
    public void amazonHostsMapToKeepaDomains() {
        assertEquals(1, AmazonSite.domainOf("www.amazon.com"));
        assertEquals(2, AmazonSite.domainOf("www.amazon.co.uk"));
        assertEquals(3, AmazonSite.domainOf("www.amazon.de"));
    }

    @Test
    public void otherHostsHaveNoDomain() {
        String[] hosts = { "www.amazon.se", "amazon.com", "www.ebay.com", "www.amazon.com.evil.example", "www.amazon.",
                null };

        for (String host : hosts) {
            assertEquals(host, 0, AmazonSite.domainOf(host));
        }
    }

    @Test
    public void nameAndAddressUseTheDomain() {
        assertEquals("amazon.co.uk", AmazonSite.name(2));
        assertEquals("https://www.amazon.co.uk/hz/wishlist/ls", AmazonSite.address(2, "/hz/wishlist/ls"));
    }

    @Test
    public void readAddressAsksForUnpurchasedItems() {
        assertEquals("https://www.amazon.de/hz/wishlist/ls/LIST000001?filter=unpurchased&sort=date-added",
                new Wishlist(3, "LIST000001", "Gifts", 0).readAddress());
    }

}
