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
package app.hxreborn.extension.pepper.alerts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.json.JSONException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class DealResponseTest {

    private static final String BODY = "{\"data\":[{\"thread_id\":101,\"title\":\"Console bundle\","
            + "\"shareable_link\":\"https://www.example.com/deals/console-101\",\"price_display\":\"199 EUR\"},"
            + "{\"thread_id\":102,\"title\":\"No link\"},"
            + "{\"title\":\"No id\",\"shareable_link\":\"https://www.example.com/deals/x\"}],"
            + "\"additional_data\":{}}";

    @Test
    public void parsesThreadsThatHaveAnIdAndALink() throws JSONException {
        List<Deal> deals = DealResponse.parse(BODY);

        assertEquals(1, deals.size());
        assertEquals("101", deals.get(0).getId());
        assertEquals("Console bundle", deals.get(0).getTitle());
        assertEquals("https://www.example.com/deals/console-101", deals.get(0).getLink());
        assertEquals("199 EUR", deals.get(0).getPrice());
    }

    @Test
    public void prefersTheDealPageOverTheShareRedirect() throws JSONException {
        List<Deal> deals = DealResponse.parse("{\"data\":[{\"thread_id\":103,\"title\":\"Headphones\","
                + "\"deal_uri\":\"https://www.example.com/deals/headphones-103\","
                + "\"shareable_link\":\"https://www.example.com/share-deal-from-app/103\"}]}");

        assertEquals("https://www.example.com/deals/headphones-103", deals.get(0).getLink());
    }

    @Test
    public void emptyDataYieldsNoDeals() throws JSONException {
        assertTrue(DealResponse.parse("{\"data\":[]}").isEmpty());
    }

    @Test(expected = JSONException.class)
    public void bodyWithoutDataIsRejected() throws JSONException {
        DealResponse.parse("{\"errors\":[]}");
    }

}
