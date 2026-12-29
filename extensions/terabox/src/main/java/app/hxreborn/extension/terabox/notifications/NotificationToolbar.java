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
package app.hxreborn.extension.terabox.notifications;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import app.hxreborn.extension.terabox.PatchSettings;

@SuppressWarnings("unused")
public final class NotificationToolbar {

    private static final String HOST_CHANNEL_ID = "100001";

    private NotificationToolbar() {
    }

    static int smallIcon() {
        return 0;
    }

    public static void refresh() {
    }

    public static boolean isRemoved() {
        return PatchSettings.areRemindersHidden() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    public static Notification plainNotification(Context context) {
        if (!PatchSettings.areRemindersHidden()) {
            return null;
        }
        Notification.Builder builder = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? new Notification.Builder(context, HOST_CHANNEL_ID)
                : new Notification.Builder(context).setPriority(Notification.PRIORITY_MIN);
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch != null) {
            builder.setContentIntent(PendingIntent.getActivity(context, 0, launch, PendingIntent.FLAG_IMMUTABLE));
        }
        return builder.setSmallIcon(smallIcon())
            .setContentTitle(context.getApplicationInfo().loadLabel(context.getPackageManager()))
            .setOngoing(true)
            .build();
    }

}
