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
package app.hxreborn.extension.protonvpn.disconnect;

import java.io.Serializable;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.util.Log;

import app.hxreborn.extension.protonvpn.settings.VpnSettings;

final class ConnectionWatch {

    static final long ENDED_DELAY_MS = 5_000L;

    static final long RECOVERY_DELAY_MS = 30_000L;

    private static final long WAKE_LOCK_MARGIN_MS = 2_000L;

    private static final String WAKE_LOCK_TAG = "hxProtonVpn:disconnect";

    private final Handler mainThread = new Handler(Looper.getMainLooper());

    private final Runnable check = this::warnIfEnded;

    private final Context context;

    private final ConnectionRecord record;

    private final ConnectionCheckAlarm alarm;

    private final DisconnectNotification notification;

    private final PowerManager.WakeLock wakeLock;

    private Serializable connectIntent;

    private boolean checkPending;

    private boolean shutdownWatched;

    ConnectionWatch(Context context) {
        this.context = context;
        this.record = new ConnectionRecord(context);
        this.alarm = new ConnectionCheckAlarm(context);
        this.notification = new DisconnectNotification(context);
        final PowerManager power = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        this.wakeLock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKE_LOCK_TAG);
        this.wakeLock.setReferenceCounted(false);
    }

    synchronized void start(Serializable connectIntent) {
        this.connectIntent = connectIntent;
        cancelCheck();
        this.record.save();
        this.alarm.schedule(connectIntent);
        this.notification.createChannel();
        this.notification.cancel();
        watchShutdown();
    }

    synchronized void stop() {
        this.connectIntent = null;
        cancelCheck();
        this.record.clear();
        this.alarm.cancel();
        this.notification.cancel();
    }

    synchronized void checkAfter(long delayMs) {
        if (!this.record.isCurrent()) {
            return;
        }
        cancelCheck();
        this.wakeLock.acquire(delayMs + WAKE_LOCK_MARGIN_MS);
        this.mainThread.postDelayed(this.check, delayMs);
        this.checkPending = true;
    }

    synchronized void onAlarm(Serializable savedConnectIntent, BroadcastReceiver receiver) {
        if (!this.record.isCurrent()) {
            this.alarm.cancel();
            return;
        }
        if (DisconnectWarning.isVpnRunning(this.context) || this.checkPending) {
            return;
        }
        if (this.connectIntent == null) {
            this.connectIntent = savedConnectIntent;
        }
        final BroadcastReceiver.PendingResult result = receiver.goAsync();
        checkAfter(ENDED_DELAY_MS);
        this.mainThread.postDelayed(result::finish, ENDED_DELAY_MS + WAKE_LOCK_MARGIN_MS);
    }

    private synchronized void warnIfEnded() {
        cancelCheck();
        if (!this.record.isCurrent() || DisconnectWarning.isVpnRunning(this.context)) {
            return;
        }
        final Serializable target = (this.connectIntent != null) ? this.connectIntent
                : DisconnectWarning.lastConnection();
        stop();
        final boolean shown = this.notification.show(target);
        Log.i(VpnSettings.LOG_TAG, "The VPN ended by itself, warning shown: " + shown);
    }

    private void cancelCheck() {
        this.mainThread.removeCallbacks(this.check);
        this.checkPending = false;
        if (this.wakeLock.isHeld()) {
            this.wakeLock.release();
        }
    }

    private void watchShutdown() {
        if (!this.shutdownWatched) {
            this.context.registerReceiver(new ShutdownReceiver(this::stop), new IntentFilter(Intent.ACTION_SHUTDOWN));
            this.shutdownWatched = true;
        }
    }

}
