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

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.view.View;
import android.widget.EditText;
import org.json.JSONException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

import app.hxreborn.extension.keepa.theme.KeepaViews;
import hx.testing.ViewTexts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public final class WishlistLinkDialogTest implements ListReader {

    private static final String LINK = "https://www.amazon.de/hz/wishlist/ls/LIST000001";

    private static final String UNREADABLE = "This list cannot be read. "
            + "If it is private, sign in to Amazon in Browse and choose it there";

    private final List<String> addresses = new ArrayList<>();

    private WishlistStore store;

    private ReadListener listener;

    private boolean stopped;

    private int chosenCount;

    private AlertDialog dialog;

    @Before
    public void openDialog() {
        Activity activity = Robolectric.setupActivity(Activity.class);
        this.store = new WishlistStore(activity);
        new WishlistLinkDialog(activity, new KeepaViews(activity), this.store, this, () -> this.chosenCount++).show();
        this.dialog = (AlertDialog) ShadowDialog.getLatestDialog();
    }

    @After
    public void clearPreferences() {
        this.dialog.getContext()
            .getSharedPreferences(WishlistStore.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Override
    public void read(Wishlist list, ReadListener readListener) {
        this.addresses.add(list.readAddress());
        this.listener = readListener;
    }

    @Override
    public void stop() {
        this.stopped = true;
    }

    @Test
    public void aReadableListIsChosenWithItsNameAndCount() {
        submit("My list " + LINK + "?ref_=wl_share");
        this.listener.onProgress(1);
        assertTrue(texts().contains("Reading the list, products: 1"));
        assertNull(this.store.list());

        this.listener.onRead(new WishlistRead(SyncStatus.DONE, "Gifts", List.of(new WishlistItem("I1", "B000000001"))));

        assertEquals(List.of(LINK + "?filter=unpurchased&sort=date-added"), this.addresses);
        Wishlist list = this.store.list();
        assertEquals("Gifts", list.name);
        assertEquals(3, list.domain);
        assertEquals(1, list.products);
        assertEquals(1, this.chosenCount);
        assertFalse(this.dialog.isShowing());
    }

    @Test
    public void anUnreadableListKeepsTheChosenListAndItsLastSync() throws JSONException {
        // given
        this.store.selectList(new Wishlist(1, "LIST000002", "Current", 4));
        this.store.saveLastSync(new SyncResult(SyncStatus.DONE, 1, 4, 0, 0, 0));
        submit(LINK);

        for (SyncStatus status : List.of(SyncStatus.LIST_EMPTY, SyncStatus.AMAZON_SIGN_IN)) {
            // when
            this.listener.onRead(WishlistRead.refused(status));

            // then
            assertTrue(texts().contains(UNREADABLE));
            assertEquals("LIST000002", this.store.list().id);
            assertEquals(4, this.store.lastSync().added);
            assertEquals(0, this.chosenCount);
            assertTrue(this.dialog.isShowing());
        }
    }

    @Test
    public void aRefusedLinkIsNeverRead() {
        submit("https://www.amazon.com.example.org/hz/wishlist/ls/LIST000001");
        assertTrue(texts().contains("This is not a wishlist link from an Amazon site that Keepa supports"));

        submit("https://amzn.to/3AbCdEf");
        assertTrue(texts()
            .contains("Short links do not work here. Open the link in a browser and paste the full address"));

        assertTrue(this.addresses.isEmpty());
        assertNull(this.store.list());
    }

    @Test
    public void theLinkCanBeCorrectedAfterARefusal() {
        submit(LINK);
        assertFalse(useButton().isEnabled());

        this.listener.onRead(WishlistRead.refused(SyncStatus.AMAZON_CAPTCHA));

        assertTrue(texts().contains("Amazon shows a captcha. Nothing changed"));
        assertTrue(useButton().isEnabled());
        submit(LINK);
        assertEquals(2, this.addresses.size());
    }

    @Test
    public void cancellingStopsTheRead() {
        submit(LINK);

        this.dialog.cancel();
        ShadowLooper.idleMainLooper();

        assertTrue(this.stopped);
        assertNull(this.store.list());
    }

    private void submit(String link) {
        ((EditText) this.dialog.getCurrentFocus()).setText(link);
        useButton().performClick();
    }

    private View useButton() {
        return this.dialog.getButton(AlertDialog.BUTTON_POSITIVE);
    }

    private List<String> texts() {
        return ViewTexts.latestDialogTexts();
    }

}
