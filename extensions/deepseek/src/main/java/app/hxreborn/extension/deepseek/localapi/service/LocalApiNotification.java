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

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.PatchesSettingsActivity;
import app.hxreborn.extension.shared.hostedcomponents.HostedComponents;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class LocalApiNotification {

    static final String CHANNEL_ID = "hx_deepseek_local_api";

    private static final int REQUEST_CODE = 0x4455;

    private static final String ADDRESS_PREFIX = "127.0.0.1:";

    private final Context context;

    LocalApiNotification(Context context) {
        this.context = context;
    }

    Notification starting(Intent stop) {
        return builder(text("starting", "Local API is starting"), stop).build();
    }

    Notification listening(int port, Intent stop) {
        return builder(text("title", "Local API is on"), stop)
            .setContentText(text("text", "Apps on this phone can use it at %1$s", ADDRESS_PREFIX + port))
            .build();
    }

    @SuppressWarnings("deprecation")
    private Notification.Builder builder(String title, Intent stop) {
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    MenuStrings.text(this.context, "hx_deepseek_local_api_title", "Local API"),
                    NotificationManager.IMPORTANCE_LOW);
            channel.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);
            this.context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
            builder = new Notification.Builder(this.context, CHANNEL_ID);
        } else {
            builder = new Notification.Builder(this.context).setPriority(Notification.PRIORITY_LOW);
        }
        int icon = smallIcon();
        builder.setSmallIcon(icon)
            .setContentTitle(title)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .addAction(new Notification.Action.Builder(Icon.createWithResource(this.context, icon),
                    text("stop", "Stop"), PendingIntent.getService(this.context, REQUEST_CODE, stop,
                            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE))
                .build());
        Intent page = pageIntent();
        if (page != null) {
            builder.setContentIntent(PendingIntent.getActivity(this.context, REQUEST_CODE, page,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
        return builder;
    }

    private Intent pageIntent() {
        Intent page = new Intent(this.context, PatchesSettingsActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra(PatchesSettingsActivity.OPEN_LOCAL_API, true);
        if (HostedComponents.isReachable(this.context, page)) {
            return HostedComponents.route(this.context, page);
        }
        return this.context.getPackageManager().getLaunchIntentForPackage(this.context.getPackageName());
    }

    private int smallIcon() {
        try {
            return this.context.getPackageManager()
                .getServiceInfo(new ComponentName(this.context, LocalApiService.class), 0)
                .getIconResource();
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(PatchSettings.LOG_TAG, "Local API service icon lookup failed", ex);
            return this.context.getApplicationInfo().icon;
        }
    }

    private String text(String name, String english, Object... arguments) {
        return MenuStrings.text(this.context, "hx_deepseek_local_api_notification_" + name, english, arguments);
    }

}
