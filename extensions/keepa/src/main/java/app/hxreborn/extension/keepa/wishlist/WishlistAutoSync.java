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

import android.app.ActivityManager;
import android.content.Context;
import android.text.format.DateUtils;

final class WishlistAutoSync implements SyncListener {

    private static final long INTERVAL_MS = 7 * DateUtils.DAY_IN_MILLIS;

    private static final long RETRY_DELAY_MS = DateUtils.DAY_IN_MILLIS;

    private final KeepaRequests keepa;

    private boolean failedInThisProcess;

    WishlistAutoSync(KeepaRequests keepa) {
        this.keepa = keepa;
    }

    void startIfDue(Context context, ListReader reader) {
        if (this.failedInThisProcess || WishlistSync.isRunning() || !SyncOptions.syncsWeekly(context)) {
            return;
        }
        WishlistStore store = new WishlistStore(context);
        Wishlist list = store.list();
        if (list == null || !isDue(store.lastSync(), System.currentTimeMillis())) {
            return;
        }
        SyncOptions addOnly = new SyncOptions(SyncOptions.read(context).dropPercent, false);
        new WishlistSync(list, addOnly, reader, this.keepa, store, this).start();
    }

    @Override
    public void onReading(int products) {
    }

    @Override
    public void onAdding(int added, int total) {
    }

    @Override
    public void onFinished(SyncResult result) {
        this.failedInThisProcess = !result.status.isComplete();
        if (isAppInBackground()) {
            WishlistBridge.suspendKeepa(this.keepa);
        }
    }

    private static boolean isDue(SyncResult last, long now) {
        if (last == null) {
            return true;
        }
        long wait = last.status.isComplete() ? INTERVAL_MS : RETRY_DELAY_MS;
        return now - last.finishedAt >= wait;
    }

    private static boolean isAppInBackground() {
        ActivityManager.RunningAppProcessInfo process = new ActivityManager.RunningAppProcessInfo();
        ActivityManager.getMyMemoryState(process);
        return process.importance != ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND;
    }

}
