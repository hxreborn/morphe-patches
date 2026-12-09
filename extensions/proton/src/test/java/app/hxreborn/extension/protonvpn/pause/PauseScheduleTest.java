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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.AlarmManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

import app.hxreborn.extension.proton.PatchedBuild;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.shadows.ShadowAlarmManager;

@RunWith(RobolectricTestRunner.class)
public final class PauseScheduleTest {

    private static final String CONNECT_INTENT = "connect intent";

    private Context context;

    private PauseSchedule schedule;

    @Before
    public void createSchedule() {
        this.context = PatchedBuild.useApplicationContext();
        this.schedule = new PauseSchedule(this.context, TestReceiver.class);
        this.schedule.cancel();
    }

    @Test
    public void schedulesTheResumeAfterTheChosenMinutes() {
        final long before = SystemClock.elapsedRealtime();

        this.schedule.schedule(5, CONNECT_INTENT);

        final ShadowAlarmManager.ScheduledAlarm alarm = Shadows
            .shadowOf((AlarmManager) this.context.getSystemService(Context.ALARM_SERVICE))
            .getNextScheduledAlarm();
        assertNotNull(alarm);
        assertTrue(alarm.triggerAtTime >= before + 5 * 60_000L);
        assertEquals(AlarmManager.ELAPSED_REALTIME_WAKEUP, alarm.type);
        assertTrue(alarm.allowWhileIdle);
    }

    @Test
    public void fallsBackToAnInexactAlarmWithoutTheExactAlarmPermission() {
        final AlarmManager alarms = (AlarmManager) this.context.getSystemService(Context.ALARM_SERVICE);
        Shadows.shadowOf(alarms).setCanScheduleExactAlarms(false);

        this.schedule.schedule(5, CONNECT_INTENT);

        final ShadowAlarmManager.ScheduledAlarm alarm = Shadows.shadowOf(alarms).getNextScheduledAlarm();
        assertNotNull(alarm);
        assertTrue(alarm.allowWhileIdle);
    }

    @Test
    public void reportsTheResumeTimeWhilePaused() {
        assertEquals(0L, this.schedule.resumeAt());

        final long resumeAt = this.schedule.schedule(15, CONNECT_INTENT);

        assertEquals(resumeAt, this.schedule.resumeAt());
        assertTrue(resumeAt > System.currentTimeMillis());
    }

    @Test
    public void cancelRemovesTheAlarmAndTheResumeTime() {
        this.schedule.schedule(5, CONNECT_INTENT);

        this.schedule.cancel();

        assertNull(Shadows.shadowOf((AlarmManager) this.context.getSystemService(Context.ALARM_SERVICE))
            .getNextScheduledAlarm());
        assertEquals(0L, this.schedule.resumeAt());
    }

    @Test
    public void cancelWithoutAPauseChangesNothing() {
        this.schedule.cancel();

        assertFalse(this.schedule.resumeAt() > 0L);
    }

    @Test
    public void ignoresAForeignActionOnReceive() {
        final Intent intent = new Intent("other.ACTION");

        PauseVpn.onReceive(null, this.context, intent);

        assertEquals(0L, this.schedule.resumeAt());
    }

    @Test
    public void formatsTheResumeTimeForTheLabel() {
        final long resumeAt = this.schedule.schedule(5, CONNECT_INTENT);

        assertTrue(this.schedule.resumeTime(resumeAt).length() > 0);
    }

    private static final class TestReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, Intent intent) {
        }

    }

}
