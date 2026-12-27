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

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import hx.testing.ViewTexts;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowToast;

import app.hxreborn.extension.keepa.PatchSettings;
import app.hxreborn.extension.keepa.theme.StockWindowColor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30, shadows = StockWindowColor.class)
public final class WishlistActivityTest {

    private Context context;

    private WishlistStore store;

    @Before
    public void openStore() {
        WishlistBridge.connect((json) -> {
        });
        this.context = RuntimeEnvironment.getApplication();
        this.store = new WishlistStore(this.context);
    }

    @After
    public void clearPreferences() {
        WishlistBridge.connect(null);
        this.context.getSharedPreferences(WishlistStore.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();
        PatchSettings.resetToDefaults(this.context);
    }

    @Test
    public void asksForAListWhenNoneIsChosen() {
        List<String> texts = ViewTexts.texts(activity());

        assertTrue(texts.containsAll(List.of("No list chosen", "Choose list", "Alert at price drop", "10%",
                "Remove deleted products", "Also bought ones. Only products added by this sync")));
        assertFalse(texts.contains("Last sync"));
    }

    @Test
    public void eachCardHasASectionHeader() {
        List<String> texts = ViewTexts.texts(activity());

        assertEquals(texts.indexOf("No list chosen") - 1, texts.indexOf("List"));
        assertEquals(texts.indexOf("Alert at price drop") - 1, texts.indexOf("Products"));
    }

    @Test
    public void choosingAListOpensTheAmazonListsInBrowse() throws JSONException {
        List<JSONObject> sent = new ArrayList<>();
        WishlistBridge.connect((json) -> {
            try {
                sent.add(new JSONObject(json));
            } catch (JSONException ex) {
                throw new AssertionError(ex);
            }
        });
        WishlistActivity activity = activity();

        click(activity, "Choose list");

        assertEquals("openBrowse", sent.get(0).getString("operation"));
        assertEquals("/hz/wishlist/ls", sent.get(0).getString("path"));
        assertEquals(0, sent.get(0).getInt("domain"));
        assertTrue(activity.isFinishing());
        assertEquals(Activity.RESULT_OK, Shadows.shadowOf(activity).getResultCode());
    }

    @Test
    public void syncingWhileAnotherSyncIsStoppingOnlyShowsAMessage() throws JSONException {
        // given
        Wishlist list = new Wishlist(1, "LIST000001", "Gifts", 0);
        this.store.selectList(list);
        List<KeepaReply> held = new ArrayList<>();
        WishlistSync stopping = new WishlistSync(list, new SyncOptions(10, false), new IdleReader(),
                (operation, arguments, reply) -> held.add(reply), this.store, new IgnoringListener());
        stopping.start();
        stopping.stop();
        WishlistActivity activity = activity();

        // when
        click(activity, "Sync now");

        // then
        assertEquals("The last sync is still stopping", ShadowToast.getTextOfLatestToast());
        assertFalse(ViewTexts.texts(activity).contains("Stop"));
        assertEquals(1, held.size());
        held.get(0).onReply(new JSONObject());
        assertFalse(WishlistSync.isRunning());
    }

    @Test
    public void aListLinkCanBePastedUntilASyncRuns() throws JSONException {
        assertTrue(ViewTexts.texts(activity()).contains("Use a list link"));
        this.store.selectList(new Wishlist(1, "LIST000001", "Gifts", 0));
        WishlistActivity activity = activity();
        assertTrue(ViewTexts.texts(activity).contains("Use a list link"));
        List<String> requests = new ArrayList<>();
        WishlistBridge.connect(requests::add);

        click(activity, "Sync now");

        assertFalse(ViewTexts.texts(activity).contains("Use a list link"));
        click(activity, "Stop");
        WishlistBridge.answer(new JSONObject(requests.get(0)).getString("id"), "{}");
        assertFalse(WishlistSync.isRunning());
    }

    @Test
    public void aSyncGoesOnWhenTheScreenIsRecreated() throws JSONException {
        // given
        this.store.selectList(new Wishlist(1, "LIST000001", "Gifts", 0));
        List<String> requests = new ArrayList<>();
        WishlistBridge.connect(requests::add);
        ActivityController<WishlistActivity> controller = Robolectric.buildActivity(WishlistActivity.class).setup();
        click(controller.get(), "Sync now");

        // when
        controller.recreate();

        // then
        assertTrue(WishlistSync.isSyncing());
        assertTrue(ViewTexts.texts(controller.get()).containsAll(List.of("Syncing", "Stop")));
        assertEquals(1, requests.size());
        WishlistBridge.answer(new JSONObject(requests.get(0)).getString("id"), "{\"refused\":\"busy\"}");
        assertTrue(ViewTexts.texts(controller.get())
            .containsAll(List.of("Sync now", "Keepa asks to wait. Try again later")));
    }

    @Test
    public void theScreenGoesBackToKeepaWhenAndroidRestoresItFirst() {
        WishlistBridge.connect(null);

        WishlistActivity restored = Robolectric.buildActivity(WishlistActivity.class).create().get();

        assertTrue(restored.isFinishing());
        assertEquals(Activity.RESULT_OK, Shadows.shadowOf(restored).getResultCode());
    }

    @Test
    public void closingTheScreenClosesTheLinkDialog() {
        ActivityController<WishlistActivity> controller = Robolectric.buildActivity(WishlistActivity.class).setup();
        click(controller.get(), "Use a list link");
        assertTrue(ShadowDialog.getLatestDialog().isShowing());

        controller.pause().stop().destroy();

        assertFalse(ShadowDialog.getLatestDialog().isShowing());
    }

    @Test
    public void leavingTheScreenSuspendsKeepa() {
        List<String> operations = connectRecordingOperations();

        Robolectric.buildActivity(WishlistActivity.class).setup().pause().stop();

        assertEquals(List.of("suspend"), operations);
    }

    @Test
    public void finishingASyncAfterLeavingSuspendsKeepaAgain() {
        List<String> operations = connectRecordingOperations();
        ActivityController<WishlistActivity> controller = Robolectric.buildActivity(WishlistActivity.class).setup();
        controller.pause().stop();

        controller.get().onFinished(new SyncResult(SyncStatus.DONE, 0, 0, 0, 0, 0));

        assertEquals(List.of("suspend", "suspend"), operations);
    }

    @Test
    public void closingTheScreenDoesNotSuspendKeepa() {
        List<String> operations = connectRecordingOperations();
        ActivityController<WishlistActivity> controller = Robolectric.buildActivity(WishlistActivity.class).setup();

        controller.get().finish();
        controller.pause().stop();

        assertTrue(operations.isEmpty());
    }

    private static List<String> connectRecordingOperations() {
        List<String> operations = new ArrayList<>();
        WishlistBridge.connect((json) -> {
            try {
                operations.add(new JSONObject(json).getString("operation"));
            } catch (JSONException ex) {
                throw new AssertionError(ex);
            }
        });
        return operations;
    }

    @Test
    public void showsTheListAndItsLastSync() throws JSONException {
        this.store.selectList(new Wishlist(2, "LIST000001", "Gifts", 12));
        this.store.saveLastSync(new SyncResult(SyncStatus.DONE, System.currentTimeMillis(), 3, 1, 0, 2));

        List<String> texts = ViewTexts.texts(activity());

        assertTrue(texts.containsAll(List.of("Gifts", "amazon.co.uk, products: 12", "Change", "Sync now", "Last sync",
                "3 added, 1 removed, 2 not on Keepa")));
        assertFalse(texts.contains("Open"));
    }

    @Test
    public void showsATextForEveryStatus() throws JSONException {
        Map<SyncStatus, String> expected = Map.of(SyncStatus.DONE, "No changes", SyncStatus.LIMIT_REACHED,
                "Keepa tracking limit reached", SyncStatus.RATE_LIMITED, "Keepa asks to wait. Try again later",
                SyncStatus.AMAZON_SIGN_IN, "Amazon asks you to sign in. Nothing changed", SyncStatus.AMAZON_CAPTCHA,
                "Amazon shows a captcha. Nothing changed", SyncStatus.LIST_EMPTY,
                "The list is empty or private. Nothing changed", SyncStatus.LIST_UNREADABLE,
                "Amazon did not show the full list. Nothing changed", SyncStatus.KEEPA_SIGNED_OUT,
                "Sign in to Keepa first", SyncStatus.KEEPA_FAILED, "Keepa did not answer. Try again",
                SyncStatus.STOPPED, "Stopped");
        this.store.selectList(new Wishlist(1, "LIST000001", "Gifts", 0));

        for (SyncStatus status : SyncStatus.values()) {
            this.store.saveLastSync(new SyncResult(status, 1, 0, 0, 0, 0));

            List<String> texts = ViewTexts.texts(activity());

            assertTrue(status.name(), texts.contains(expected.get(status)));
            assertEquals(status.name(), status.opensAmazon(), texts.contains("Open"));
        }
    }

    @Test
    public void showsWhatWasDoneAndWhatIsLeftBeforeTheReason() throws JSONException {
        this.store.selectList(new Wishlist(1, "LIST000001", "Gifts", 0));
        this.store.saveLastSync(new SyncResult(SyncStatus.LIMIT_REACHED, 1, 8, 0, 7, 0));

        assertTrue(ViewTexts.texts(activity()).contains("8 added, 7 left. Keepa tracking limit reached"));
    }

    @Test
    public void savesTheChosenPriceDrop() {
        WishlistActivity activity = activity();
        click(activity, "Alert at price drop");
        AlertDialog dialog = (AlertDialog) ShadowDialog.getLatestDialog();

        Shadows.shadowOf(dialog.getListView()).performItemClick(3);

        assertEquals(20, SyncOptions.read(this.context).dropPercent);
        assertTrue(ViewTexts.texts(activity).contains("20%"));
        click(activity, "Alert at price drop");
        AlertDialog reopened = (AlertDialog) ShadowDialog.getLatestDialog();
        assertEquals(3, reopened.getListView().getCheckedItemPosition());
    }

    @Test
    public void priceDropChosenAfterTheSyncEndsIsShown() {
        WishlistActivity activity = activity();
        click(activity, "Alert at price drop");
        AlertDialog dialog = (AlertDialog) ShadowDialog.getLatestDialog();
        activity.onFinished(new SyncResult(SyncStatus.DONE, 1, 0, 0, 0, 0));

        Shadows.shadowOf(dialog.getListView()).performItemClick(3);

        assertTrue(ViewTexts.texts(activity).contains("20%"));
    }

    @Test
    public void savesTheRemoveDeletedOption() {
        WishlistActivity activity = activity();
        assertFalse(SyncOptions.read(this.context).removeDeleted);

        click(activity, "Remove deleted products");

        assertTrue(SyncOptions.read(this.context).removeDeleted);
    }

    @Test
    public void weeklySwitchAppearsWithAListAndStartsOff() throws JSONException {
        assertFalse(ViewTexts.texts(activity()).contains("Sync every week"));
        this.store.selectList(new Wishlist(1, "LIST000001", "Gifts", 0));
        WishlistActivity activity = activity();
        assertTrue(ViewTexts.texts(activity)
            .containsAll(List.of("Sync every week", "When Keepa opens and the last sync is over a week old")));
        assertFalse(SyncOptions.syncsWeekly(this.context));

        click(activity, "Sync every week");

        assertTrue(SyncOptions.syncsWeekly(this.context));
    }

    @Test
    public void screenOpenedDuringAnAutomaticSyncShowsItAndThenItsResult() throws JSONException {
        // given
        Wishlist list = new Wishlist(1, "LIST000001", "Gifts", 0);
        this.store.selectList(list);
        SyncOptions.saveSyncWeekly(this.context, true);
        List<KeepaReply> held = new ArrayList<>();
        new WishlistAutoSync((operation, arguments, reply) -> held.add(reply)).startIfDue(this.context,
                new IdleReader());

        // when
        WishlistActivity activity = activity();
        click(activity, "Sync now");

        // then
        assertEquals("A sync is running", ShadowToast.getTextOfLatestToast());
        assertTrue(ViewTexts.texts(activity).containsAll(List.of("Syncing", "A sync is running", "Sync every week")));
        assertFalse(ViewTexts.texts(activity).contains("Use a list link"));
        held.get(0).onReply(new JSONObject().put("refused", "failed"));
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1));
        assertTrue(ViewTexts.texts(activity)
            .containsAll(List.of("Last sync", "Keepa did not answer. Try again", "Use a list link")));
        assertFalse(ViewTexts.texts(activity).contains("Syncing"));
    }

    private static final class IdleReader implements ListReader {

        @Override
        public void read(Wishlist list, ReadListener listener) {
        }

        @Override
        public void stop() {
        }

    }

    private static final class IgnoringListener implements SyncListener {

        @Override
        public void onReading(int products) {
        }

        @Override
        public void onAdding(int added, int total) {
        }

        @Override
        public void onFinished(SyncResult result) {
        }

    }

    private static void click(Activity activity, String text) {
        View view = find(activity.findViewById(android.R.id.content), text);
        while (!view.hasOnClickListeners()) {
            view = (View) view.getParent();
        }
        view.performClick();
    }

    private static View find(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                View found = find(group.getChildAt(index), text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @SuppressWarnings("resource")
    private static WishlistActivity activity() {
        return Robolectric.buildActivity(WishlistActivity.class).setup().get();
    }

}
