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
package app.hxreborn.extension.deepseek.background;

import java.lang.ref.WeakReference;

import android.app.Activity;

import app.hxreborn.extension.shared.activitycallbacks.ActivityCallbacksAdapter;

final class AppVisibilityCallbacks extends ActivityCallbacksAdapter {

    private final ReplyTracker tracker;

    private volatile WeakReference<Activity> resumed = new WeakReference<>(null);

    AppVisibilityCallbacks(ReplyTracker tracker) {
        this.tracker = tracker;
    }

    Activity resumed() {
        return this.resumed.get();
    }

    @Override
    public void onActivityStarted(Activity activity) {
        if (this.tracker.activityStarted()) {
            BackgroundReplies.appReturned(activity);
        }
    }

    @Override
    public void onActivityResumed(Activity activity) {
        this.resumed = new WeakReference<>(activity);
    }

    @Override
    public void onActivityPaused(Activity activity) {
        if (this.resumed.get() == activity) {
            this.resumed = new WeakReference<>(null);
        }
    }

    @Override
    public void onActivityStopped(Activity activity) {
        if (this.tracker.activityStopped(activity.isChangingConfigurations())) {
            BackgroundReplies.appLeft(activity);
        }
    }

}
