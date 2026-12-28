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
package app.hxreborn.extension.pepper.alerts;

import java.util.List;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

final class AlertNotifications implements AlertAnnouncer {

    private static final String LOG_TAG = "hxPepper";

    private static final String GROUPED_DEALS_ID_SUFFIX = "-grouped";

    private final Context context;

    private final NotificationManager manager;

    AlertNotifications(Context context) {
        this.context = context;
        this.manager = notificationManager(context);
    }

    static boolean areEnabled(Context context) {
        NotificationManager manager = notificationManager(context);
        return manager != null && (Build.VERSION.SDK_INT < Build.VERSION_CODES.N || manager.areNotificationsEnabled())
                && !isKeywordChannelBlocked(manager);
    }

    @Override
    public boolean announce(LocalAlert alert, List<Deal> individualDeals, List<Deal> groupedDeals) {
        if (!areEnabled(this.context)) {
            Log.w(LOG_TAG, "Notifications are not enabled for this app");
            return false;
        }
        for (Deal deal : individualDeals) {
            postDeal(alert, deal);
        }
        if (!groupedDeals.isEmpty()) {
            postGroupedDeals(alert, groupedDeals);
        }
        return true;
    }

    private void postDeal(LocalAlert alert, Deal deal) {
        Intent open = new Intent(Intent.ACTION_VIEW, Uri.parse(deal.getLink()))
            .setPackage(this.context.getPackageName());
        String text = deal.getPrice().isEmpty() ? alert.getKeyword() : deal.getPrice() + ", " + alert.getKeyword();
        post(alert.getId() + deal.getId(), builder(open).setContentTitle(deal.getTitle()).setContentText(text));
    }

    private void postGroupedDeals(LocalAlert alert, List<Deal> deals) {
        Intent open = new Intent(this.context, LocalAlertsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        String title = deals.size() + ((deals.size() == 1) ? " more deal for " : " more deals for ")
                + alert.getKeyword();
        String dealTitles = dealTitles(deals);
        post(alert.getId() + GROUPED_DEALS_ID_SUFFIX,
                builder(open).setContentTitle(title)
                    .setContentText(dealTitles)
                    .setStyle(new Notification.BigTextStyle().bigText(dealTitles)));
    }

    private void post(String key, Notification.Builder builder) {
        this.manager.notify(key.hashCode(), builder.build());
    }

    private Notification.Builder builder(Intent open) {
        PendingIntent contentIntent = PendingIntent.getActivity(this.context, 0, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        return channelBuilder().setSmallIcon(LocalAlerts.smallIconResourceId())
            .setContentIntent(contentIntent)
            .setAutoCancel(true);
    }

    private Notification.Builder channelBuilder() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return new Notification.Builder(this.context);
        }
        String channelId = LocalAlerts.keywordAlertChannelId();
        NotificationChannel channel = new NotificationChannel(channelId,
                this.context.getString(LocalAlerts.channelNameResourceId()), NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(this.context.getString(LocalAlerts.channelDescriptionResourceId()));
        this.manager.createNotificationChannel(channel);
        return new Notification.Builder(this.context, channelId);
    }

    private static NotificationManager notificationManager(Context context) {
        return (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
    }

    private static boolean isKeywordChannelBlocked(NotificationManager manager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return false;
        }
        NotificationChannel channel = manager.getNotificationChannel(LocalAlerts.keywordAlertChannelId());
        return channel != null && channel.getImportance() == NotificationManager.IMPORTANCE_NONE;
    }

    private static String dealTitles(List<Deal> deals) {
        StringBuilder titles = new StringBuilder();
        for (Deal deal : deals) {
            if (titles.length() > 0) {
                titles.append('\n');
            }
            titles.append(deal.getTitle());
        }
        return titles.toString();
    }

}
