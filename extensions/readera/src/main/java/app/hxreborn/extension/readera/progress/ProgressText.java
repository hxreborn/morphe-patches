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
package app.hxreborn.extension.readera.progress;

import java.util.Date;
import java.util.WeakHashMap;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.text.format.DateFormat;
import android.widget.TextView;

@SuppressWarnings("unused")
public final class ProgressText {

    private static final long MINUTE_MS = 60_000L;

    private static final String UNKNOWN_BATTERY = "--%";

    private static final WeakHashMap<TextView, ProgressTicker> TICKERS = new WeakHashMap<>();

    private ProgressText() {
    }

    public static void show(TextView view, int choice) {
        stop(view);
        long now = System.currentTimeMillis();
        view.setText(text(view.getContext(), choice, now));
        ProgressTicker ticker = new ProgressTicker(view, choice);
        TICKERS.put(view, ticker);
        view.postDelayed(ticker, delayToNextMinute(now));
    }

    public static void stop(TextView view) {
        ProgressTicker ticker = TICKERS.remove(view);
        if (ticker != null) {
            view.removeCallbacks(ticker);
        }
    }

    static void forget(TextView view) {
        TICKERS.remove(view);
    }

    static String text(Context context, int choice, long nowMs) {
        if (choice == ProgressChoices.CLOCK) {
            return DateFormat.getTimeFormat(context).format(new Date(nowMs));
        }
        Intent battery = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery == null) {
            return UNKNOWN_BATTERY;
        }
        return batteryText(battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1),
                battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1));
    }

    static String batteryText(int level, int scale) {
        if (level < 0 || scale <= 0) {
            return UNKNOWN_BATTERY;
        }
        return (level * 100 / scale) + "%";
    }

    static long delayToNextMinute(long nowMs) {
        return MINUTE_MS - nowMs % MINUTE_MS;
    }

}
