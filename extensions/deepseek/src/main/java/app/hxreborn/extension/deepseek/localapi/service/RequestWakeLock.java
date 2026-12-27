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
package app.hxreborn.extension.deepseek.localapi.service;

import android.content.Context;
import android.os.PowerManager;

final class RequestWakeLock implements RequestLock {

    private static final String TAG = "hxDeepSeek:localApiRequest";

    private static final long TIMEOUT_MS = 12 * 60 * 1000L;

    private final PowerManager.WakeLock lock;

    private RequestWakeLock(PowerManager.WakeLock lock) {
        this.lock = lock;
    }

    static RequestWakeLock acquire(Context context) {
        PowerManager power = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        PowerManager.WakeLock lock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, TAG);
        lock.setReferenceCounted(false);
        lock.acquire(TIMEOUT_MS);
        return new RequestWakeLock(lock);
    }

    @Override
    public void release() {
        this.lock.release();
    }

}
