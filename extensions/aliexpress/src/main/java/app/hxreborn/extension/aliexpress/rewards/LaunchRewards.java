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
package app.hxreborn.extension.aliexpress.rewards;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import app.hxreborn.extension.aliexpress.PatchSettings;

@SuppressWarnings("unused")
public final class LaunchRewards {

    private static final long CHECK_INTERVAL_MS = 60000;

    private static final long MIN_CHECK_INTERVAL_MS = 15000;

    private static final Executor worker = Executors
        .newSingleThreadExecutor((runnable) -> new Thread(runnable, "hxLaunchRewards"));

    private static final Handler handler = new Handler(Looper.getMainLooper());

    private static final AtomicBoolean watchingReturns = new AtomicBoolean();

    private static boolean running;

    private static boolean foreground;

    private static boolean retryPending;

    private static long lastRunElapsed;

    private static boolean hasRun;

    private static final Runnable poll = new Runnable() {

        @Override
        public void run() {
            if (!foreground) {
                return;
            }
            runRewards();
            if (!retryPending) {
                handler.postDelayed(this, CHECK_INTERVAL_MS);
            }
        }

    };

    private LaunchRewards() {
    }

    public static void runOnLaunch() {
        watchReturns();
        handler.post(LaunchRewards::runRewards);
    }

    static void onForeground() {
        handler.post(() -> {
            foreground = true;
            handler.removeCallbacks(poll);
            runRewards();
            if (!retryPending) {
                handler.postDelayed(poll, CHECK_INTERVAL_MS);
            }
        });
    }

    static void onBackground() {
        handler.post(() -> {
            foreground = false;
            handler.removeCallbacks(poll);
        });
    }

    private static void watchReturns() {
        if (PatchSettings.applicationContext() instanceof Application application
                && watchingReturns.compareAndSet(false, true)) {
            application.registerActivityLifecycleCallbacks(new ActivityReturns());
        }
    }

    private static void runRewards() {
        long now = SystemClock.elapsedRealtime();
        if (running) {
            retryPending = true;
            return;
        }
        long elapsed = now - lastRunElapsed;
        if (hasRun && elapsed < MIN_CHECK_INTERVAL_MS) {
            retryPending = true;
            handler.removeCallbacks(poll);
            handler.postDelayed(poll, MIN_CHECK_INTERVAL_MS - elapsed);
            return;
        }
        running = true;
        retryPending = false;
        lastRunElapsed = now;
        hasRun = true;
        worker.execute(() -> {
            try {
                collect();
            } finally {
                handler.post(() -> {
                    running = false;
                    if (retryPending && foreground) {
                        handler.removeCallbacks(poll);
                        handler.post(poll);
                    }
                });
            }
        });
    }

    private static void collect() {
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
