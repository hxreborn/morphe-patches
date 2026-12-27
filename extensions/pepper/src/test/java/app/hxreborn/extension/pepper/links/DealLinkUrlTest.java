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
package app.hxreborn.extension.pepper.links;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class DealLinkUrlTest {

    private static final String DOMAINS = "chollometro.com,dealabs.com,hotukdeals.com,mydealz.de,pepper.com,pepper.pl,"
            + "pepperdeals.com,pepperdeals.se,preisjaeger.at,promodescuentos.com";

    private static final String VISIT_LINK = "https://www.pepperdeals.com/visit/thread/18287?API=true";

    private static final String REDIRECT = "https://path.pepperdeals.com/pepper-us/redirect?url="
            + "https%3A%2F%2Fwww.walmart.com%2Fip%2FSocks%2F2021%3Fveh%3Daff%26wmlspartner%3Dimp_1%26color%3Dred"
            + "&product=ppr-us-1&referer=https%3A%2F%2Fwww.pepperdeals.com";

    @Test
    public void recognisesAVisitLinkOnAFirstPartyHost() {
        assertTrue(DealLinkUrl.isVisitLink(VISIT_LINK, DOMAINS));
        assertTrue(DealLinkUrl.isVisitLink("https://www.chollometro.com/visit/thread/7", DOMAINS));
        assertTrue(DealLinkUrl.isVisitLink("https://www.mydealz.de/visit/thread/7?API=true", DOMAINS));
    }

    @Test
    public void recognisesTheRegionalPepperHosts() {
        assertTrue(DealLinkUrl.isVisitLink("https://nl.pepper.com/visit/thread/431575?API=true", DOMAINS));
        assertTrue(DealLinkUrl.isFirstParty("https://path-nl.pepper.com/pepper-nl/redirect?product=1", DOMAINS));
    }

    @Test
    public void ignoresVisitPathsOnOtherHosts() {
        assertFalse(DealLinkUrl.isVisitLink("https://www.example.com/visit/thread/1", DOMAINS));
        assertFalse(DealLinkUrl.isVisitLink("https://evilpepperdeals.com/visit/thread/1", DOMAINS));
        assertFalse(DealLinkUrl.isVisitLink("https://www.example.com/?next=https://pepperdeals.com/visit/", DOMAINS));
    }

    @Test
    public void ignoresFirstPartyPagesThatAreNotVisitLinks() {
        assertFalse(DealLinkUrl.isVisitLink("https://www.pepperdeals.com/deals/some-deal-18287", DOMAINS));
        assertFalse(DealLinkUrl.isVisitLink("intent://visit/thread/1", DOMAINS));
    }

    @Test
    public void readsTheMerchantUrlFromTheRedirectQuery() {
        assertEquals("https://www.walmart.com/ip/Socks/2021?veh=aff&wmlspartner=imp_1&color=red",
                DealLinkUrl.embeddedMerchantUrl(REDIRECT));
    }

    @Test
    public void returnsNullWhenTheRedirectHasNoMerchantUrl() {
        assertNull(DealLinkUrl.embeddedMerchantUrl("https://path.pepperdeals.com/pepper-us/redirect?product=1"));
        assertNull(DealLinkUrl.embeddedMerchantUrl("https://path.pepperdeals.com/redirect?url=intent%3A%2F%2Fx"));
        assertNull(DealLinkUrl.embeddedMerchantUrl("https://path.pepperdeals.com/redirect"));
    }

    @Test
    public void removesAffiliateParametersAndKeepsTheRest() {
        assertEquals("https://www.walmart.com/ip/Socks/2021?color=red", DealLinkUrl.withoutAffiliateParameters(
                "https://www.walmart.com/ip/Socks/2021?veh=aff&wmlspartner=imp_1&color=red&campaign_id=9"));
    }

    @Test
    public void dropsTheQuestionMarkWhenNothingRemains() {
        assertEquals("https://www.example.com/p/1#reviews", DealLinkUrl
            .withoutAffiliateParameters("https://www.example.com/p/1?utm_source=x&UTM_campaign=y&gclid=1#reviews"));
    }

    @Test
    public void removesAmazonTagsOnlyOnAmazonHosts() {
        assertEquals("https://www.amazon.com/dp/B0048F5ATO?th=1", DealLinkUrl.withoutAffiliateParameters(
                "https://www.amazon.com/dp/B0048F5ATO?tag=pepper-20&ascsubtag=abc&linkCode=ll1&th=1"));
        assertEquals("https://www.example.com/blog?tag=deals",
                DealLinkUrl.withoutAffiliateParameters("https://www.example.com/blog?tag=deals"));
    }

    @Test
    public void removesNetworkTrackingParameters() {
        assertEquals("https://www.shop.example/p",
                DealLinkUrl.withoutAffiliateParameters(
                        "https://www.shop.example/p?awc=1&awinmid=2&awinaffid=3&clickref=4&tduid=5&admitad_uid=6"
                                + "&cjevent=7&irclickid=8&ranMID=9&fbclid=10"));
    }

    @Test
    public void leavesAUrlWithoutQueryUntouched() {
        assertEquals("https://www.macys.com/s/events/#magicalweekends",
                DealLinkUrl.withoutAffiliateParameters("https://www.macys.com/s/events/#magicalweekends"));
    }

}
