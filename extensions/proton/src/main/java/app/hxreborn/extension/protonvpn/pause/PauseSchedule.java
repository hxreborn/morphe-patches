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

import java.io.Serializable;
import java.util.Date;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.SystemClock;
import android.text.format.DateFormat;

final class PauseSchedule {

    static final String ACTION_RESUME = "app.hxreborn.extension.protonvpn.pause.RESUME";

    static final String EXTRA_CONNECT_INTENT = "app.hxreborn.extension.protonvpn.pause.CONNECT_INTENT";

    private static final String PREFERENCES = "hx_vpn_pause";

    private static final String RESUME_AT_KEY = "resume_at";

    private static final int REQUEST_CODE = 0x5041;

    private static final long MILLIS_PER_MINUTE = 60_000L;

    private final Context context;

    private final Class<?> receiver;

    PauseSchedule(Context context, Class<?> receiver) {
        this.context = context.getApplicationContext();
        this.receiver = receiver;
    }

    long schedule(int minutes, Serializable connectIntent) {
        final long delay = minutes * MILLIS_PER_MINUTE;
        final long resumeAt = System.currentTimeMillis() + delay;
        final Intent intent = new Intent(this.context, this.receiver).setAction(ACTION_RESUME)
            .putExtra(EXTRA_CONNECT_INTENT, connectIntent);
        final PendingIntent pending = PendingIntent.getBroadcast(this.context, REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        setAlarm(SystemClock.elapsedRealtime() + delay, pending);
        preferences().edit().putLong(RESUME_AT_KEY, resumeAt).commit();
        return resumeAt;
    }

    void cancel() {
        final Intent intent = new Intent(this.context, this.receiver).setAction(ACTION_RESUME);
        final PendingIntent pending = PendingIntent.getBroadcast(this.context, REQUEST_CODE, intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
        if (pending != null) {
            alarmManager().cancel(pending);
            pending.cancel();
        }
        preferences().edit().remove(RESUME_AT_KEY).commit();
    }

    long resumeAt() {
        final long resumeAt = preferences().getLong(RESUME_AT_KEY, 0L);
        return (resumeAt > System.currentTimeMillis()) ? resumeAt : 0L;
    }

    String resumeTime(long resumeAt) {
        return DateFormat.getTimeFormat(this.context).format(new Date(resumeAt));
    }

    private void setAlarm(long triggerAtElapsed, PendingIntent pending) {
        final AlarmManager alarms = alarmManager();
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAtElapsed, pending);
        } else {
            alarms.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAtElapsed, pending);
        }
    }

    private AlarmManager alarmManager() {
        return (AlarmManager) this.context.getSystemService(Context.ALARM_SERVICE);
    }

    private SharedPreferences preferences() {
        return this.context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

}
