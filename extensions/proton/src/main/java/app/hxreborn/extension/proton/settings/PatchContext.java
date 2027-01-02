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
package app.hxreborn.extension.proton.settings;

import java.lang.ref.WeakReference;

import android.app.Activity;
import android.app.Application;
import android.os.Build;
import android.os.Bundle;
import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.proton.accent.AccentOverlay;
import app.hxreborn.extension.proton.theme.AmoledBackgroundOverlay;
import app.hxreborn.extension.protonvpn.recents.RecentsTaskDescription;

@SuppressWarnings("unused")
public final class PatchContext {

    private static WeakReference<Activity> resumedActivityReference = new WeakReference<>(null);

    private PatchContext() {

    }

    public static Activity resumedActivity() {
        return resumedActivityReference.get();
    }

    @SuppressWarnings("NullableProblems")
    public static void attach(Application application) {
        Utils.setContext(application);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            AccentOverlay.install(application);
        }
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityPreCreated(Activity activity, Bundle bundle) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    AccentOverlay.applyTo(activity);
                }
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle bundle) {
                AmoledBackgroundOverlay.apply(activity);
                RecentsTaskDescription.apply(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityResumed(Activity activity) {
                resumedActivityReference = new WeakReference<>(activity);
                // Re-applied on every resume (not just onActivityCreated) so the Recents
                // card updates immediately after the user switches their app icon from the
                // settings screen and returns, instead of only on the next cold start.
                RecentsTaskDescription.apply(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                clearResumedActivity(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                clearResumedActivity(activity);
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                clearResumedActivity(activity);
            }
        });
    }

    private static void clearResumedActivity(Activity activity) {
        if (resumedActivityReference.get() == activity) {
            resumedActivityReference = new WeakReference<>(null);
        }
    }

}
