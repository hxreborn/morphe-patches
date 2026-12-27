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
package app.hxreborn.extension.deepseek.localapi.service;

import android.app.Notification;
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
import app.hxreborn.extension.deepseek.localapi.settings.LocalApiControls;

public final class LocalApiService extends Service {

    static final String ACTION_STOP = "app.hxreborn.deepseek.localapi.STOP";

    static final int NOTIFICATION_ID = 0x4455;

    private static final int NO_PORT = 0;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile boolean refused;

    private static volatile boolean inForeground;

    private static LocalApiService running;

    private static int listeningPort;

    private int lastStartId;

    static void show(Context context, int port) {
        MAIN.post(() -> showNow(context, port));
    }

    static void hide() {
        MAIN.post(LocalApiService::hideNow);
    }

    static boolean isRefused() {
        return refused;
    }

    static boolean isInForeground() {
        return inForeground;
    }

    private static void showNow(Context context, int port) {
        listeningPort = port;
        if (running == null) {
            start(context);
        } else if (!running.enterForeground()) {
            running.leave();
        }
    }

    private static void hideNow() {
        listeningPort = NO_PORT;
        refused = false;
        if (running != null) {
            running.leave();
        }
    }

    private static void start(Context context) {
        Intent intent = new Intent(context, LocalApiService.class);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                refused = context.startForegroundService(intent) == null;
            } else {
                refused = context.startService(intent) == null;
            }
        } catch (IllegalStateException | SecurityException ex) {
            refused = true;
            Log.w(PatchSettings.LOG_TAG, "Local API service start was refused", ex);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        this.lastStartId = startId;
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            switchOff();
            return START_NOT_STICKY;
        }
        if (!enterForeground() || !shouldStay(intent)) {
            leave();
            return START_NOT_STICKY;
        }
        running = this;
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (running == this) {
            running = null;
        }
        inForeground = false;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void switchOff() {
        if (!PatchSettings.setEnabled(PatchSettings.LOCAL_API, false)) {
            Log.w(PatchSettings.LOG_TAG, "Saving the local API switch failed");
        }
        LocalApiControls.get().apply();
        if (running != this) {
            leave();
        }
    }

    private static boolean shouldStay(Intent intent) {
        return listeningPort != NO_PORT || (intent == null && restartServer());
    }

    private static boolean restartServer() {
        if (!PatchSettings.localApi()) {
            return false;
        }
        LocalApiControl control = LocalApiControls.get();
        control.apply();
        return control.status().state != ServerState.OFF;
    }

    private boolean enterForeground() {
        try {
            Notification notification = notification();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
            } else {
                startForeground(NOTIFICATION_ID, notification);
            }
            refused = false;
            inForeground = true;
            return true;
        } catch (IllegalArgumentException | IllegalStateException | SecurityException ex) {
            refused = true;
            Log.w(PatchSettings.LOG_TAG, "Local API service could not enter the foreground", ex);
            return false;
        }
    }

    private Notification notification() {
        LocalApiNotification notification = new LocalApiNotification(this);
        Intent stop = new Intent(this, LocalApiService.class).setAction(ACTION_STOP);
        return (listeningPort != NO_PORT) ? notification.listening(listeningPort, stop) : notification.starting(stop);
    }

    @SuppressWarnings("deprecation")
    private void leave() {
        if (running == this) {
            running = null;
        }
        inForeground = false;
        stopForeground(true);
        stopSelf(this.lastStartId);
    }

}
