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

import android.annotation.TargetApi;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;

import app.hxreborn.extension.protonvpn.connection.VpnConnection;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

@SuppressWarnings("unused")
final class DisconnectNotification {

    static final String ACTION_RECONNECT = "app.hxreborn.extension.protonvpn.disconnect.RECONNECT";

    static final String CHANNEL = "hx_vpn_disconnected";

    static final int NOTIFICATION_ID = 0x4443;

    private final Context context;

    DisconnectNotification(Context context) {
        this.context = context;
    }

    void createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        final NotificationChannel channel = new NotificationChannel(CHANNEL, title(),
                NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription(text("hx_protonvpn_disconnected_channel", "Warns you if the VPN ends by itself"));
        channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        notificationManager().createNotificationChannel(channel);
    }

    boolean show(Serializable connectIntent) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || !notificationManager().areNotificationsEnabled()) {
            return false;
        }
        createChannel();
        notificationManager().notify(NOTIFICATION_ID, build(connectIntent));
        return true;
    }

    void cancel() {
        notificationManager().cancel(NOTIFICATION_ID);
    }

    @TargetApi(Build.VERSION_CODES.O)
    private Notification build(Serializable connectIntent) {
        final int icon = smallIcon();
        final Notification.Builder builder = new Notification.Builder(this.context, CHANNEL).setSmallIcon(icon)
            .setContentTitle(title())
            .setContentText(text("hx_protonvpn_disconnected_text", "Your traffic no longer uses Proton VPN"))
            .setCategory(Notification.CATEGORY_STATUS)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openApp());
        if (connectIntent != null) {
            builder.addAction(new Notification.Action.Builder(Icon.createWithResource(this.context, icon),
                    text("hx_protonvpn_disconnected_reconnect", "Reconnect"), reconnect(connectIntent))
                .build());
        }
        return builder.build();
    }

    private PendingIntent reconnect(Serializable connectIntent) {
        final Intent intent = new Intent(this.context, VpnConnection.receiverClass()).setAction(ACTION_RECONNECT)
            .putExtra(DisconnectWarning.EXTRA_CONNECT_INTENT, connectIntent);
        return PendingIntent.getBroadcast(this.context, NOTIFICATION_ID, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private PendingIntent openApp() {
        final Intent launch = this.context.getPackageManager().getLaunchIntentForPackage(this.context.getPackageName());
        return (launch != null)
                ? PendingIntent.getActivity(this.context, NOTIFICATION_ID, launch, PendingIntent.FLAG_IMMUTABLE) : null;
    }

    private String title() {
        return text("hx_protonvpn_disconnected_title", "VPN disconnected");
    }

    private String text(String name, String english) {
        return MenuStrings.text(this.context, name, english);
    }

    private NotificationManager notificationManager() {
        return (NotificationManager) this.context.getSystemService(Context.NOTIFICATION_SERVICE);
    }

    static int smallIcon() {
        return 0;
    }

}
