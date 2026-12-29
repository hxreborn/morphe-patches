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

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

import app.hxreborn.extension.protonvpn.connection.VpnConnection;

final class ConnectionCheckAlarm {

    static final String ACTION_CHECK = "app.hxreborn.extension.protonvpn.disconnect.CHECK";

    private static final int REQUEST_CODE = 0x4443;

    private final Context context;

    ConnectionCheckAlarm(Context context) {
        this.context = context;
    }

    void schedule(Serializable connectIntent) {
        final PendingIntent check = PendingIntent.getBroadcast(this.context, REQUEST_CODE,
                intent().putExtra(DisconnectWarning.EXTRA_CONNECT_INTENT, connectIntent),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarmManager().setInexactRepeating(AlarmManager.ELAPSED_REALTIME,
                SystemClock.elapsedRealtime() + AlarmManager.INTERVAL_FIFTEEN_MINUTES,
                AlarmManager.INTERVAL_FIFTEEN_MINUTES, check);
    }

    void cancel() {
        final PendingIntent check = PendingIntent.getBroadcast(this.context, REQUEST_CODE, intent(),
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
        if (check != null) {
            alarmManager().cancel(check);
            check.cancel();
        }
    }

    private Intent intent() {
        return new Intent(this.context, VpnConnection.receiverClass()).setAction(ACTION_CHECK);
    }

    private AlarmManager alarmManager() {
        return (AlarmManager) this.context.getSystemService(Context.ALARM_SERVICE);
    }

}
