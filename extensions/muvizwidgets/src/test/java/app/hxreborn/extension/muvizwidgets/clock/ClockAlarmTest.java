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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import android.app.ActivityManager;
import android.app.AlarmManager;
import android.app.Service;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;
import android.os.PowerManager;
import android.os.SystemClock;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.shadows.ShadowAlarmManager;

@RunWith(RobolectricTestRunner.class)
public final class ClockAlarmTest {

    private static final int PLACED_ID = 4;

    private static final int DELETED_ID = 7;

    private static final int REFRESH_TYPE_BATTERY = 1;

    private static final long MILLIS_PER_MINUTE = 60_000L;

    private static final long MINUTE_START = 100 * MILLIS_PER_MINUTE;

    private Context context;

    private AlarmManager alarms;

    @Before
    public void placeAWidget() {
        this.context = RuntimeEnvironment.getApplication();
        this.alarms = (AlarmManager) this.context.getSystemService(Context.ALARM_SERVICE);
        Shadows.shadowOf(AppWidgetManager.getInstance(this.context))
            .addBoundWidget(PLACED_ID, new AppWidgetProviderInfo());
    }

    @Test
    public void schedulesOneAlarmWithinTheNextMinute() {
        final long before = SystemClock.elapsedRealtime();

        update(ClockAlarm.REFRESH_TYPE_EVERY_MINUTE);
        update(ClockAlarm.REFRESH_TYPE_EVERY_MINUTE);

        assertEquals(1, Shadows.shadowOf(this.alarms).getScheduledAlarms().size());
        assertTrue(nextAlarm().triggerAtTime > before);
        assertTrue(nextAlarm().triggerAtTime <= SystemClock.elapsedRealtime() + MILLIS_PER_MINUTE);
    }

    @Test
    public void endsTheDeliveryWindowOnTheNextMinute() {
        final long delay = ClockAlarm.delayDeliveredByNextMinute(MINUTE_START + 4_000L);

        assertEquals(56_000.0, delay * (1 + ClockAlarm.DELIVERY_WINDOW_SHARE), 1.0);
    }

    @Test
    public void waitsForTheMinuteItselfWithoutADeliveryWindow() {
        assertEquals(3_000L, ClockAlarm.delayDeliveredByNextMinute(MINUTE_START + 57_000L));
    }

    @Test
    public void neverWakesThePhone() {
        update(ClockAlarm.REFRESH_TYPE_EVERY_MINUTE);

        assertEquals(AlarmManager.ELAPSED_REALTIME, nextAlarm().type);
    }

    @Test
    public void cancelsTheAlarmWithoutAWidgetRedrawnEachMinute() {
        update(ClockAlarm.REFRESH_TYPE_EVERY_MINUTE);

        update(REFRESH_TYPE_BATTERY);

        assertNull(nextAlarm());
    }

    @Test
    public void schedulesTheNextMinuteForWidgetsStillPlaced() {
        receive(ClockAlarm.ACTION_NEXT_MINUTE, PLACED_ID, DELETED_ID);

        final Intent next = Shadows.shadowOf(nextAlarm().operation).getSavedIntent();
        assertEquals(Collections.singletonList(PLACED_ID), next.getIntegerArrayListExtra(ClockAlarm.EXTRA_WIDGET_IDS));
    }

    @Test
    public void stopsAfterTheLastWidgetIsDeleted() {
        receive(ClockAlarm.ACTION_NEXT_MINUTE, DELETED_ID);

        assertNull(nextAlarm());
    }

    @Test
    public void ignoresOtherBroadcasts() {
        receive(Intent.ACTION_BOOT_COMPLETED, PLACED_ID);
        ClockAlarm.onReceive(new TestReceiver(), this.context, new Intent(ClockAlarm.ACTION_NEXT_MINUTE),
                TestService.class);

        assertNull(nextAlarm());
    }

    @Test
    public void drawsWhileTheScreenIsOn() {
        receive(ClockAlarm.ACTION_NEXT_MINUTE, PLACED_ID);

        assertEquals(currentMinute(), drawnMinute());
    }

    @Test
    public void drawsNothingWhileTheScreenIsOff() {
        Shadows.shadowOf((PowerManager) this.context.getSystemService(Context.POWER_SERVICE)).turnScreenOn(false);

        receive(ClockAlarm.ACTION_NEXT_MINUTE, PLACED_ID);

        assertEquals(ClockAlarm.NEVER_DRAWN, drawnMinute());
    }

    @Test
    public void leavesTheDrawingToAForegroundService() {
        runService(true);

        receive(ClockAlarm.ACTION_NEXT_MINUTE, PLACED_ID);

        assertEquals(ClockAlarm.NEVER_DRAWN, drawnMinute());
    }

    @Test
    public void takesOverFromABackgroundService() {
        runService(false);

        receive(ClockAlarm.ACTION_NEXT_MINUTE, PLACED_ID);

        assertEquals(currentMinute(), drawnMinute());
    }

    @Test
    public void drawsAMinuteOnlyOnce() {
        assertTrue(ClockAlarm.needsDrawing(this.context, TestService.class, currentMinute() - 1));
        assertFalse(ClockAlarm.needsDrawing(this.context, TestService.class, currentMinute()));
    }

    private static long currentMinute() {
        return System.currentTimeMillis() / MILLIS_PER_MINUTE;
    }

    private long drawnMinute() {
        return Shadows.shadowOf(nextAlarm().operation)
            .getSavedIntent()
            .getLongExtra(ClockAlarm.EXTRA_DRAWN_MINUTE, Long.MIN_VALUE);
    }

    private void runService(boolean foreground) {
        final ActivityManager.RunningServiceInfo running = new ActivityManager.RunningServiceInfo();
        running.service = new ComponentName(this.context, TestService.class);
        running.foreground = foreground;
        final ActivityManager activities = (ActivityManager) this.context.getSystemService(Context.ACTIVITY_SERVICE);
        Shadows.shadowOf(activities).setServices(Collections.singletonList(running));
    }

    private void update(int refreshType) {
        final Map<Integer, List<Integer>> widgetIds = Collections.singletonMap(refreshType,
                Collections.singletonList(PLACED_ID));
        ClockAlarm.update(this.context, widgetIds, TestReceiver.class);
    }

    private void receive(String action, Integer... widgetIds) {
        final Intent intent = new Intent(action).putIntegerArrayListExtra(ClockAlarm.EXTRA_WIDGET_IDS,
                new ArrayList<>(Arrays.asList(widgetIds)));
        ClockAlarm.onReceive(new TestReceiver(), this.context, intent, TestService.class);
    }

    private ShadowAlarmManager.ScheduledAlarm nextAlarm() {
        return Shadows.shadowOf(this.alarms).peekNextScheduledAlarm();
    }

    private static final class TestService extends Service {

        @Override
        public IBinder onBind(Intent intent) {
            return null;
        }

    }

    private static final class TestReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, Intent intent) {
        }

    }

}
