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
package app.hxreborn.extension.protonvpn.pause;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.util.Log;

import app.hxreborn.extension.protonvpn.settings.VpnSettings;

final class PauseNotification {

    private static final String CONNECTION_STATUS_CHANNEL = "com.protonvpn.android";

    private static final int NOTIFICATION_ID = 0x5041;

    private final Context context;

    PauseNotification(Context context) {
        this.context = context.getApplicationContext();
    }

    void show(long resumeAt, PendingIntent resume) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || !canPost()) {
            return;
        }
        final PauseStrings strings = new PauseStrings(this.context);
        final int icon = smallIcon();
        final Notification notification = new Notification.Builder(this.context, CONNECTION_STATUS_CHANNEL)
            .setSmallIcon(icon)
            .setContentTitle(strings.notificationTitle())
            .setContentText(strings.notificationText())
            .setWhen(resumeAt)
            .setShowWhen(true)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(Notification.CATEGORY_STATUS)
            .setContentIntent(openApp())
            .addAction(new Notification.Action.Builder(Icon.createWithResource(this.context, icon),
                    strings.resume(), resume)
                .build())
            .build();
        notificationManager().notify(NOTIFICATION_ID, notification);
    }

    void cancel() {
        notificationManager().cancel(NOTIFICATION_ID);
    }

    @TargetApi(Build.VERSION_CODES.O)
    private boolean canPost() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && this.context
            .checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        if (notificationManager().getNotificationChannel(CONNECTION_STATUS_CHANNEL) == null) {
            Log.w(VpnSettings.LOG_TAG, "No connection status channel for the pause notification");
            return false;
        }
        return true;
    }

    private PendingIntent openApp() {
        final Intent launch = this.context.getPackageManager().getLaunchIntentForPackage(this.context.getPackageName());
        return (launch != null)
                ? PendingIntent.getActivity(this.context, NOTIFICATION_ID, launch, PendingIntent.FLAG_IMMUTABLE) : null;
    }

    private NotificationManager notificationManager() {
        return this.context.getSystemService(NotificationManager.class);
    }

    static int smallIcon() {
        return 0;
    }

}
