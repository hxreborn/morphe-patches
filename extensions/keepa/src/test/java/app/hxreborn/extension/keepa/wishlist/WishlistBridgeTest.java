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

import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.content.Intent;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public final class WishlistBridgeTest {

    private static final String ADDRESS = "https://www.amazon.de/hz/wishlist/ls/LIST000001";

    private Context context;

    private WishlistStore store;

    @Before
    public void openStore() {
        this.context = RuntimeEnvironment.getApplication();
        this.store = new WishlistStore(this.context);
    }

    @After
    public void disconnect() {
        WishlistBridge.connect(null);
        this.context.getSharedPreferences(WishlistStore.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();
    }

    @Test
    public void selectingAListSavesItAndOpensTheScreen() throws JSONException {
        WishlistBridge.select(this.context, found(ADDRESS, "LIST000001"));

        Wishlist list = this.store.list();
        assertEquals(3, list.domain);
        assertEquals("LIST000001", list.id);
        assertEquals("Gifts", list.name);
        Intent started = Shadows.shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
        assertEquals(WishlistActivity.class.getName(), started.getComponent().getClassName());
    }

    @Test
    public void selectingTheSameListKeepsItsProductCount() throws JSONException {
        this.store.selectList(new Wishlist(3, "LIST000001", "Gifts", 12));

        WishlistBridge.select(this.context, found(ADDRESS, "LIST000001"));

        assertEquals(12, this.store.list().products);
    }

    @Test
    public void selectingAnotherListForgetsTheLastSync() throws JSONException {
        this.store.selectList(new Wishlist(3, "LIST000002", "Other", 12));
        this.store.saveLastSync(new SyncResult(SyncStatus.DONE, 1, 1, 0, 0, 0));

        WishlistBridge.select(this.context, found(ADDRESS, "LIST000001"));

        assertNull(this.store.lastSync());
        assertEquals(0, this.store.list().products);
    }

    @Test
    public void selectionWithoutAListIdIsRejected() throws JSONException {
        assertRejected(found(ADDRESS, ""));
        assertRejected("{}");
    }

    @Test
    public void selectionOnAForeignHostIsRejected() throws JSONException {
        assertRejected(found("https://www.amazon.com.evil.example/hz/wishlist/ls/LIST000001", "LIST000001"));
    }

    @Test
    public void eachAnswerReachesItsOwnRequestOnce() throws JSONException {
        // given
        List<JSONObject> sent = new ArrayList<>();
        WishlistBridge.connect((json) -> sent.add(parse(json)));
        List<String> answers = new ArrayList<>();
        WishlistBridge.send("overview", new JSONObject(), (reply) -> answers.add("first " + reply.getString("v")));
        WishlistBridge.send("removeProducts", new JSONObject().put("x", 1),
                (reply) -> answers.add("second " + reply.getString("v")));
        String first = sent.get(0).getString("id");
        String second = sent.get(1).getString("id");

        // when
        WishlistBridge.answer(second, "{\"v\":\"b\"}");
        WishlistBridge.answer(first, "{\"v\":\"a\"}");
        WishlistBridge.answer(first, "{\"v\":\"again\"}");

        // then
        assertEquals(List.of("second b", "first a"), answers);
        assertEquals("removeProducts", sent.get(1).getString("operation"));
        assertEquals(1, sent.get(1).getInt("x"));
    }

    @Test
    public void requestWithoutAConnectionIsRefused() {
        List<String> refusals = new ArrayList<>();
        WishlistBridge.connect(null);

        WishlistBridge.send("overview", new JSONObject(), (reply) -> refusals.add(reply.getString("refused")));

        assertEquals(List.of("failed"), refusals);
    }

    private void assertRejected(String json) throws JSONException {
        ShadowToast.reset();

        WishlistBridge.select(this.context, json);

        assertEquals("Open one of your lists first", ShadowToast.getTextOfLatestToast());
        assertNull(this.store.list());
        assertNull(Shadows.shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity());
    }

    private static String found(String address, String id) throws JSONException {
        return new JSONObject().put("address", address).put("id", id).put("name", "Gifts").toString();
    }

    private static JSONObject parse(String json) {
        try {
            return new JSONObject(json);
        } catch (JSONException ex) {
            throw new AssertionError(ex);
        }
    }

}
