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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public final class WishlistReadTest {

    @Test
    public void completeReadCarriesTheNameAndItems() throws JSONException {
        JSONObject json = new JSONObject().put("status", "complete")
            .put("id", "LIST000001")
            .put("name", "Gifts")
            .put("items", new JSONArray().put(new JSONObject().put("id", "I1").put("asin", "A1"))
                .put(new JSONObject().put("id", "I2").put("asin", "")));

        WishlistRead read = WishlistRead.fromJson(json, "LIST000001");

        assertEquals(SyncStatus.DONE, read.status);
        assertEquals("Gifts", read.name);
        assertEquals(2, read.items.size());
        assertEquals("I2", read.items.get(1).id);
        assertEquals("", read.items.get(1).asin);
    }

    @Test
    public void anotherListIsUnreadable() throws JSONException {
        JSONObject json = new JSONObject().put("status", "complete")
            .put("id", "LIST000002")
            .put("name", "Gifts")
            .put("items", new JSONArray());

        WishlistRead read = WishlistRead.fromJson(json, "LIST000001");

        assertEquals(SyncStatus.LIST_UNREADABLE, read.status);
        assertTrue(read.items.isEmpty());
    }

    @Test
    public void everyRefusalMapsToAStatusWithoutItems() throws JSONException {
        String[] statuses = { "signIn", "captcha", "empty", "unreadable", "surprise" };
        SyncStatus[] expected = { SyncStatus.AMAZON_SIGN_IN, SyncStatus.AMAZON_CAPTCHA, SyncStatus.LIST_EMPTY,
                SyncStatus.LIST_UNREADABLE, SyncStatus.LIST_UNREADABLE };

        for (int index = 0; index < statuses.length; index++) {
            WishlistRead read = WishlistRead.fromJson(new JSONObject().put("status", statuses[index]), "LIST000001");

            assertEquals(expected[index], read.status);
            assertTrue(read.items.isEmpty());
        }
    }

    @Test
    public void onlyTheRunningStatusIsRunning() throws JSONException {
        assertTrue(WishlistRead.isRunning(new JSONObject().put("status", "running")));
        assertFalse(WishlistRead.isRunning(new JSONObject().put("status", "complete")));
        assertFalse(WishlistRead.isRunning(new JSONObject()));
    }

    @Test
    public void completeReadWithAMissingFieldIsRejected() throws JSONException {
        JSONObject json = new JSONObject().put("status", "complete")
            .put("id", "LIST000001")
            .put("name", "Gifts")
            .put("items", new JSONArray().put(new JSONObject().put("id", "I1")));

        assertThrows(JSONException.class, () -> WishlistRead.fromJson(json, "LIST000001"));
    }

}
