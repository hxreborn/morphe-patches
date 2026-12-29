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
package hx.downloads;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import hx.platform.AssetMarker;
import hx.util.Logs;

public final class VideosAtOnceKeeper implements Application.ActivityLifecycleCallbacks {

    private VideosAtOnceKeeper() {
    }

    public static void installIfEnabled(Context context) {
        if (AssetMarker.exists(AssetMarker.PREMIUM)) {
            ((Application) context.getApplicationContext())
                .registerActivityLifecycleCallbacks(new VideosAtOnceKeeper());
        }
    }

    @Override
    public void onActivityResumed(Activity activity) {
        try {
            VideosAtOnce.open(activity, activity.getClassLoader()).keepChoice();
        } catch (ReflectiveOperationException | RuntimeException ex) {
            Log.w(Logs.TAG, "cannot keep the chosen number of videos", ex);
        }
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle state) {
    }

    @Override
    public void onActivityStarted(Activity activity) {
    }

    @Override
    public void onActivityPaused(Activity activity) {
    }

    @Override
    public void onActivityStopped(Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle state) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
    }

}
