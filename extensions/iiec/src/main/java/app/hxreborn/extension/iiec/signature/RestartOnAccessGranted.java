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
package app.hxreborn.extension.iiec.signature;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import app.hxreborn.extension.shared.activitycallbacks.ActivityCallbacksAdapter;

@TargetApi(Build.VERSION_CODES.R)
final class RestartOnAccessGranted extends ActivityCallbacksAdapter {

    private static final String LOG_TAG = "hxIiec";

    @Override
    public void onActivityResumed(Activity activity) {
        activity.getApplication().unregisterActivityLifecycleCallbacks(this);
        PackageManager packageManager = activity.getPackageManager();
        if (!packageManager.canRequestPackageInstalls()) {
            return;
        }
        Intent launch = packageManager.getLaunchIntentForPackage(activity.getPackageName());
        if (launch == null) {
            Log.w(LOG_TAG, "Launch intent lookup failed for " + activity.getPackageName());
            return;
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivities(new Intent[] { launch, new Intent(activity, activity.getClass()) });
        activity.finishAffinity();
        Runtime.getRuntime().exit(0);
    }

}
