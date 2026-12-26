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
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.keepa.PatchSettings;

final class WishlistSync implements ReadListener {

    static final int IMPORT_BATCH_SIZE = 20;

    private static boolean running;

    private static boolean stopping;

    private final ListReader reader;

    private final KeepaRequests keepa;

    private final WishlistStore store;

    private final SyncListener listener;

    private final Map<String, String> pending = new LinkedHashMap<>();

    private final List<AddedProduct> addedBySync = new ArrayList<>();

    private Wishlist list;

    private int addedCount;

    private int removedCount;

    private int unknownCount;

    private int freeSlots;

    private boolean awaitingKeepa;

    private int dropPercent;

    private boolean removeDeleted;

    private boolean stopped;

    private boolean finished;

    WishlistSync(Wishlist list, SyncOptions options, ListReader reader, KeepaRequests keepa, WishlistStore store,
            SyncListener listener) {
        this.list = list;
        this.dropPercent = options.dropPercent;
        this.removeDeleted = options.removeDeleted;
        this.reader = reader;
        this.keepa = keepa;
        this.store = store;
        this.listener = listener;
    }

    void start() {
        running = true;
        withOverview((overview) -> this.reader.read(this.list, this));
    }

    static boolean isRunning() {
        return running;
    }

    static boolean isStopping() {
        return stopping;
    }

    static boolean isSyncing() {
        return running && !stopping;
    }

    void setDropPercent(int percent) {
        this.dropPercent = percent;
    }

    void setRemoveDeleted(boolean enabled) {
        this.removeDeleted = enabled;
    }

    void stop() {
        this.stopped = true;
        stopping = !this.finished;
        this.reader.stop();
        if (!this.awaitingKeepa) {
            finish(SyncStatus.STOPPED);
        }
    }

    @Override
    public void onProgress(int products) {
        if (!this.finished) {
            this.listener.onReading(products);
        }
    }

    @Override
    public void onRead(WishlistRead read) {
        if (this.finished) {
            return;
        }
        if (read.status != SyncStatus.DONE) {
            finish(read.status);
            return;
        }
        if (read.items.isEmpty()) {
            finish(SyncStatus.LIST_EMPTY);
            return;
        }
        this.list = this.list.withContents(read.name, read.items.size());
        for (WishlistItem item : read.items) {
            if (!item.asin.isEmpty()) {
                this.pending.put(item.asin, item.id);
            }
        }
        withOverview((overview) -> changeTrackings(read.items, overview));
    }

    private void changeTrackings(List<WishlistItem> items, JSONObject overview) throws JSONException {
        if (anotherListSelected()) {
            finish(SyncStatus.STOPPED);
            return;
        }
        this.store.selectList(this.list);
        this.addedBySync.addAll(this.store.added());
        applyOverview(overview);
        List<AddedProduct> deleted = this.removeDeleted ? productsMissingFrom(items, overview.getJSONObject("tracked"))
                : new ArrayList<>();
        if (deleted.isEmpty()) {
            addNextBatch();
            return;
        }
        JSONArray asins = new JSONArray();
        for (AddedProduct product : deleted) {
            asins.put(product.asin);
        }
        requestUnlessRefused("removeProducts", new JSONObject().put("asins", asins), (reply) -> {
            this.addedBySync.removeAll(new HashSet<>(deleted));
            this.store.saveAdded(this.addedBySync);
            this.removedCount = deleted.size();
            continueUnlessStopped(this::addRemaining);
        });
    }

    private boolean anotherListSelected() {
        Wishlist selected = this.store.list();
        return selected != null && !selected.id.equals(this.list.id);
    }

    private void applyOverview(JSONObject overview) throws JSONException {
        this.freeSlots = overview.getInt("limit") - overview.getInt("count");
        for (Iterator<String> asins = overview.getJSONObject("tracked").keys(); asins.hasNext();) {
            this.pending.remove(asins.next());
        }
    }

    private void addRemaining() throws JSONException {
        if (this.pending.isEmpty()) {
            finish(SyncStatus.DONE);
            return;
        }
        withOverview((overview) -> {
            applyOverview(overview);
            addNextBatch();
        });
    }

    private List<AddedProduct> productsMissingFrom(List<WishlistItem> items, JSONObject tracked) {
        Set<String> listed = new HashSet<>();
        for (WishlistItem item : items) {
            listed.add(item.asin);
            listed.add(item.id);
        }
        List<AddedProduct> missing = new ArrayList<>();
        for (AddedProduct product : this.addedBySync) {
            if (tracked.optLong(product.asin) == product.createDate && product.listId.equals(this.list.id)
                    && !listed.contains(product.asin) && !listed.contains(product.itemId)) {
                missing.add(product);
            }
        }
        return missing;
    }

    private void addNextBatch() throws JSONException {
        if (this.pending.isEmpty()) {
            finish(SyncStatus.DONE);
            return;
        }
        int size = Math.min(Math.min(IMPORT_BATCH_SIZE, this.pending.size()), this.freeSlots);
        if (size <= 0) {
            finish(SyncStatus.LIMIT_REACHED);
            return;
        }
        this.listener.onAdding(this.addedCount, this.addedCount + this.unknownCount + this.pending.size());
        List<String> batch = new ArrayList<>(this.pending.keySet()).subList(0, size);
        JSONObject arguments = new JSONObject().put("asins", new JSONArray(batch))
            .put("domain", this.list.domain)
            .put("percent", this.dropPercent);
        request("importProducts", arguments, (reply) -> {
            recordAdded(batch, reply.optJSONObject("tracked"));
            String refused = reply.optString("refused");
            if (!refused.isEmpty()) {
                finish(statusOf(refused));
                return;
            }
            for (String asin : batch) {
                if (this.pending.remove(asin) != null) {
                    this.unknownCount++;
                }
            }
            continueUnlessStopped(this::addRemaining);
        });
    }

    private void recordAdded(List<String> batch, JSONObject tracked) throws JSONException {
        if (tracked == null) {
            return;
        }
        for (Iterator<String> asins = tracked.keys(); asins.hasNext();) {
            String asin = asins.next();
            if (batch.contains(asin) && this.pending.containsKey(asin)) {
                this.addedBySync
                    .add(new AddedProduct(asin, tracked.getLong(asin), this.list.id, this.pending.remove(asin)));
                this.addedCount++;
            }
        }
        this.store.saveAdded(this.addedBySync);
    }

    private void withOverview(KeepaReply step) {
        requestUnlessRefused("overview", new JSONObject(),
                (overview) -> continueUnlessStopped(() -> step.onReply(overview)));
    }

    private void requestUnlessRefused(String operation, JSONObject arguments, KeepaReply reply) {
        request(operation, arguments, (answer) -> {
            String refused = answer.optString("refused");
            if (refused.isEmpty()) {
                reply.onReply(answer);
            } else {
                finish(statusOf(refused));
            }
        });
    }

    private void request(String operation, JSONObject arguments, KeepaReply reply) {
        this.awaitingKeepa = true;
        this.keepa.send(operation, arguments, (answer) -> {
            this.awaitingKeepa = false;
            try {
                reply.onReply(answer);
            } catch (JSONException ex) {
                Log.w(PatchSettings.LOG_TAG, "Wishlist sync could not read the reply to " + operation);
                finish(SyncStatus.KEEPA_FAILED);
            }
        });
    }

    private void continueUnlessStopped(SyncStep step) throws JSONException {
        if (this.stopped) {
            finish(SyncStatus.STOPPED);
        } else {
            step.run();
        }
    }

    private static SyncStatus statusOf(String refused) {
        switch (refused) {
            case "full":
                return SyncStatus.LIMIT_REACHED;
            case "busy":
                return SyncStatus.RATE_LIMITED;
            case "signedOut":
                return SyncStatus.KEEPA_SIGNED_OUT;
            default:
                return SyncStatus.KEEPA_FAILED;
        }
    }

    private void finish(SyncStatus status) {
        if (this.finished) {
            return;
        }
        this.finished = true;
        running = false;
        stopping = false;
        SyncResult result = new SyncResult(status, System.currentTimeMillis(), this.addedCount, this.removedCount,
                this.pending.size(), this.unknownCount);
        try {
            if (!anotherListSelected()) {
                this.store.saveLastSync(result);
            }
        } catch (JSONException ex) {
            Log.w(PatchSettings.LOG_TAG, "Wishlist sync result could not be saved", ex);
        }
        this.listener.onFinished(result);
    }

}
