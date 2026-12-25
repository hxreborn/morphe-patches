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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public final class WishlistLinkTest {

    @Test
    public void everyFormOfAListLinkGivesItsSiteAndId() {
        String[] links = { "https://www.amazon.de/hz/wishlist/ls/LIST000001",
                "https://amazon.de/hz/wishlist/ls/LIST000001", "http://www.amazon.de/hz/wishlist/ls/LIST000001/",
                "www.amazon.de/hz/wishlist/ls/LIST000001", "HTTPS://WWW.Amazon.DE/hz/wishlist/ls/LIST000001",
                "https://www.amazon.de/-/en/hz/wishlist/ls/LIST000001?ref_=wl_share&type=wishlist",
                "https://www.amazon.de/-/en_GB/hz/wishlist/ls/LIST000001",
                "https://www.amazon.de/hz/wishlist/ls/LIST000001/ref=cm_sw_r?filter=all#items",
                "https://www.amazon.de/gp/registry/wishlist/LIST000001",
                "Look at my list: https://www.amazon.de/hz/wishlist/ls/LIST000001. Thanks!",
                "Gifts\n(https://www.amazon.de/hz/wishlist/ls/LIST000001)" };

        for (String link : links) {
            Wishlist list = WishlistLink.find(link);

            assertEquals(link, "https://www.amazon.de/hz/wishlist/ls/LIST000001?filter=unpurchased&sort=date-added",
                    list.readAddress());
        }
    }

    @Test
    public void regionsWithTwoPartNamesAreKept() {
        assertEquals("amazon.co.uk", siteOf("https://www.amazon.co.uk/hz/wishlist/ls/LIST000001"));
        assertEquals("amazon.com.mx", siteOf("https://www.amazon.com.mx/hz/wishlist/ls/LIST000001"));
        assertEquals("amazon.com", siteOf("https://www.amazon.com/hz/wishlist/ls/LIST000001"));
    }

    @Test
    public void otherSitesAndPagesAreRefused() {
        String[] links = { "", "LIST000001", "https://www.amazon.com.example.org/hz/wishlist/ls/LIST000001",
                "https://www.amazon.com@example.org/hz/wishlist/ls/LIST000001",
                "https://example.org@www.amazon.com/hz/wishlist/ls/LIST000001",
                "https://example.org/www.amazon.com/hz/wishlist/ls/LIST000001",
                "https://example.org/?to=https://www.amazon.com/hz/wishlist/ls/LIST000001",
                "https://notamazon.com/hz/wishlist/ls/LIST000001", "https://my-amazon.com/hz/wishlist/ls/LIST000001",
                "https://evil.amazon.com/hz/wishlist/ls/LIST000001", "https://www.amazon.se/hz/wishlist/ls/LIST000001",
                "ftp://www.amazon.com/hz/wishlist/ls/LIST000001", "https://www.amazon.com/hz/wishlist/ls",
                "https://www.amazon.com/hz/wishlist/ls/ref=nav_wishlist", "https://www.amazon.com/dp/B000000001" };

        for (String link : links) {
            assertNull(link, WishlistLink.find(link));
            assertFalse(link, WishlistLink.hasShortLink(link));
        }
    }

    @Test
    public void aListLinkAfterAnotherLinkIsFound() {
        Wishlist list = WishlistLink.find(
                "https://www.amazon.se/hz/wishlist/ls/LIST000002 " + "https://www.amazon.fr/hz/wishlist/ls/LIST000001");

        assertEquals("LIST000001", list.id);
    }

    @Test
    public void shortLinksAreRecognised() {
        assertTrue(WishlistLink.hasShortLink("https://amzn.to/3AbCdEf"));
        assertTrue(WishlistLink.hasShortLink("My list https://a.co/d/3AbCdEf"));
        assertTrue(WishlistLink.hasShortLink("amzn.eu/d/3AbCdEf"));
        assertFalse(WishlistLink.hasShortLink("https://pizza.co/d/3AbCdEf"));
        assertFalse(WishlistLink.hasShortLink("https://amzn.to.example.org/3AbCdEf"));
        assertNull(WishlistLink.find("https://amzn.to/3AbCdEf"));
    }

    private static String siteOf(String link) {
        return AmazonSite.name(WishlistLink.find(link).domain);
    }

}
