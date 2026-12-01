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
package app.hxreborn.extension.bereal.camera;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import app.morphe.extension.shared.Utils;

@TargetApi(Build.VERSION_CODES.O)
@SuppressWarnings("unused")
@SuppressLint({ "UseRequiresApi", "ObsoleteSdkInt" })
public final class LateFlag {

    private static final long LATE_GRACE_SECONDS = 60;

    private static final long ON_TIME_MIN_DELAY_SECONDS = 60;

    private static final long ON_TIME_MAX_DELAY_SECONDS = 105;

    private static final String PREFERENCES = "hxreborn_bereal_late_flag";

    private static final String MAIN_POST_MOMENT = "main_post_moment_start";

    private static volatile MomentWindow window;

    /** The moment as BeReal's countdown timer knows it, before the late check runs at send. */
    private static volatile MomentWindow timerWindow;

    private LateFlag() {
    }

    public static boolean isPatchIncluded() {
        return false;
    }

    static Object creationDate(Object moment) {
        return null;
    }

    static Object expirationDate(Object moment) {
        return null;
    }

    static Instant instantValue(Object timestamp) {
        return null;
    }

    static Object timestampOf(Instant value) {
        return null;
    }

    public static void onMoment(Object moment) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        if (moment == null) {
            window = null;
            return;
        }
        final Instant start = instantOf(creationDate(moment));
        final Instant end = instantOf(expirationDate(moment));
        window = (start != null && end != null) ? new MomentWindow(start, end) : null;
    }

    public static Object takenAt(Object original, boolean isMain) {
        if (original == null || !isMain || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return original;
        }
        final MomentWindow current = window;
        if (current == null) {
            return original;
        }
        rememberMainPost(current);
        if (!OnTimeToggle.sendsOnTime()) {
            return original;
        }
        final Instant takenAt = instantValue(original);
        if (takenAt == null) {
            return original;
        }
        if (!takenAt.isAfter(current.end.plusSeconds(LATE_GRACE_SECONDS))) {
            return original;
        }
        final long delay = ThreadLocalRandom.current()
            .nextLong(ON_TIME_MIN_DELAY_SECONDS, ON_TIME_MAX_DELAY_SECONDS + 1);
        Instant onTime = current.start.plusSeconds(delay);
        if (onTime.isAfter(current.end)) {
            onTime = current.end;
        }
        return timestampOf(onTime);
    }

    /** True when a main BeReal taken now would be late, so the on-time choice matters for it. */
    static boolean lateForMainPost(Instant now) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return false;
        }
        final MomentWindow current = newer(window, timerWindow);
        if (current == null || !now.isAfter(current.end.plusSeconds(LATE_GRACE_SECONDS))) {
            return false;
        }
        final SharedPreferences preferences = preferences();
        return preferences == null
                || preferences.getLong(MAIN_POST_MOMENT, Long.MIN_VALUE) != current.start.toEpochMilli();
    }

    /**
     * Called each time BeReal's countdown timer is built for the current moment (about once a second while the app
     * shows it), with the moment's creation and expiry in epoch milliseconds.
     */
    public static void onTimer(long createdAtMillis, long expiresAtMillis) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || createdAtMillis <= 0
                || expiresAtMillis <= createdAtMillis) {
            return;
        }
        final MomentWindow current = timerWindow;
        if (current != null && current.start.toEpochMilli() == createdAtMillis
                && current.end.toEpochMilli() == expiresAtMillis) {
            return;
        }
        timerWindow = new MomentWindow(Instant.ofEpochMilli(createdAtMillis), Instant.ofEpochMilli(expiresAtMillis));
    }

    /** The window seen last at send can be an older moment than the timer's while the app stays open overnight. */
    private static MomentWindow newer(MomentWindow first, MomentWindow second) {
        if (first == null || second == null) {
            return (first != null) ? first : second;
        }
        return second.start.isAfter(first.start) ? second : first;
    }

    private static void rememberMainPost(MomentWindow current) {
        final SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putLong(MAIN_POST_MOMENT, current.start.toEpochMilli()).apply();
        }
    }

    private static SharedPreferences preferences() {
        final Context context = Utils.getContext();
        return (context != null) ? context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE) : null;
    }

    private static Instant instantOf(Object timestamp) {
        return (timestamp != null) ? instantValue(timestamp) : null;
    }

    public static String patchName() {
        return null;
    }

    public static String patchDescription() {
        return null;
    }

    private static final class MomentWindow {

        private final Instant start;

        private final Instant end;

        private MomentWindow(Instant start, Instant end) {
            this.start = start;
            this.end = end;
        }

    }

}
