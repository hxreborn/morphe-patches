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
package app.hxreborn.extension.localsend.receive;

import android.app.AlarmManager;
import android.app.Application;
import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.os.SystemClock;
import android.util.Log;

import app.hxreborn.extension.localsend.PatchSettings;

public final class ReceiveService extends Service {

    private static final String ACTION_STOP = "app.hxreborn.localsend.receive.STOP";

    private static final String ACTION_EXTEND = "app.hxreborn.localsend.receive.EXTEND";

    private static final String ACTION_REFRESH = "app.hxreborn.localsend.receive.REFRESH";

    private static final int NOTIFICATION_ID = 0x4C53;

    private static final int STOP_REQUEST_CODE = 0;

    private static final int EXTEND_REQUEST_CODE = 1;

    private static volatile boolean running;

    private static volatile long endMs;

    private AlarmManager alarms;

    private ReceiveNotification notification;

    private HostDestroyWatcher destroyWatcher;

    public static boolean isRunning() {
        return running;
    }

    static long endWallMs() {
        return System.currentTimeMillis() + endMs - SystemClock.elapsedRealtime();
    }

    static void start(Context context) {
        Intent intent = new Intent(context, ReceiveService.class);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent);
            } else {
                context.startService(intent);
            }
        } catch (IllegalStateException ex) {
            Log.w(PatchSettings.LOG_TAG, "Receive service start was refused", ex);
        }
    }

    public static void stop(Context context) {
        context.startService(actionIntent(context, ACTION_STOP));
    }

    public static void refreshNotification(Context context) {
        if (running) {
            context.startService(actionIntent(context, ACTION_REFRESH));
        }
    }

    private static Intent actionIntent(Context context, String action) {
        return new Intent(context, ReceiveService.class).setAction(action);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        this.alarms = getSystemService(AlarmManager.class);
        this.notification = new ReceiveNotification(this, new ReceiveStrings(this));
        this.notification.ensureChannel();
        String hostActivityName = getPackageManager().getLaunchIntentForPackage(getPackageName())
            .getComponent()
            .getClassName();
        this.destroyWatcher = new HostDestroyWatcher(hostActivityName, this);
        ((Application) getApplicationContext()).registerActivityLifecycleCallbacks(this.destroyWatcher);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = (intent != null) ? intent.getAction() : null;
        if (ACTION_STOP.equals(action)) {
            endSession();
            return START_NOT_STICKY;
        }
        if (ACTION_REFRESH.equals(action) && !running) {
            stopSelf(startId);
            return START_NOT_STICKY;
        }
        long nowMs = SystemClock.elapsedRealtime();
        int minutes = PatchSettings.sessionMinutes(this);
        if (!running) {
            running = true;
            endMs = SessionLength.initialEnd(nowMs, minutes);
        } else if (ACTION_EXTEND.equals(action)) {
            endMs = SessionLength.extendedEnd(endMs, nowMs, minutes);
        }
        if (!showForeground(endMs - nowMs, minutes)) {
            endSession();
            return START_NOT_STICKY;
        }
        scheduleEnd();
        ReceiveTileService.refresh();
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        running = false;
        this.alarms.cancel(stopIntent());
        ((Application) getApplicationContext()).unregisterActivityLifecycleCallbacks(this.destroyWatcher);
        ReceiveTileService.refresh();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onTimeout(int startId, int fgsType) {
        Log.w(PatchSettings.LOG_TAG, "Receive session reached the background time limit");
        endSession();
    }

    @SuppressWarnings("deprecation")
    void endSession() {
        running = false;
        stopForeground(true);
        stopSelf();
    }

    private boolean showForeground(long remainingMs, int extendMinutes) {
        Notification shown = this.notification.build(remainingMs, extendMinutes, stopIntent(), extendIntent());
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIFICATION_ID, shown, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
            } else {
                startForeground(NOTIFICATION_ID, shown);
            }
            return true;
        } catch (IllegalStateException ex) {
            Log.w(PatchSettings.LOG_TAG, "Receive service foreground start was refused", ex);
            return false;
        }
    }

    private void scheduleEnd() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !this.alarms.canScheduleExactAlarms()) {
            this.alarms.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, endMs, stopIntent());
        } else {
            this.alarms.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, endMs, stopIntent());
        }
    }

    private PendingIntent stopIntent() {
        return PendingIntent.getService(this, STOP_REQUEST_CODE, actionIntent(this, ACTION_STOP),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    private PendingIntent extendIntent() {
        return PendingIntent.getService(this, EXTEND_REQUEST_CODE, actionIntent(this, ACTION_EXTEND),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

}
