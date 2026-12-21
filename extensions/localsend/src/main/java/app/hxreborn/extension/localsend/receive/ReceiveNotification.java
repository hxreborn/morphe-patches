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

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.util.Log;

import app.hxreborn.extension.localsend.PatchSettings;
import app.hxreborn.extension.localsend.network.InterfaceAddress;

final class ReceiveNotification {

    private static final String CHANNEL_ID = "hx_localsend_receive";

    private static final int CONTENT_REQUEST_CODE = 2;

    private final Context context;

    private final ReceiveStrings strings;

    ReceiveNotification(Context context, ReceiveStrings strings) {
        this.context = context;
        this.strings = strings;
    }

    void ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager manager = this.context.getSystemService(NotificationManager.class);
        manager.createNotificationChannel(
                new NotificationChannel(CHANNEL_ID, this.strings.channelName(), NotificationManager.IMPORTANCE_LOW));
    }

    @SuppressWarnings("deprecation")
    Notification build(long remainingMs, int extendMinutes, PendingIntent stop, PendingIntent extend) {
        Notification.Builder builder = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? new Notification.Builder(this.context, CHANNEL_ID)
                : new Notification.Builder(this.context).setPriority(Notification.PRIORITY_LOW);
        int icon = smallIcon();
        String until = this.strings.clock(System.currentTimeMillis() + remainingMs);
        String addresses = InterfaceAddress.joinedIpv4();
        String addressLine = addresses.isEmpty() ? "" : this.strings.address(addresses);
        builder.setSmallIcon(icon)
            .setContentTitle(this.strings.notificationTitle())
            .setContentText(joinLines(this.strings.notificationText(until), ". ", addressLine))
            .setStyle(new Notification.BigTextStyle()
                .bigText(joinLines(this.strings.notificationDetails(until), " ", addressLine)))
            .setOngoing(true)
            .setWhen(System.currentTimeMillis() + remainingMs)
            .setShowWhen(true)
            .addAction(action(icon, this.strings.stop(), stop))
            .addAction(action(icon, this.strings.extend(extendMinutes), extend));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            builder.setUsesChronometer(true).setChronometerCountDown(true);
        }
        PendingIntent content = contentIntent();
        if (content != null) {
            builder.setContentIntent(content);
        }
        return builder.build();
    }

    private static String joinLines(String text, String separator, String addressLine) {
        return addressLine.isEmpty() ? text : text + separator + addressLine;
    }

    private Notification.Action action(int icon, String title, PendingIntent intent) {
        return new Notification.Action.Builder(Icon.createWithResource(this.context, icon), title, intent).build();
    }

    private int smallIcon() {
        try {
            return this.context.getPackageManager()
                .getServiceInfo(new ComponentName(this.context, ReceiveService.class), 0).icon;
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(PatchSettings.LOG_TAG, "Receive service icon lookup failed", ex);
            return this.context.getApplicationInfo().icon;
        }
    }

    private PendingIntent contentIntent() {
        Intent host = this.context.getPackageManager().getLaunchIntentForPackage(this.context.getPackageName());
        if (host == null) {
            return null;
        }
        return PendingIntent.getActivity(this.context, CONTENT_REQUEST_CODE, host, PendingIntent.FLAG_IMMUTABLE);
    }

}
