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
package app.hxreborn.extension.deepseek.keywordrain;

import java.lang.ref.WeakReference;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

final class ResumedActivityTracker implements Application.ActivityLifecycleCallbacks {

    private volatile WeakReference<Activity> resumed = new WeakReference<>(null);

    Activity resumed() {
        return this.resumed.get();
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
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
    }

    @Override
    public void onActivityStarted(Activity activity) {
    }

    @Override
    public void onActivityStopped(Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
    }

}
