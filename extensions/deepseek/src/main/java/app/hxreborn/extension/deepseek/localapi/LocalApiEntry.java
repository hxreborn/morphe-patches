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
package app.hxreborn.extension.deepseek.localapi;

import java.util.concurrent.atomic.AtomicInteger;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.localapi.host.DeepSeekBackend;
import app.hxreborn.extension.deepseek.localapi.host.HostLog;
import app.hxreborn.extension.deepseek.localapi.host.NetworkReadiness;
import app.hxreborn.extension.deepseek.localapi.service.LocalApiRunner;
import app.hxreborn.extension.deepseek.localapi.settings.LocalApiControls;
import app.hxreborn.extension.shared.activitycallbacks.ActivityCallbacksAdapter;

public final class LocalApiEntry extends ActivityCallbacksAdapter implements NetworkReadiness, HostLog {

    private static final long LEFTOVER_CHECK_DELAY_MS = 10_000L;

    private static final int LEFTOVER_CHECKS = 6;

    private final Handler main = new Handler(Looper.getMainLooper());

    private final Runnable checkLeftovers = this::checkLeftovers;

    private final AtomicInteger resumedActivities = new AtomicInteger();

    private final DeepSeekBackend backend;

    private final LocalApiRunner runner;

    private int remainingLeftoverChecks;

    private LocalApiEntry(Application application) {
        this.backend = new DeepSeekBackend(application,
                application.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE), this, this);
        this.runner = new LocalApiRunner(application, this.backend);
    }

    @SuppressWarnings("unused")
    public static void install(Application application) {
        try {
            LocalApiEntry entry = new LocalApiEntry(application);
            LocalApiControls.set(entry.runner);
            application.registerActivityLifecycleCallbacks(entry);
            entry.applySettings();
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Local API could not be installed", ex);
        }
    }

    @Override
    public boolean mayUseNetwork() {
        return this.resumedActivities.get() > 0 || this.runner.hasForegroundService();
    }

    @Override
    public void info(String message) {
        Log.i(PatchSettings.LOG_TAG, message);
    }

    @Override
    public void warn(String message) {
        Log.w(PatchSettings.LOG_TAG, message);
    }

    @Override
    public void onActivityResumed(Activity activity) {
        this.resumedActivities.incrementAndGet();
        applySettings();
    }

    @Override
    public void onActivityPaused(Activity activity) {
        this.resumedActivities.decrementAndGet();
    }

    private void applySettings() {
        this.runner.apply();
        this.remainingLeftoverChecks = LEFTOVER_CHECKS;
        scheduleLeftoverCheck();
    }

    private void scheduleLeftoverCheck() {
        this.main.removeCallbacks(this.checkLeftovers);
        this.main.postDelayed(this.checkLeftovers, LEFTOVER_CHECK_DELAY_MS);
    }

    private void checkLeftovers() {
        this.remainingLeftoverChecks--;
        if (PatchSettings.paused()) {
            return;
        }
        if (mayUseNetwork()) {
            this.backend.deleteLeftoverSessions();
        } else if (this.remainingLeftoverChecks > 0) {
            scheduleLeftoverCheck();
        }
    }

}
