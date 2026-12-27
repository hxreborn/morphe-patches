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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public final class WishlistSyncTest {

    private static final Wishlist LIST = new Wishlist(3, "LIST000001", "Old name", 0);

    private static final SyncOptions ADD_ONLY = new SyncOptions(15, false);

    private static final SyncOptions REMOVE_DELETED = new SyncOptions(15, true);

    private final FakeServer server = new FakeServer();

    private final RecordingListener listener = new RecordingListener();

    private final FakeReader reader = new FakeReader();

    private Context context;

    private WishlistStore store;

    @Before
    public void openStore() throws JSONException {
        this.context = RuntimeEnvironment.getApplication();
        this.store = new WishlistStore(this.context);
        this.store.selectList(LIST);
    }

    @After
    public void clearStore() {
        assertFalse(WishlistSync.isRunning());
        this.context.getSharedPreferences(WishlistStore.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();
    }

    @Test
    public void importsOnlyProductsThatAreNotTracked() throws JSONException {
        // given
        this.server.tracked.put("A1", 7L);

        // when
        SyncResult result = sync(ADD_ONLY, item("A1"), item("A2"));

        // then
        assertEquals(List.of("A2"), this.server.imported());
        assertEquals(SyncStatus.DONE, result.status);
        assertEquals(1, result.added);
        assertEquals(List.of("A2"), addedAsins());
        assertEquals(Long.valueOf(7), this.server.tracked.get("A1"));
    }

    @Test
    public void importCarriesTheListDomainAndTheDropPercent() throws JSONException {
        sync(ADD_ONLY, item("A1"));

        JSONObject arguments = this.server.arguments("importProducts").get(0);
        assertEquals(3, arguments.getInt("domain"));
        assertEquals(15, arguments.getInt("percent"));
    }

    @Test
    public void itemsWithoutAnAsinAreNotImported() throws JSONException {
        SyncResult result = sync(ADD_ONLY, new WishlistItem("I1", ""), item("A1"));

        assertEquals(List.of("A1"), this.server.imported());
        assertEquals(0, result.unknown);
    }

    @Test
    public void refusedOverviewReadsAndAddsNothing() {
        Map<String, SyncStatus> refusals = Map.of("failed", SyncStatus.KEEPA_FAILED, "busy", SyncStatus.RATE_LIMITED,
                "signedOut", SyncStatus.KEEPA_SIGNED_OUT);
        for (Map.Entry<String, SyncStatus> refusal : refusals.entrySet()) {
            this.server.operations.clear();
            this.server.overviewRefusals.add(refusal.getKey());

            SyncResult result = sync(REMOVE_DELETED, item("A1"));

            assertEquals(refusal.getValue(), result.status);
            assertEquals(List.of("overview"), this.server.operations);
        }
        assertNull(this.reader.listener);
    }

    @Test
    public void refusedOverviewAfterTheReadAddsNothing() {
        this.server.overviewRefusals.addAll(List.of(FakeServer.ANSWER, "busy"));

        SyncResult result = sync(ADD_ONLY, item("A1"));

        assertEquals(SyncStatus.RATE_LIMITED, result.status);
        assertEquals(1, result.left);
        assertEquals(List.of("overview", "overview"), this.server.operations);
    }

    @Test
    public void refusedOverviewBeforeAFurtherBatchKeepsTheEarlierOne() throws JSONException {
        this.server.overviewRefusals.addAll(List.of(FakeServer.ANSWER, FakeServer.ANSWER, "failed"));

        SyncResult result = sync(ADD_ONLY, items(30));

        assertEquals(SyncStatus.KEEPA_FAILED, result.status);
        assertEquals(20, result.added);
        assertEquals(10, result.left);
        assertEquals(20, addedAsins().size());
        assertEquals(1, this.server.arguments("importProducts").size());
    }

    @Test
    public void unreadableOverviewAddsNothing() {
        this.server.overviewRefusals.addAll(List.of(FakeServer.ANSWER, ""));

        SyncResult result = sync(ADD_ONLY, item("A1"));

        assertEquals(SyncStatus.KEEPA_FAILED, result.status);
        assertEquals(List.of("overview", "overview"), this.server.operations);
    }

    @Test
    public void refusedReadDoesNotAskKeepaOrRemoveAnything() throws JSONException {
        // given
        sync(ADD_ONLY, item("A1"));
        this.server.operations.clear();
        SyncStatus[] refusals = { SyncStatus.AMAZON_SIGN_IN, SyncStatus.AMAZON_CAPTCHA, SyncStatus.LIST_EMPTY,
                SyncStatus.LIST_UNREADABLE };

        for (SyncStatus refusal : refusals) {
            // when
            this.reader.next = WishlistRead.refused(refusal);
            SyncResult result = run(REMOVE_DELETED);

            // then
            assertEquals(refusal, result.status);
        }
        assertEquals(List.of("overview", "overview", "overview", "overview"), this.server.operations);
        assertEquals(List.of("A1"), addedAsins());
        assertTrue(this.server.tracked.containsKey("A1"));
    }

    @Test
    public void readWithoutItemsRemovesNothing() throws JSONException {
        // given
        sync(ADD_ONLY, item("A1"));
        this.server.operations.clear();

        // when
        SyncResult result = sync(REMOVE_DELETED);

        // then
        assertEquals(SyncStatus.LIST_EMPTY, result.status);
        assertEquals(List.of("overview"), this.server.operations);
        assertTrue(this.server.tracked.containsKey("A1"));
    }

    @Test
    public void refusedOverviewKeepsAddedProducts() throws JSONException {
        // given
        sync(ADD_ONLY, item("A1"));
        this.server.overviewRefusals.add("failed");

        // when
        sync(REMOVE_DELETED, item("A2"));

        // then
        assertEquals(List.of("A1"), addedAsins());
        assertTrue(this.server.tracked.containsKey("A1"));
    }

    @Test
    public void removesNothingWhenTheOptionIsOff() throws JSONException {
        sync(ADD_ONLY, item("A1"), item("A2"));

        SyncResult result = sync(ADD_ONLY, item("A2"));

        assertEquals(0, result.removed);
        assertTrue(this.server.tracked.containsKey("A1"));
        assertTrue(this.server.arguments("removeProducts").isEmpty());
    }

    @Test
    public void removesOnlyProductsThisSyncAdded() throws JSONException {
        // given
        this.server.tracked.put("OWN", 7L);
        sync(ADD_ONLY, item("A1"), item("A2"), item("OWN"));

        // when
        SyncResult result = sync(REMOVE_DELETED, item("A2"));

        // then
        assertEquals(1, result.removed);
        assertEquals(Set.of("OWN", "A2"), this.server.tracked.keySet());
        assertEquals(List.of("A2"), addedAsins());
    }

    @Test
    public void keepsAProductWhoseTrackingWasCreatedAgain() throws JSONException {
        // given
        sync(ADD_ONLY, item("A1"), item("A2"));
        this.server.tracked.put("A1", 999L);

        // when
        SyncResult result = sync(REMOVE_DELETED, item("A2"));

        // then
        assertEquals(0, result.removed);
        assertTrue(this.server.tracked.containsKey("A1"));
    }

    @Test
    public void priceDropChangedDuringASyncAppliesToTheNextProducts() throws JSONException {
        WishlistSync sync = create(LIST, ADD_ONLY);
        sync.start();

        sync.setDropPercent(30);
        this.reader.listener.onRead(read(item("A1")));

        assertEquals(30, this.server.arguments("importProducts").get(0).getInt("percent"));
    }

    @Test
    public void turningRemovalOffDuringASyncKeepsTheProducts() throws JSONException {
        // given
        sync(ADD_ONLY, item("A1"), item("A2"));
        this.listener.result = null;
        this.reader.next = null;
        WishlistSync sync = create(LIST, REMOVE_DELETED);
        sync.start();

        // when
        sync.setRemoveDeleted(false);
        this.reader.listener.onRead(read(item("A2")));

        // then
        assertEquals(SyncStatus.DONE, this.listener.result.status);
        assertEquals(0, this.listener.result.removed);
        assertTrue(this.server.tracked.containsKey("A1"));
    }

    @Test
    public void remembersAProductAddedToTwoKeepaAccounts() throws JSONException {
        // given
        sync(ADD_ONLY, item("A1"), item("A2"));
        Map<String, Long> firstAccount = new LinkedHashMap<>(this.server.tracked);
        this.server.tracked.clear();
        sync(ADD_ONLY, item("A1"), item("A2"));

        // when
        this.server.tracked.clear();
        this.server.tracked.putAll(firstAccount);
        SyncResult result = sync(REMOVE_DELETED, item("A2"));

        // then
        assertEquals(1, result.removed);
        assertEquals(Set.of("A2"), this.server.tracked.keySet());
    }

    @Test
    public void sharedProductIsKeptAndRemovedOnceItIsNoLongerShared() throws JSONException {
        // given
        sync(ADD_ONLY, item("A1"), item("A2"));
        long createDate = this.server.tracked.put("A1", 0L);

        // when
        SyncResult whileShared = sync(REMOVE_DELETED, item("A2"));
        this.server.tracked.put("A1", createDate);
        SyncResult afterwards = sync(REMOVE_DELETED, item("A2"));

        // then
        assertEquals(0, whileShared.removed);
        assertEquals(1, afterwards.removed);
        assertEquals(Set.of("A2"), this.server.tracked.keySet());
    }

    @Test
    public void keepsProductsAddedFromAnotherList() throws JSONException {
        // given
        sync(ADD_ONLY, item("A1"));
        this.reader.next = read(item("B1"));
        Wishlist other = new Wishlist(3, "LIST000002", "Other", 0);
        this.store.selectList(other);

        // when
        SyncResult result = start(other, REMOVE_DELETED);

        // then
        assertEquals(0, result.removed);
        assertEquals(Set.of("A1", "B1"), this.server.tracked.keySet());
    }

    @Test
    public void keepsAProductWhoseItemIsListedWithoutItsAsin() throws JSONException {
        // given
        sync(ADD_ONLY, new WishlistItem("ITEM1", "A1"));

        // when
        SyncResult result = sync(REMOVE_DELETED, new WishlistItem("ITEM1", ""));

        // then
        assertEquals(0, result.removed);
        assertTrue(this.server.tracked.containsKey("A1"));
    }

    @Test
    public void refusedRemovalKeepsTheProductsForTheNextSync() throws JSONException {
        sync(ADD_ONLY, item("A1"), item("A2"));
        this.server.removeRefusal = "failed";

        SyncResult result = sync(REMOVE_DELETED, item("A2"));

        assertEquals(SyncStatus.KEEPA_FAILED, result.status);
        assertEquals(0, result.removed);
        assertEquals(List.of("A1", "A2"), addedAsins());
    }

    @Test
    public void stopsAtTheTrackingLimitAndCountsWhatIsLeft() throws JSONException {
        this.server.limit = 3;
        this.server.tracked.put("OWN", 7L);

        SyncResult result = sync(ADD_ONLY, items(5));

        assertEquals(SyncStatus.LIMIT_REACHED, result.status);
        assertEquals(2, result.added);
        assertEquals(3, result.left);
        assertEquals(2, this.server.imported().size());
    }

    @Test
    public void theFreeSlotsOfEachOverviewCapTheNextBatch() throws JSONException {
        this.server.limit = 5000;
        this.server.afterImport = () -> this.server.limit = 23;

        SyncResult result = sync(ADD_ONLY, items(30));

        List<JSONObject> imports = this.server.arguments("importProducts");
        assertEquals(2, imports.size());
        assertEquals(3, imports.get(1).getJSONArray("asins").length());
        assertEquals(SyncStatus.LIMIT_REACHED, result.status);
        assertEquals(23, result.added);
        assertEquals(7, result.left);
    }

    @Test
    public void aProductTrackedBetweenTwoBatchesIsNotImported() throws JSONException {
        // given
        this.server.afterImport = () -> this.server.tracked.putIfAbsent("P25", 7L);

        // when
        SyncResult result = sync(ADD_ONLY, items(30));

        // then
        assertEquals(SyncStatus.DONE, result.status);
        assertFalse(this.server.imported().contains("P25"));
        assertFalse(addedAsins().contains("P25"));
        assertEquals(29, result.added);
        assertEquals(0, result.unknown);
        assertEquals(Long.valueOf(7), this.server.tracked.get("P25"));
    }

    @Test
    public void recordsSurviveASyncOnAnotherAccount() throws JSONException {
        // given
        sync(ADD_ONLY, item("A1"));
        Map<String, Long> firstAccount = new LinkedHashMap<>(this.server.tracked);
        this.server.tracked.clear();

        // when
        SyncResult elsewhere = sync(REMOVE_DELETED, item("A2"));

        // then
        assertEquals(0, elsewhere.removed);
        assertEquals(List.of("A1", "A2"), addedAsins());

        this.server.tracked.clear();
        this.server.tracked.putAll(firstAccount);
        SyncResult back = sync(REMOVE_DELETED, item("A3"));
        assertEquals(1, back.removed);
        assertFalse(this.server.tracked.containsKey("A1"));
    }

    @Test
    public void aRedirectedListRemovesNothing() throws JSONException {
        // given
        sync(ADD_ONLY, item("A1"));
        this.server.operations.clear();
        JSONObject other = new JSONObject().put("status", "complete")
            .put("id", "LIST000009")
            .put("name", "Other")
            .put("items", new JSONArray().put(new JSONObject().put("id", "I9").put("asin", "A9")));

        // when
        this.reader.next = WishlistRead.fromJson(other, LIST.id);
        SyncResult result = run(REMOVE_DELETED);

        // then
        assertEquals(SyncStatus.LIST_UNREADABLE, result.status);
        assertEquals(List.of("overview"), this.server.operations);
        assertEquals(Set.of("A1"), this.server.tracked.keySet());
        assertEquals(List.of("A1"), addedAsins());
    }

    @Test
    public void removalMakesRoomUnderTheLimit() throws JSONException {
        this.server.limit = 1;
        sync(ADD_ONLY, item("A1"));

        SyncResult result = sync(REMOVE_DELETED, item("A2"));

        assertEquals(SyncStatus.DONE, result.status);
        assertEquals(1, result.removed);
        assertEquals(1, result.added);
        assertEquals(Set.of("A2"), this.server.tracked.keySet());
    }

    @Test
    public void importsInBatchesOfTwenty() throws JSONException {
        SyncResult result = sync(ADD_ONLY, items(45));

        List<Integer> sizes = new ArrayList<>();
        for (JSONObject arguments : this.server.arguments("importProducts")) {
            sizes.add(arguments.getJSONArray("asins").length());
        }
        assertEquals(List.of(20, 20, 5), sizes);
        assertEquals(45, result.added);
        assertEquals(45, addedAsins().size());
        assertEquals(List.of("0/45", "20/45", "40/45"), this.listener.adding);
    }

    @Test
    public void refusedImportRecordsOnlyWhatTheReplyConfirms() throws JSONException {
        // given
        this.server.importRefusal = "busy";
        this.server.addedBeforeRefusal = 5;
        this.server.confirmsBeforeRefusal = true;

        // when
        SyncResult result = sync(ADD_ONLY, items(30));

        // then
        assertEquals(SyncStatus.RATE_LIMITED, result.status);
        assertEquals(5, result.added);
        assertEquals(25, result.left);
        assertEquals(0, result.unknown);
        assertEquals(List.of("overview", "overview", "importProducts"), this.server.operations);
        assertEquals(5, addedAsins().size());
    }

    @Test
    public void productsTrackedWithoutAConfirmationAreNeverRecordedAsAdded() throws JSONException {
        this.server.importRefusal = "failed";
        this.server.addedBeforeRefusal = 5;

        SyncResult result = sync(ADD_ONLY, items(30));

        assertEquals(SyncStatus.KEEPA_FAILED, result.status);
        assertEquals(0, result.added);
        assertTrue(addedAsins().isEmpty());
    }

    @Test
    public void lateResultIsNotSavedForAnotherList() throws JSONException {
        this.server.holdImports = true;
        this.reader.next = read(items(3));
        WishlistSync sync = create(LIST, ADD_ONLY);
        sync.start();
        sync.stop();
        this.store.selectList(new Wishlist(1, "OTHERLIST1", "Other", 0));

        this.server.release();

        assertEquals(3, this.listener.result.added);
        assertNull(this.store.lastSync());
    }

    @Test
    public void fullReplyReportsTheLimit() {
        this.server.importRefusal = "full";

        SyncResult result = sync(ADD_ONLY, items(3));

        assertEquals(SyncStatus.LIMIT_REACHED, result.status);
        assertEquals(3, result.left);
    }

    @Test
    public void busyReplyKeepsEarlierBatches() throws JSONException {
        this.server.importRefusal = "busy";
        this.server.batchesBeforeRefusal = 1;

        SyncResult result = sync(ADD_ONLY, items(45));

        assertEquals(20, result.added);
        assertEquals(25, result.left);
        assertEquals(20, addedAsins().size());
        assertEquals(2, this.server.arguments("importProducts").size());
    }

    @Test
    public void stopDuringAnImportRecordsTheReplyInFlight() throws JSONException {
        // given
        this.server.holdImports = true;
        this.reader.next = read(items(30));
        WishlistSync sync = create(LIST, ADD_ONLY);
        sync.start();

        // when
        sync.stop();
        assertNull(this.listener.result);
        this.server.release();

        // then
        assertEquals(SyncStatus.STOPPED, this.listener.result.status);
        assertEquals(20, this.listener.result.added);
        assertEquals(10, this.listener.result.left);
        assertEquals(20, addedAsins().size());
        assertEquals(1, this.server.arguments("importProducts").size());
    }

    @Test
    public void stopDuringARemovalRecordsItAndImportsNothing() throws JSONException {
        // given
        sync(ADD_ONLY, item("A1"), item("A2"));
        this.server.operations.clear();
        this.server.held = null;
        this.server.holdRemovals = true;
        this.listener.result = null;
        this.reader.next = read(item("A2"), item("A3"));
        WishlistSync sync = create(LIST, REMOVE_DELETED);
        sync.start();

        // when
        sync.stop();
        assertNull(this.listener.result);
        this.server.release();

        // then
        assertEquals(SyncStatus.STOPPED, this.listener.result.status);
        assertEquals(1, this.listener.result.removed);
        assertEquals(0, this.listener.result.added);
        assertEquals(List.of("A2"), addedAsins());
        assertEquals(List.of("overview", "overview", "removeProducts"), this.server.operations);
    }

    @Test
    public void stopWhileReadingFinishesAtOnceAndIgnoresALateRead() {
        // given
        this.reader.next = null;
        WishlistSync sync = create(LIST, ADD_ONLY);
        sync.start();
        assertTrue(WishlistSync.isRunning());

        // when
        sync.stop();
        this.reader.listener.onProgress(4);
        this.reader.listener.onRead(read(item("A1")));

        // then
        assertEquals(SyncStatus.STOPPED, this.listener.result.status);
        assertTrue(this.reader.stopped);
        assertTrue(this.listener.reading.isEmpty());
        assertEquals(List.of("overview"), this.server.operations);
    }

    @Test
    public void stopBeforeTheFirstOverviewAnswersReadsNothing() {
        // given
        this.server.holdOverviews = true;
        WishlistSync sync = create(LIST, ADD_ONLY);
        sync.start();

        // when
        sync.stop();
        assertTrue(WishlistSync.isRunning());
        this.server.release();

        // then
        assertEquals(SyncStatus.STOPPED, this.listener.result.status);
        assertNull(this.reader.listener);
    }

    @Test
    public void listDeselectedDuringTheReadIsNotSavedAgain() throws JSONException {
        // given
        this.reader.next = null;
        create(LIST, ADD_ONLY).start();
        this.store.deselectList();

        // when
        this.reader.listener.onRead(read(item("A1")));

        // then
        assertEquals(SyncStatus.STOPPED, this.listener.result.status);
        assertNull(this.store.list());
        assertNull(this.store.lastSync());
    }

    @Test
    public void listDeselectedDuringAnImportStopsTheNextBatch() {
        // given
        this.server.holdImports = true;
        this.reader.next = read(items(30));
        create(LIST, ADD_ONLY).start();
        this.store.deselectList();

        // when
        this.server.release();

        // then
        assertEquals(SyncStatus.STOPPED, this.listener.result.status);
        assertEquals(20, this.listener.result.added);
        assertEquals(1, this.server.arguments("importProducts").size());
    }

    @Test
    public void listChosenDuringTheReadStaysChosenAndNothingChanges() throws JSONException {
        // given
        this.store.selectList(LIST);
        this.reader.next = null;
        create(LIST, ADD_ONLY).start();
        this.store.selectList(new Wishlist(3, "LIST000002", "Other", 0));

        // when
        this.reader.listener.onRead(read(item("A1")));

        // then
        assertEquals(SyncStatus.STOPPED, this.listener.result.status);
        assertEquals("LIST000002", this.store.list().id);
        assertEquals(List.of("overview", "overview"), this.server.operations);
        assertNull(this.store.lastSync());
    }

    @Test
    public void secondSyncWithNothingNewImportsNothing() throws JSONException {
        sync(ADD_ONLY, items(3));
        this.server.operations.clear();

        SyncResult result = sync(REMOVE_DELETED, items(3));

        assertEquals(SyncStatus.DONE, result.status);
        assertEquals(0, result.added);
        assertEquals(0, result.removed);
        assertEquals(List.of("overview", "overview"), this.server.operations);
        assertEquals(3, addedAsins().size());
    }

    @Test
    public void countsProductsKeepaDoesNotKnow() throws JSONException {
        this.server.unknown.add("A2");

        SyncResult result = sync(ADD_ONLY, item("A1"), item("A2"), item("A3"));

        assertEquals(SyncStatus.DONE, result.status);
        assertEquals(2, result.added);
        assertEquals(1, result.unknown);
        assertEquals(0, result.left);
    }

    @Test
    public void savesTheListAndTheResult() {
        sync(ADD_ONLY, item("A1"), item("A2"));

        assertEquals("New name", this.store.list().name);
        assertEquals(2, this.store.list().products);
        SyncResult saved = this.store.lastSync();
        assertNotNull(saved);
        assertEquals(2, saved.added);
        assertEquals(SyncStatus.DONE, saved.status);
    }

    private SyncResult sync(SyncOptions options, WishlistItem... items) {
        this.reader.next = read(items);
        return start(LIST, options);
    }

    private SyncResult run(SyncOptions options) {
        return start(LIST, options);
    }

    private SyncResult start(Wishlist list, SyncOptions options) {
        this.listener.result = null;
        this.listener.adding.clear();
        create(list, options).start();
        assertNotNull(this.listener.result);
        return this.listener.result;
    }

    private WishlistSync create(Wishlist list, SyncOptions options) {
        return new WishlistSync(list, options, this.reader, this.server, this.store, this.listener);
    }

    private List<String> addedAsins() throws JSONException {
        List<String> asins = new ArrayList<>();
        for (AddedProduct product : this.store.added()) {
            asins.add(product.asin);
        }
        return asins;
    }

    static WishlistRead read(WishlistItem... items) {
        return new WishlistRead(SyncStatus.DONE, "New name", List.of(items));
    }

    static WishlistItem item(String asin) {
        return new WishlistItem("item-" + asin, asin);
    }

    private static WishlistItem[] items(int count) {
        WishlistItem[] items = new WishlistItem[count];
        for (int index = 0; index < count; index++) {
            items[index] = item("P" + index);
        }
        return items;
    }

    static final class FakeReader implements ListReader {

        WishlistRead next;

        private ReadListener listener;

        private boolean stopped;

        @Override
        public void read(Wishlist list, ReadListener readListener) {
            this.listener = readListener;
            if (this.next != null) {
                readListener.onRead(this.next);
            }
        }

        @Override
        public void stop() {
            this.stopped = true;
        }

    }

    private static final class RecordingListener implements SyncListener {

        private final List<Integer> reading = new ArrayList<>();

        private final List<String> adding = new ArrayList<>();

        private SyncResult result;

        @Override
        public void onReading(int products) {
            this.reading.add(products);
        }

        @Override
        public void onAdding(int added, int total) {
            this.adding.add(added + "/" + total);
        }

        @Override
        public void onFinished(SyncResult finished) {
            assertNull(this.result);
            this.result = finished;
        }

    }

    static final class FakeServer implements KeepaRequests {

        final Map<String, Long> tracked = new LinkedHashMap<>();

        private final Set<String> unknown = new HashSet<>();

        final List<String> operations = new ArrayList<>();

        private final List<JSONObject> requests = new ArrayList<>();

        final Deque<String> overviewRefusals = new ArrayDeque<>();

        private int limit = 200;

        private long clock = 1000;

        private String removeRefusal;

        private String importRefusal;

        private int batchesBeforeRefusal;

        private int addedBeforeRefusal;

        private boolean confirmsBeforeRefusal;

        private static final String ANSWER = "answer";

        boolean holdOverviews;

        private Runnable afterImport;

        private boolean holdImports;

        private boolean holdRemovals;

        private Runnable held;

        @Override
        public void send(String operation, JSONObject arguments, KeepaReply reply) {
            this.operations.add(operation);
            this.requests.add(arguments);
            Runnable answer = () -> {
                try {
                    reply.onReply(answer(operation, arguments));
                } catch (JSONException ex) {
                    throw new AssertionError(ex);
                }
            };
            if ((this.holdImports && operation.equals("importProducts"))
                    || (this.holdRemovals && operation.equals("removeProducts"))
                    || (this.holdOverviews && operation.equals("overview"))) {
                this.held = answer;
            } else {
                answer.run();
            }
        }

        void release() {
            this.held.run();
        }

        private List<JSONObject> arguments(String operation) {
            List<JSONObject> matching = new ArrayList<>();
            for (int index = 0; index < this.operations.size(); index++) {
                if (this.operations.get(index).equals(operation)) {
                    matching.add(this.requests.get(index));
                }
            }
            return matching;
        }

        List<String> imported() throws JSONException {
            List<String> asins = new ArrayList<>();
            for (JSONObject arguments : arguments("importProducts")) {
                JSONArray batch = arguments.getJSONArray("asins");
                for (int index = 0; index < batch.length(); index++) {
                    asins.add(batch.getString(index));
                }
            }
            return asins;
        }

        private JSONObject answer(String operation, JSONObject arguments) throws JSONException {
            switch (operation) {
                case "overview":
                    return overview();
                case "removeProducts":
                    return remove(arguments.getJSONArray("asins"));
                case "importProducts":
                    JSONObject reply = add(arguments.getJSONArray("asins"));
                    if (this.afterImport != null) {
                        this.afterImport.run();
                    }
                    return reply;
                case "suspend":
                    return new JSONObject();
                default:
                    throw new AssertionError(operation);
            }
        }

        private JSONObject overview() throws JSONException {
            String refusal = this.overviewRefusals.poll();
            if (refusal != null && !refusal.equals(ANSWER)) {
                return refusal.isEmpty() ? new JSONObject() : new JSONObject().put("refused", refusal);
            }
            JSONObject dates = new JSONObject();
            for (Map.Entry<String, Long> entry : this.tracked.entrySet()) {
                dates.put(entry.getKey(), entry.getValue().longValue());
            }
            return new JSONObject().put("count", this.tracked.size()).put("limit", this.limit).put("tracked", dates);
        }

        private JSONObject remove(JSONArray asins) throws JSONException {
            if (this.removeRefusal != null) {
                return new JSONObject().put("refused", this.removeRefusal);
            }
            for (int index = 0; index < asins.length(); index++) {
                this.tracked.remove(asins.getString(index));
            }
            return new JSONObject();
        }

        private JSONObject add(JSONArray asins) throws JSONException {
            boolean refuse = this.importRefusal != null && this.batchesBeforeRefusal-- <= 0;
            int accepted = refuse ? this.addedBeforeRefusal : asins.length();
            JSONObject dates = new JSONObject();
            for (int index = 0; index < accepted; index++) {
                String asin = asins.getString(index);
                if (!this.unknown.contains(asin)) {
                    this.tracked.put(asin, ++this.clock);
                    dates.put(asin, this.clock);
                }
            }
            return refuse
                    ? new JSONObject().put("refused", this.importRefusal)
                        .put("tracked", this.confirmsBeforeRefusal ? dates : new JSONObject())
                    : new JSONObject().put("refused", "").put("tracked", dates);
        }

    }

}
