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

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

final class PauseCountdown {

    private static final long MILLIS_PER_SECOND = 1000L;

    private static final Handler MAIN_THREAD = new Handler(Looper.getMainLooper());

    private static final Runnable TICK = PauseCountdown::tick;

    private static Object state;

    private static long resumeAt;

    private static boolean readSinceTick;

    private PauseCountdown() {

    }

    static void subscribe(long pauseEndsAt) {
        if (state == null) {
            state = newState();
        }
        if (state != null) {
            readState(state);
        }
        resumeAt = pauseEndsAt;
        if (pauseEndsAt == 0L) {
            return;
        }
        readSinceTick = true;
        scheduleTick();
    }

    static long secondsLeft(long millisLeft) {
        return (millisLeft + MILLIS_PER_SECOND - 1) / MILLIS_PER_SECOND;
    }

    static long delayToNextSecond(long millisLeft) {
        final long delay = millisLeft % MILLIS_PER_SECOND;
        return (delay > 0L) ? delay : MILLIS_PER_SECOND;
    }

    private static void tick() {
        if (!readSinceTick || resumeAt == 0L || state == null) {
            return;
        }
        readSinceTick = false;
        setStateValue(state, SystemClock.uptimeMillis());
        scheduleTick();
    }

    private static void scheduleTick() {
        MAIN_THREAD.removeCallbacks(TICK);
        MAIN_THREAD.postDelayed(TICK, delayToNextSecond(resumeAt - System.currentTimeMillis()));
    }

    static Object newState() {
        return null;
    }

    static void readState(Object state) {

    }

    static void setStateValue(Object state, Object value) {

    }

}
