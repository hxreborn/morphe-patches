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

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class ReplyNotifications {

    private static final String WRITING_CHANNEL = "hx_deepseek_reply_writing";

    private static final String READY_CHANNEL = "hx_deepseek_reply_ready";

    private static final int READY_ID = 0x4454;

    private ReplyNotifications() {
    }

    static Notification writing(Context context) {
        String text = MenuStrings.text(context, "hx_deepseek_reply_writing", "Writing a reply");
        return builder(context, WRITING_CHANNEL,
                MenuStrings.text(context, "hx_deepseek_reply_writing_channel", "Replies in progress"),
                NotificationManager.IMPORTANCE_LOW, text)
            .setOngoing(true)
            .setCategory(Notification.CATEGORY_PROGRESS)
            .build();
    }

    static void postReady(Context context) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) {
            return;
        }
        String text = MenuStrings.text(context, "hx_deepseek_reply_ready", "Reply ready");
        manager.notify(READY_ID,
                builder(context, READY_CHANNEL,
                        MenuStrings.text(context, "hx_deepseek_reply_ready_channel", "Finished replies"),
                        NotificationManager.IMPORTANCE_DEFAULT, text)
                    .setAutoCancel(true)
                    .setCategory(Notification.CATEGORY_STATUS)
                    .build());
    }

    static void cancelReady(Context context) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.cancel(READY_ID);
        }
    }

    @SuppressWarnings("deprecation")
    private static Notification.Builder builder(Context context, String channelId, String channelName, int importance,
            String text) {
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                NotificationChannel channel = new NotificationChannel(channelId, channelName, importance);
                channel.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);
                manager.createNotificationChannel(channel);
            }
            builder = new Notification.Builder(context, channelId);
        } else {
            builder = new Notification.Builder(context);
        }
        builder.setSmallIcon(smallIcon(context))
            .setContentTitle(context.getApplicationInfo().loadLabel(context.getPackageManager()))
            .setContentText(text)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setShowWhen(false);
        PendingIntent open = openApp(context);
        if (open != null) {
            builder.setContentIntent(open);
        }
        return builder;
    }

    private static PendingIntent openApp(Context context) {
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch == null) {
            return null;
        }
        return PendingIntent.getActivity(context, 0, launch,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static int smallIcon(Context context) {
        try {
            return context.getPackageManager()
                .getServiceInfo(new ComponentName(context, ReplyService.class), 0)
                .getIconResource();
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(PatchSettings.LOG_TAG, "Background reply service icon lookup failed", ex);
            return context.getApplicationInfo().icon;
        }
    }

}
