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
package app.hxreborn.extension.pepper.alerts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class AccountAlertRequestTest {

    private static final String DOCUMENT = "mutation subscribeOrUpdateKeywordAlert($input: Input!) { x }";

    private static final String CONFIRMED = "{\"data\":{\"subscribeOrUpdateKeywordAlert\":{\"userKeywordSubscriptionsV2\":"
            + "{\"subscriptions\":[{\"keyword\":\"Switch 2\",\"temperature\":5}]},\"messages\":[]}}}";

    @Test
    public void requestBodyCarriesTheHostDocumentAndCriteria() throws JSONException {
        LocalAlert alert = new LocalAlert("a", "lego", 10, 50, 5);

        JSONObject body = AccountAlertRequest.requestBody(DOCUMENT, alert);

        assertEquals(DOCUMENT, body.getString("query"));
        JSONObject input = body.getJSONObject("variables").getJSONObject("input");
        assertEquals("lego", input.getString("keyword"));
        assertEquals(5, input.getInt("temperature"));
        assertEquals(10, input.getInt("minPrice"));
        assertEquals(50, input.getInt("maxPrice"));
    }

    @Test
    public void requestBodyLeavesOutUnsetFilters() throws JSONException {
        JSONObject input = AccountAlertRequest.requestBody(DOCUMENT, new LocalAlert("a", "lego", null, null, 0))
            .getJSONObject("variables")
            .getJSONObject("input");

        assertFalse(input.has("temperature"));
        assertFalse(input.has("minPrice"));
        assertFalse(input.has("maxPrice"));
    }

    @Test
    public void responseListingTheKeywordConfirmsTheAlert() throws IOException {
        assertTrue(AccountAlertRequest.confirmsKeyword(CONFIRMED, new LocalAlert("a", " switch 2", null, null, 0)));
    }

    @Test
    public void responseWithoutTheKeywordOrWithErrorsIsNotConfirmed() throws IOException {
        LocalAlert alert = new LocalAlert("a", "lego", null, null, 0);

        assertFalse(AccountAlertRequest.confirmsKeyword(CONFIRMED, alert));
        assertFalse(AccountAlertRequest.confirmsKeyword("{\"errors\":[{\"message\":\"no\"}]}", alert));
        assertFalse(AccountAlertRequest.confirmsKeyword("{\"data\":null}", alert));
    }

    @Test(expected = IOException.class)
    public void responseThatIsNotJsonFails() throws IOException {
        AccountAlertRequest.confirmsKeyword("<html>", new LocalAlert("a", "lego", null, null, 0));
    }

}
