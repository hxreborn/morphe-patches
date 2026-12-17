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

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;

public final class ReplyService extends Service {

    private static final int NOTIFICATION_ID = 0x4453;

    private static final long MAX_RUN_MS = 20 * 60 * 1000L;

    private static ReplyService running;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable stopAtLimit = this::stopNow;

    static void start(Context context) {
        Intent intent = new Intent(context, ReplyService.class);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent);
            } else {
                context.startService(intent);
            }
        } catch (IllegalStateException | SecurityException ex) {
            Log.w(PatchSettings.LOG_TAG, "Background reply service start was refused", ex);
        }
    }

    static void stopRunning() {
        ReplyService service = running;
        if (service != null) {
            service.stopNow();
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        running = this;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!showForeground() || !BackgroundReplies.shouldKeepRunning()) {
            stopNow();
            return START_NOT_STICKY;
        }
        this.handler.removeCallbacks(this.stopAtLimit);
        this.handler.postDelayed(this.stopAtLimit, MAX_RUN_MS);
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        this.handler.removeCallbacks(this.stopAtLimit);
        if (running == this) {
            running = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onTimeout(int startId, int fgsType) {
        stopNow();
    }

    @SuppressWarnings("deprecation")
    private void stopNow() {
        stopForeground(true);
        stopSelf();
    }

    private boolean showForeground() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIFICATION_ID, ReplyNotifications.writing(this),
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
            } else {
                startForeground(NOTIFICATION_ID, ReplyNotifications.writing(this));
            }
            return true;
        } catch (IllegalStateException | SecurityException ex) {
            Log.w(PatchSettings.LOG_TAG, "Background reply service could not enter the foreground", ex);
            return false;
        }
    }

}
