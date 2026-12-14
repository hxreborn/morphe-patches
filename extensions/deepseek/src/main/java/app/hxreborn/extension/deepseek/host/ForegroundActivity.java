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
package app.hxreborn.extension.deepseek.host;

import java.lang.ref.WeakReference;

import android.app.Activity;
import android.app.Application;
import android.content.Context;

public final class ForegroundActivity {

    private static WeakReference<Activity> resumed = new WeakReference<>(null);

    private static Application registered;

    private ForegroundActivity() {
    }

    public static synchronized void register(Context context) {
        if (!(context instanceof Application) || context == registered) {
            return;
        }
        registered = (Application) context;
        registered.registerActivityLifecycleCallbacks(new ForegroundCallbacks());
    }

    public static synchronized Activity current() {
        Activity activity = resumed.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return null;
        }
        return activity;
    }

    static synchronized void resumed(Activity activity) {
        resumed = new WeakReference<>(activity);
    }

    static synchronized void paused(Activity activity) {
        if (resumed.get() == activity) {
            resumed = new WeakReference<>(null);
        }
    }

}
