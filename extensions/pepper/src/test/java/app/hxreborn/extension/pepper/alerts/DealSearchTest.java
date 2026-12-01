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

import java.util.Map;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class DealSearchTest {

    @Test
    public void criteriaSearchNewestNonExpiredDealsForTheKeyword() throws JSONException {
        JSONObject criteria = DealSearch.criteria(new LocalAlert("a", "ps5", null, null, 0));

        assertEquals("ps5", criteria.getString("query"));
        assertEquals("new", criteria.getString("sort_by"));
        assertTrue(criteria.getBoolean("only_non_expired"));
        assertFalse(criteria.has("min_temperature"));
        assertFalse(criteria.has("min_price"));
        assertFalse(criteria.has("max_price"));
    }

    @Test
    public void criteriaCarryTheAlertFilters() throws JSONException {
        JSONObject criteria = DealSearch.criteria(new LocalAlert("a", "ps5", 20, 400, 150));

        assertEquals(150, criteria.getInt("min_temperature"));
        assertEquals(20, criteria.getInt("min_price"));
        assertEquals(400, criteria.getInt("max_price"));
    }

    @Test
    public void queryParametersAreEncodedForTheSignature() {
        Map<String, String> parameters = DealSearch.queryParameters(new LocalAlert("a", "ps5 slim", null, null, 0));

        String query = DealSearch.encodeQuery(parameters);

        assertTrue(query.startsWith("criteria=%7B"));
        assertTrue(query.contains("ps5%20slim"));
        assertTrue(query.contains("&history_item_needed=false"));
        assertTrue(query.endsWith("&limit=20"));
    }

}
