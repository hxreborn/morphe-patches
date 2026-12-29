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
package app.hxreborn.extension.muvizwidgets.clock;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import android.app.ActivityManager;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.Service;
import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.PowerManager;
import android.os.SystemClock;

@SuppressWarnings("unused")
public final class ClockAlarm {

    static final String ACTION_NEXT_MINUTE = "app.hxreborn.extension.muvizwidgets.clock.NEXT_MINUTE";

    static final String EXTRA_WIDGET_IDS = "widget_ids";

    static final String EXTRA_DRAWN_MINUTE = "drawn_minute";

    static final long NEVER_DRAWN = -1L;

    static final int REFRESH_TYPE_EVERY_MINUTE = 2;

    static final double DELIVERY_WINDOW_SHARE = 0.75;

    private static final long MIN_WINDOWED_DELAY_MS = 10_000L;

    private static final long MILLIS_PER_MINUTE = 60_000L;

    private ClockAlarm() {
    }

    public static void update(Context context, Map<Integer, List<Integer>> widgetIdsByRefreshType,
            Class<? extends BroadcastReceiver> receiver) {
        final List<Integer> minuteWidgetIds = widgetIdsByRefreshType.get(REFRESH_TYPE_EVERY_MINUTE);
        if (minuteWidgetIds == null) {
            alarmManager(context).cancel(nextMinute(context, receiver, new ArrayList<>(), NEVER_DRAWN));
        } else {
            schedule(context, receiver, new ArrayList<>(minuteWidgetIds), NEVER_DRAWN);
        }
    }

    public static void onReceive(BroadcastReceiver receiver, Context context, Intent intent,
            Class<? extends Service> widgetService) {
        final List<Integer> scheduledIds = intent.getIntegerArrayListExtra(EXTRA_WIDGET_IDS);
        if (!ACTION_NEXT_MINUTE.equals(intent.getAction()) || scheduledIds == null) {
            return;
        }
        final ArrayList<Integer> placedIds = placedWidgets(context, scheduledIds);
        if (placedIds.isEmpty()) {
            return;
        }
        final long drawnMinute = intent.getLongExtra(EXTRA_DRAWN_MINUTE, NEVER_DRAWN);
        if (needsDrawing(context, widgetService, drawnMinute)) {
            schedule(context, receiver.getClass(), placedIds, currentMinute());
            drawWidgets(context.getApplicationContext(), placedIds);
        } else {
            schedule(context, receiver.getClass(), placedIds, drawnMinute);
        }
    }

    public static void drawWidgets(Context context, List<Integer> widgetIds) {
    }

    static boolean needsDrawing(Context context, Class<? extends Service> widgetService, long drawnMinute) {
        final PowerManager power = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        return drawnMinute != currentMinute() && power.isInteractive() && !isInForeground(context, widgetService);
    }

    private static long currentMinute() {
        return System.currentTimeMillis() / MILLIS_PER_MINUTE;
    }

    @SuppressWarnings("deprecation")
    private static boolean isInForeground(Context context, Class<? extends Service> service) {
        final ActivityManager activities = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo running : activities.getRunningServices(Integer.MAX_VALUE)) {
            if (running.foreground && running.service.getClassName().equals(service.getName())) {
                return true;
            }
        }
        return false;
    }

    private static ArrayList<Integer> placedWidgets(Context context, List<Integer> widgetIds) {
        final AppWidgetManager widgets = AppWidgetManager.getInstance(context);
        final ArrayList<Integer> placedIds = new ArrayList<>();
        for (int widgetId : widgetIds) {
            if (widgets.getAppWidgetInfo(widgetId) != null) {
                placedIds.add(widgetId);
            }
        }
        return placedIds;
    }

    private static void schedule(Context context, Class<? extends BroadcastReceiver> receiver,
            ArrayList<Integer> widgetIds, long drawnMinute) {
        final long delay = delayDeliveredByNextMinute(System.currentTimeMillis());
        alarmManager(context).setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + delay,
                nextMinute(context, receiver, widgetIds, drawnMinute));
    }

    static long delayDeliveredByNextMinute(long now) {
        final long untilNextMinute = MILLIS_PER_MINUTE - now % MILLIS_PER_MINUTE;
        if (untilNextMinute < MIN_WINDOWED_DELAY_MS) {
            return untilNextMinute;
        }
        return Math.round(untilNextMinute / (1 + DELIVERY_WINDOW_SHARE));
    }

    private static PendingIntent nextMinute(Context context, Class<? extends BroadcastReceiver> receiver,
            ArrayList<Integer> widgetIds, long drawnMinute) {
        final Intent intent = new Intent(context, receiver).setAction(ACTION_NEXT_MINUTE)
            .putIntegerArrayListExtra(EXTRA_WIDGET_IDS, widgetIds)
            .putExtra(EXTRA_DRAWN_MINUTE, drawnMinute);
        return PendingIntent.getBroadcast(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static AlarmManager alarmManager(Context context) {
        return (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
    }

}
