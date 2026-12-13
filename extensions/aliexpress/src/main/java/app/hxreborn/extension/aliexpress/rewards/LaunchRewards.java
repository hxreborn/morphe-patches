/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.aliexpress.rewards;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import android.app.Application;

import app.hxreborn.extension.aliexpress.PatchSettings;

@SuppressWarnings("unused")
public final class LaunchRewards {

    private static final Executor worker = Executors
        .newSingleThreadExecutor((runnable) -> new Thread(runnable, "hxLaunchRewards"));

    private static final AtomicBoolean queued = new AtomicBoolean();

    private static final AtomicBoolean watchingReturns = new AtomicBoolean();

    private LaunchRewards() {
    }

    public static void runOnLaunch() {
        watchReturns();
        if (queued.compareAndSet(false, true)) {
            worker.execute(LaunchRewards::collect);
        }
    }

    private static void watchReturns() {
        if (PatchSettings.applicationContext() instanceof Application application
                && watchingReturns.compareAndSet(false, true)) {
            application.registerActivityLifecycleCallbacks(new ActivityReturns());
        }
    }

    private static void collect() {
        queued.set(false);
        collectDailyCoins();
        useDailySpin();
        claimGoGoMatchCheckIn();
    }

    private static void collectDailyCoins() {
    }

    private static void useDailySpin() {
    }

    private static void claimGoGoMatchCheckIn() {
    }

}
