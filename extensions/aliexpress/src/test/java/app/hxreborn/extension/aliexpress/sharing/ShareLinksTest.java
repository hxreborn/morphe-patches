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
package app.hxreborn.extension.aliexpress.sharing;

import org.junit.Assert;
import org.junit.Test;

public class ShareLinksTest {

    private static final String PRODUCT_LINK = "https://www.aliexpress.com/item/1005013747393409.html";

    private static final String OPENED_LINK = PRODUCT_LINK + "?pdp_npi=4%40dis&spm=a1z65";

    private static final String SHORT_LINK = "https://a.aliexpress.com/_EGoLH4g";

    @Test
    public void productLinkDropsTrackingParameters() {
        Assert.assertEquals(PRODUCT_LINK, ShareLinks.productLink(OPENED_LINK));
        Assert.assertEquals(PRODUCT_LINK, ShareLinks.productLink(PRODUCT_LINK + "#reviews"));
    }

    @Test
    public void productLinkAcceptsOtherAliExpressAddresses() {
        for (String link : new String[] { "http://m.aliexpress.com/item/1005013747393409.html?a=b",
                "//es.aliexpress.com/item/1005013747393409.html", "https://aliexpress.com/i/1005013747393409.html",
                "https://www.aliexpress.us/item/1005013747393409.html",
                "https://www.aliexpress.com/item/Phone-Case/1005013747393409.html" }) {
            Assert.assertEquals(link, PRODUCT_LINK, ShareLinks.productLink(link));
        }
    }

    @Test
    public void otherPagesHaveNoProductLink() {
        for (String link : new String[] { "https://www.aliexpress.com/store/912345678", SHORT_LINK, "",
                "https://sale.aliexpress.com/coupon.html?back=//www.aliexpress.com/item/1005013747393409.html",
                "https://example.com/item/1005013747393409.html" }) {
            Assert.assertNull(link, ShareLinks.productLink(link));
        }
        Assert.assertNull(ShareLinks.productLink(null));
    }

    @Test
    public void shortLinkInsideServerTextBecomesProductLink() {
        FakeShareContent content = new FakeShareContent(OPENED_LINK, "Phone case " + SHORT_LINK + " 3.99");

        Assert.assertEquals(PRODUCT_LINK, ShareLinks.sanitize(SHORT_LINK, content));

        Assert.assertEquals("Phone case " + PRODUCT_LINK + " 3.99", content.patch_getContent());
        Assert.assertEquals("Phone case " + PRODUCT_LINK + " 3.99", content.patch_getOriginalContent());
    }

    @Test
    public void serverTextWithoutLinkStaysUnchanged() {
        FakeShareContent content = new FakeShareContent(OPENED_LINK, "Phone case");

        Assert.assertEquals(PRODUCT_LINK, ShareLinks.sanitize(SHORT_LINK, content));

        Assert.assertEquals("Phone case", content.patch_getContent());
        Assert.assertEquals("Phone case", content.patch_getOriginalContent());
    }

    @Test
    public void longLinkAfterServerErrorBecomesProductLink() {
        String fallbackLink = OPENED_LINK + "&srcSns=sns_Copy&businessType=ProductDetail";
        FakeShareContent content = new FakeShareContent(OPENED_LINK, "Phone case\n" + OPENED_LINK);

        Assert.assertEquals(PRODUCT_LINK, ShareLinks.sanitize(fallbackLink, content));

        Assert.assertEquals("Phone case\n" + PRODUCT_LINK, content.patch_getContent());
    }

    @Test
    public void missingServerTextAndLinkStillGiveProductLink() {
        FakeShareContent content = new FakeShareContent(OPENED_LINK, null);

        Assert.assertEquals(PRODUCT_LINK, ShareLinks.sanitize(null, content));
        Assert.assertEquals(PRODUCT_LINK, ShareLinks.sanitize("", content));

        Assert.assertNull(content.patch_getContent());
    }

    @Test
    public void storeShareKeepsServerLinkAndText() {
        FakeShareContent content = new FakeShareContent("https://www.aliexpress.com/store/912345678",
                "Store " + SHORT_LINK);

        Assert.assertEquals(SHORT_LINK, ShareLinks.sanitize(SHORT_LINK, content));

        Assert.assertEquals("Store " + SHORT_LINK, content.patch_getContent());
    }

    @Test
    public void unappliedPatchKeepsServerLink() {
        FakeShareContent content = new FakeShareContent(OPENED_LINK, SHORT_LINK);

        Assert.assertEquals(SHORT_LINK, ShareLinks.sanitizeIfEnabled(SHORT_LINK, content));

        Assert.assertEquals(SHORT_LINK, content.patch_getContent());
    }

}
