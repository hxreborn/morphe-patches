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
package app.hxreborn.extension.readera.speech.notification;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Notification;
import android.content.Context;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;

import app.hxreborn.extension.readera.PatchSettings;

@SuppressWarnings("unused")
public final class SpeechNotification {

    private static final String STOP_ACTION = "app.hxreborn.readera.STOP";

    private static final String SLEEP_TIMER_ACTION = "app.hxreborn.readera.SLEEP_TIMER";

    private static final List<Integer> SLEEP_TIMER_PRESETS = Arrays.asList(15, 30, 45, 60);

    private static final String SLEEP_TIMER_ICON_PREFIX = "hx_readera_ic_sleep_timer_";

    private static final int SLEEP_TIMER_FALLBACK_ICON = android.R.drawable.ic_lock_idle_alarm;

    private static final int PREVIOUS_ACTION = 0;

    private static final int PLAY_PAUSE_ACTION = 1;

    private static final int NEXT_ACTION = 2;

    private static final int SECONDS_PER_MINUTE = 60;

    private static WeakReference<MediaSession> session = new WeakReference<>(null);

    private static PlaybackState hostPlaybackState;

    private SpeechNotification() {
    }

    public static int[] compactActionIndices() {
        return new int[] { PREVIOUS_ACTION, PLAY_PAUSE_ACTION, NEXT_ACTION };
    }

    public static boolean showsCountdown() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && Build.VERSION.SDK_INT < Build.VERSION_CODES.R;
    }

    public static Notification addSleepTimerCountdown(Notification notification, Context context) {
        if (!showsCountdown()) {
            return notification;
        }
        return addSleepTimerCountdown(notification, context, sleepTimerRemainingMillis());
    }

    @TargetApi(Build.VERSION_CODES.N)
    @SuppressLint("UseRequiresApi")
    @SuppressWarnings("deprecation")
    static Notification addSleepTimerCountdown(Notification notification, Context context, long remainingMillis) {
        if (remainingMillis <= 0) {
            return notification;
        }
        boolean playing = notification.actions != null && notification.actions.length > PLAY_PAUSE_ACTION
                && notification.actions[PLAY_PAUSE_ACTION].icon == android.R.drawable.ic_media_pause;
        Notification.Builder builder = Notification.Builder.recoverBuilder(context, notification);
        builder.setWhen(System.currentTimeMillis() + remainingMillis)
            .setShowWhen(playing)
            .setUsesChronometer(playing)
            .setChronometerCountDown(true);
        if (!playing) {
            long seconds = TimeUnit.MILLISECONDS.toSeconds(remainingMillis);
            builder.setSubText(String.format(Locale.getDefault(), "Sleep timer %d:%02d", seconds / SECONDS_PER_MINUTE,
                    seconds % SECONDS_PER_MINUTE));
        }
        return builder.build();
    }

    public static PlaybackState addCustomActions(MediaSession mediaSession, PlaybackState state) {
        if (state == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return state;
        }
        session = new WeakReference<>(mediaSession);
        hostPlaybackState = state;
        return withCustomActions(state);
    }

    @TargetApi(Build.VERSION_CODES.TIRAMISU)
    private static PlaybackState withCustomActions(PlaybackState state) {
        int minutes = sleepTimerMinutes();
        return new PlaybackState.Builder(state)
            .addCustomAction(STOP_ACTION, "Stop", android.R.drawable.ic_menu_close_clear_cancel)
            .addCustomAction(SLEEP_TIMER_ACTION, sleepTimerLabel(minutes), sleepTimerIcon(minutes))
            .build();
    }

    public static boolean isStopAction(String action) {
        return STOP_ACTION.equals(action);
    }

    public static boolean isSleepTimerAction(String action) {
        return SLEEP_TIMER_ACTION.equals(action);
    }

    public static void advanceSleepTimer() {
        setSleepTimerMinutes(nextSleepTimerMinutes(sleepTimerMinutes()));
    }

    public static void refreshSleepTimerAction() {
        MediaSession mediaSession = session.get();
        PlaybackState state = hostPlaybackState;
        if (mediaSession == null || state == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        mediaSession.setPlaybackState(withCustomActions(state));
    }

    static int nextSleepTimerMinutes(int minutes) {
        for (int preset : SLEEP_TIMER_PRESETS) {
            if (preset > minutes) {
                return preset;
            }
        }
        return 0;
    }

    static String sleepTimerLabel(int minutes) {
        return (minutes == 0) ? "Sleep timer off" : "Sleep timer " + minutes + " min";
    }

    private static int sleepTimerIcon(int minutes) {
        Context application = PatchSettings.application();
        if (application == null) {
            return SLEEP_TIMER_FALLBACK_ICON;
        }
        String suffix = (minutes == 0) ? "off" : String.valueOf(minutes);
        int icon = application.getResources()
            .getIdentifier(SLEEP_TIMER_ICON_PREFIX + suffix, "drawable", application.getPackageName());
        return (icon != 0) ? icon : SLEEP_TIMER_FALLBACK_ICON;
    }

    static int sleepTimerMinutes() {
        return 0;
    }

    static void setSleepTimerMinutes(int minutes) {
    }

    static long sleepTimerRemainingMillis() {
        return 0;
    }

    public static long remainingMillisAfterElapsed(int minutes, long elapsedMillis) {
        return Math.max(0, TimeUnit.MINUTES.toMillis(minutes) - elapsedMillis);
    }

}
