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
package app.hxreborn.extension.pepper.alerts;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

final class AlertNotifications {

    private static final String LOG_TAG = "hxPepper";

    private AlertNotifications() {
    }

    static boolean areEnabled(Context context) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        return manager != null && (Build.VERSION.SDK_INT < Build.VERSION_CODES.N || manager.areNotificationsEnabled());
    }

    static void post(Context context, AlertMatch match) {
        if (!areEnabled(context)) {
            Log.w(LOG_TAG, "Notifications are not enabled for this app");
            return;
        }
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        Deal deal = match.getDeal();
        Intent open = new Intent(Intent.ACTION_VIEW, Uri.parse(deal.getLink())).setPackage(context.getPackageName());
        PendingIntent contentIntent = PendingIntent.getActivity(context, 0, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        String text = deal.getPrice().isEmpty() ? match.getAlert().getKeyword()
                : deal.getPrice() + ", " + match.getAlert().getKeyword();
        Notification.Builder builder = builder(context, manager);
        builder.setSmallIcon(LocalAlerts.smallIconResourceId())
            .setContentTitle(deal.getTitle())
            .setContentText(text)
            .setContentIntent(contentIntent)
            .setAutoCancel(true);
        manager.notify((match.getAlert().getId() + deal.getId()).hashCode(), builder.build());
    }

    private static Notification.Builder builder(Context context, NotificationManager manager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return new Notification.Builder(context);
        }
        String channelId = LocalAlerts.keywordAlertChannelId();
        NotificationChannel channel = new NotificationChannel(channelId,
                context.getString(LocalAlerts.channelNameResourceId()), NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(context.getString(LocalAlerts.channelDescriptionResourceId()));
        manager.createNotificationChannel(channel);
        return new Notification.Builder(context, channelId);
    }

}
