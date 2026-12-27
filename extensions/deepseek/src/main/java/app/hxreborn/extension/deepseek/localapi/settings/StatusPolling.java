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
package app.hxreborn.extension.deepseek.localapi.settings;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import app.hxreborn.extension.shared.activitycallbacks.ActivityCallbacksAdapter;

final class StatusPolling extends ActivityCallbacksAdapter implements View.OnAttachStateChangeListener {

    private static final long INTERVAL_MS = 1000L;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable poll = this::poll;

    private final Activity activity;

    private final Runnable refresh;

    StatusPolling(Activity activity, Runnable refresh) {
        this.activity = activity;
        this.refresh = refresh;
    }

    @Override
    public void onViewAttachedToWindow(View view) {
        this.activity.getApplication().registerActivityLifecycleCallbacks(this);
        start();
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        this.activity.getApplication().unregisterActivityLifecycleCallbacks(this);
        stop();
    }

    @Override
    public void onActivityResumed(Activity resumed) {
        if (resumed == this.activity) {
            start();
        }
    }

    @Override
    public void onActivityPaused(Activity paused) {
        if (paused == this.activity) {
            stop();
        }
    }

    private void start() {
        stop();
        poll();
    }

    private void stop() {
        this.handler.removeCallbacks(this.poll);
    }

    private void poll() {
        this.refresh.run();
        this.handler.postDelayed(this.poll, INTERVAL_MS);
    }

}
