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
package app.hxreborn.extension.deepseek.safemode;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import android.annotation.TargetApi;
import android.app.ActivityManager;
import android.app.Application;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.os.Build;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;

public final class CrashSafeMode {

    static final long WINDOW_MS = 300000L;

    private static final int RECENT_RECORD_COUNT = 5;

    private static final int ANY_PROCESS = 0;

    private static final AtomicBoolean CHECKED = new AtomicBoolean();

    private CrashSafeMode() {
    }

    public static void check(Context context) {
        if (!CHECKED.compareAndSet(false, true)) {
            return;
        }
        if (!PatchSettings.isEnabled(PatchSettings.PAUSE_PATCHES_AFTER_CRASH)
                || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return;
        }
        if (previousLaunchEndedBadly(context)) {
            PatchSettings.pause();
            if (context instanceof Application) {
                CrashSafeModeDialog.register((Application) context);
            }
        }
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static boolean previousLaunchEndedBadly(Context context) {
        try {
            ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            List<ApplicationExitInfo> exits = activityManager.getHistoricalProcessExitReasons(context.getPackageName(),
                    ANY_PROCESS, RECENT_RECORD_COUNT);
            for (ApplicationExitInfo exit : exits) {
                if (context.getPackageName().equals(exit.getProcessName())) {
                    return shouldPause(exit.getReason(), exit.getTimestamp(), System.currentTimeMillis());
                }
            }
            return false;
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Reading the previous exit reason failed", ex);
            return false;
        }
    }

    static boolean shouldPause(int reason, long exitTimestamp, long now) {
        long age = now - exitTimestamp;
        return isBadExit(reason) && age >= 0 && age <= WINDOW_MS;
    }

    private static boolean isBadExit(int reason) {
        return reason == ApplicationExitInfo.REASON_CRASH || reason == ApplicationExitInfo.REASON_CRASH_NATIVE
                || reason == ApplicationExitInfo.REASON_ANR;
    }

}
