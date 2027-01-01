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

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.aliexpress.settings.AppliedPatches;
import app.hxreborn.extension.shared.activitycallbacks.ActivityCallbacksAdapter;

final class RewardChecks extends ActivityCallbacksAdapter
        implements SharedPreferences.OnSharedPreferenceChangeListener {

    static final long MIN_RETURN_GAP_MS = 60000;

    private static final Set<String> REWARD_KEYS = Set.of(AppliedPatches.COLLECT_DAILY_COINS,
            AppliedPatches.USE_DAILY_SPIN, AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN);

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable poll = this::poll;

    private final AtomicBoolean collecting = new AtomicBoolean();

    private final Executor worker;

    private final Runnable collector;

    private volatile long nextReturnCheckElapsed;

    private final Set<Activity> startedActivities = new HashSet<>();

    RewardChecks(Executor worker, Runnable collector) {
        this.worker = worker;
        this.collector = collector;
    }

    @Override
    public void onActivityStarted(Activity activity) {
        boolean returned = this.startedActivities.isEmpty();
        this.startedActivities.add(activity);
        if (returned) {
            if (SystemClock.elapsedRealtime() >= this.nextReturnCheckElapsed) {
                check();
            }
            schedulePoll();
        }
    }

    @Override
    public void onActivityStopped(Activity activity) {
        if (this.startedActivities.remove(activity) && this.startedActivities.isEmpty()) {
            this.handler.removeCallbacks(this.poll);
        }
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences preferences, String key) {
        if (PatchSettings.REWARD_CHECK_MINUTES_KEY.equals(key)) {
            schedulePoll();
        } else if (key != null && REWARD_KEYS.contains(key) && PatchSettings.isEnabled(key)) {
            this.worker.execute(this::collect);
        }
    }

    private void poll() {
        check();
        schedulePoll();
    }

    private void schedulePoll() {
        this.handler.removeCallbacks(this.poll);
        int minutes = PatchSettings.rewardCheckMinutes();
        if (minutes != PatchSettings.CHECK_ON_RETURN && !this.startedActivities.isEmpty()) {
            this.handler.postDelayed(this.poll, TimeUnit.MINUTES.toMillis(minutes));
        }
    }

    private void check() {
        if (this.collecting.compareAndSet(false, true)) {
            this.worker.execute(this::collect);
        }
    }

    private void collect() {
        try {
            this.collector.run();
        } finally {
            this.nextReturnCheckElapsed = SystemClock.elapsedRealtime() + MIN_RETURN_GAP_MS;
            this.collecting.set(false);
        }
    }

}
