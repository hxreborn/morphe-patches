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

import android.Manifest;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class BackgroundReplies {

    private static final int PERMISSION_REQUEST = 0x4452;

    private static final ReplyTracker TRACKER = new ReplyTracker();

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile AppVisibilityCallbacks callbacks;

    private BackgroundReplies() {
    }

    public static void install(Application application) {
        callbacks = new AppVisibilityCallbacks(TRACKER);
        application.registerActivityLifecycleCallbacks(callbacks);
    }

    public static void streamStarted(Object stream) {
        TRACKER.streamStarted(stream);
        if (PatchSettings.backgroundReplies()) {
            MAIN.post(BackgroundReplies::askForNotificationsOnce);
        }
    }

    public static void streamEnded(Object stream) {
        if (TRACKER.streamEnded(stream)) {
            MAIN.post(BackgroundReplies::stopIfIdle);
        }
    }

    private static void stopIfIdle() {
        if (!TRACKER.hasStreams()) {
            ReplyService.stopRunning();
        }
    }

    public static void streamFinished() {
        Context context = PatchSettings.applicationContext();
        if (context != null && PatchSettings.backgroundReplies() && TRACKER.isInBackground()) {
            ReplyNotifications.postReady(context);
        }
    }

    public static void requestNotifications(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !canPostNotifications(activity)) {
            activity.requestPermissions(new String[] { Manifest.permission.POST_NOTIFICATIONS }, PERMISSION_REQUEST);
        }
    }

    static boolean shouldKeepRunning() {
        return PatchSettings.backgroundReplies() && TRACKER.isInBackground() && TRACKER.hasStreams();
    }

    static void appLeft(Activity activity) {
        if (shouldKeepRunning()) {
            ReplyService.start(activity.getApplicationContext());
        }
    }

    static void appReturned(Activity activity) {
        ReplyService.stopRunning();
        ReplyNotifications.cancelReady(activity);
    }

    private static void askForNotificationsOnce() {
        AppVisibilityCallbacks registered = callbacks;
        Activity activity = (registered != null) ? registered.resumed() : null;
        if (activity == null || PatchSettings.isEnabled(PatchSettings.BACKGROUND_REPLIES_ASKED, false)) {
            return;
        }
        PatchSettings.setEnabled(PatchSettings.BACKGROUND_REPLIES_ASKED, true);
        requestNotifications(activity);
    }

    private static boolean canPostNotifications(Context context) {
        return context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
    }

}
