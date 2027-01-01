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
package app.hxreborn.extension.peppedia.premium;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class SubscriptionStatusTest {

    private static final String FREE = "{\"status\":\"free\",\"productId\":null,\"expiresAt\":\"2026-01-01T00:00:00Z\","
            + "\"syncedAt\":null,\"source\":null,\"introEligible\":true}";

    @Test
    public void grantsPremiumWithoutExpiry() throws JSONException {
        JSONObject granted = new JSONObject(
                new String(SubscriptionStatus.grantPremium(bytes(FREE)), StandardCharsets.UTF_8));

        assertEquals("premium", granted.getString("status"));
        assertTrue(granted.isNull("expiresAt"));
        assertTrue(granted.getBoolean("introEligible"));
    }

    @Test
    public void grantsPremiumInLongerResponse() throws JSONException {
        JSONObject subscription = new JSONObject(FREE).put("text", "a".repeat(8 * 1024));

        JSONObject granted = new JSONObject(new String(
                SubscriptionStatus.grantPremium(bytes(subscription.toString())), StandardCharsets.UTF_8));

        assertEquals("premium", granted.getString("status"));
    }

    @Test
    public void keepsOtherResponses() {
        byte[] response = bytes("{\"status\":\"free\",\"compounds\":[]}");

        assertSame(response, SubscriptionStatus.grantPremium(response));
    }

    @Test
    public void keepsLargeResponses() {
        byte[] response = bytes("{\"introEligible\":true,\"status\":\"free\",\"text\":\"" + "a".repeat(16 * 1024) + "\"}");

        assertSame(response, SubscriptionStatus.grantPremium(response));
    }

    @Test
    public void keepsMalformedResponse() {
        byte[] response = bytes("{\"introEligible\":");

        assertSame(response, SubscriptionStatus.grantPremium(response));
    }

    @Test
    public void keepsMissingResponse() {
        assertNull(SubscriptionStatus.grantPremium(null));
    }

    private static byte[] bytes(String body) {
        return body.getBytes(StandardCharsets.UTF_8);
    }

}
