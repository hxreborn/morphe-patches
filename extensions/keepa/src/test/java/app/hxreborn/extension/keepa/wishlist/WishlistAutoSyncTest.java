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

import java.util.List;
import java.util.concurrent.TimeUnit;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Process;
import org.json.JSONException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.keepa.PatchSettings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public final class WishlistAutoSyncTest {

    private static final Wishlist LIST = new Wishlist(3, "LIST000001", "Gifts", 1);

    private final WishlistSyncTest.FakeServer server = new WishlistSyncTest.FakeServer();

    private final WishlistAutoSync autoSync = new WishlistAutoSync(this.server);

    private Context context;

    private WishlistStore store;

    @Before
    public void chooseAListAndSwitchOn() throws JSONException {
        this.context = RuntimeEnvironment.getApplication();
        this.store = new WishlistStore(this.context);
        this.store.selectList(LIST);
        SyncOptions.saveSyncWeekly(this.context, true);
    }

    @After
    public void clearPreferences() {
        this.context.getSharedPreferences(WishlistStore.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();
        PatchSettings.resetToDefaults(this.context);
    }

    @Test
    public void addsButNeverRemovesWhileRemovalIsOn() throws JSONException {
        // given
        SyncOptions.saveRemoveDeleted(this.context, true);
        this.server.tracked.put("A1", 7L);
        this.store.saveAdded(List.of(new AddedProduct("A1", 7, LIST.id, "item-A1")));

        // when
        start("A2");

        // then
        assertEquals(List.of("overview", "overview", "importProducts"), this.server.operations);
        assertEquals(List.of("A2"), this.server.imported());
        assertEquals(Long.valueOf(7), this.server.tracked.get("A1"));
        assertEquals(0, this.store.lastSync().removed);
        assertEquals(2, this.store.added().size());
    }

    @Test
    public void startsNothingWithTheSwitchOff() {
        SyncOptions.saveSyncWeekly(this.context, false);

        start("A2");

        assertEquals(List.of(), this.server.operations);
        assertNull(this.store.lastSync());
    }

    @Test
    public void startsNothingWithoutAList() {
        this.context.getSharedPreferences(WishlistStore.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();

        start("A2");

        assertEquals(List.of(), this.server.operations);
    }

    @Test
    public void waitsAWeekAfterACompleteRun() throws JSONException {
        for (SyncStatus status : List.of(SyncStatus.DONE, SyncStatus.LIMIT_REACHED, SyncStatus.LIST_EMPTY)) {
            saveLastSync(status, TimeUnit.DAYS.toMillis(6));
            start("A2");
            assertEquals(status.name(), List.of(), this.server.operations);
        }
        saveLastSync(SyncStatus.DONE, TimeUnit.DAYS.toMillis(8));

        start("A2");

        assertEquals(List.of("A2"), this.server.imported());
    }

    @Test
    public void retriesAFailedRunAfterADay() throws JSONException {
        saveLastSync(SyncStatus.KEEPA_FAILED, TimeUnit.HOURS.toMillis(23));
        start("A2");
        assertEquals(List.of(), this.server.operations);
        saveLastSync(SyncStatus.KEEPA_FAILED, TimeUnit.HOURS.toMillis(25));

        start("A2");

        assertEquals(List.of("A2"), this.server.imported());
    }

    @Test
    public void neverRetriesItsOwnFailedRunInTheSameProcess() throws JSONException {
        // given
        this.server.overviewRefusals.add("busy");
        start("A2");
        assertEquals(SyncStatus.RATE_LIMITED, this.store.lastSync().status);
        this.server.operations.clear();
        saveLastSync(SyncStatus.RATE_LIMITED, TimeUnit.DAYS.toMillis(8));

        // when
        start("A2");

        // then
        assertEquals(List.of(), this.server.operations);
    }

    @Test
    public void startsNothingWhileASyncRuns() {
        // given
        this.server.holdOverviews = true;
        this.server.overviewRefusals.add("failed");
        start("A2");

        // when
        start("A2");

        // then
        assertEquals(List.of("overview"), this.server.operations);
        this.server.release();
    }

    @Test
    public void doesNotSuspendKeepaWhenItFinishesInFront() {
        start("A2");

        assertEquals(List.of("overview", "overview", "importProducts"), this.server.operations);
    }

    @Test
    public void suspendsKeepaWhenItFinishesInTheBackground() {
        ActivityManager.RunningAppProcessInfo process = new ActivityManager.RunningAppProcessInfo();
        process.pid = Process.myPid();
        process.importance = ActivityManager.RunningAppProcessInfo.IMPORTANCE_CACHED;
        Shadows.shadowOf((ActivityManager) this.context.getSystemService(Context.ACTIVITY_SERVICE))
            .setProcesses(List.of(process));

        start("A2");

        assertEquals(List.of("overview", "overview", "importProducts", "suspend"), this.server.operations);
    }

    private void start(String asin) {
        WishlistSyncTest.FakeReader reader = new WishlistSyncTest.FakeReader();
        reader.next = WishlistSyncTest.read(WishlistSyncTest.item(asin));
        this.autoSync.startIfDue(this.context, reader);
    }

    private void saveLastSync(SyncStatus status, long age) throws JSONException {
        this.store.saveLastSync(new SyncResult(status, System.currentTimeMillis() - age, 0, 0, 0, 0));
    }

}
