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

import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import android.app.Application;
import android.content.Context;

import app.hxreborn.extension.aliexpress.PatchSettings;

@SuppressWarnings("unused")
public final class LaunchRewards {

    private static final AtomicBoolean watchingReturns = new AtomicBoolean();

    private LaunchRewards() {
    }

    public static void runOnLaunch() {
        if (PatchSettings.applicationContext() instanceof Application application
                && watchingReturns.compareAndSet(false, true)) {
            RewardChecks checks = new RewardChecks(
                    Executors.newSingleThreadExecutor((runnable) -> new Thread(runnable, "hxLaunchRewards")),
                    LaunchRewards::collect);
            application.registerActivityLifecycleCallbacks(checks);
            application.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
                .registerOnSharedPreferenceChangeListener(checks);
        }
    }

    private static void collect() {
        collectDailyCoins();
        useDailySpin();
        claimGoGoMatchCheckIn();
        RewardToast.ofRewardCheck().show();
    }

    private static void collectDailyCoins() {
    }

    private static void useDailySpin() {
    }

    private static void claimGoGoMatchCheckIn() {
    }

}
