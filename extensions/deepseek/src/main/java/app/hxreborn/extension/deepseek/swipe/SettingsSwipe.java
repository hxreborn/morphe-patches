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
package app.hxreborn.extension.deepseek.swipe;

import java.lang.ref.WeakReference;

import android.app.Activity;
import android.os.Build;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowInsets;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class SettingsSwipe {

    private static final long REOPEN_DEBOUNCE_MS = 1000L;

    private static WeakReference<Object> drawerState = new WeakReference<>(null);

    private static WeakReference<Object> navigation = new WeakReference<>(null);

    private static EdgeSwipeDetector detector;

    private static long lastOpenedMs = -REOPEN_DEBOUNCE_MS;

    private SettingsSwipe() {
    }

    public static void onChatDrawer(Object drawer, Object navigationController) {
        if (drawerState.get() != drawer) {
            drawerState = new WeakReference<>(drawer);
        }
        if (navigation.get() != navigationController) {
            navigation = new WeakReference<>(navigationController);
        }
    }

    public static void observe(Activity activity, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                begin(activity, event);
                break;
            case MotionEvent.ACTION_MOVE:
                if (detector != null) {
                    detector.move(event.getX(), event.getY());
                }
                break;
            case MotionEvent.ACTION_UP:
                finish(event);
                break;
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_POINTER_DOWN:
                detector = null;
                break;
            default:
                break;
        }
    }

    static boolean isWithinDebounce(long lastOpenedMs, long nowMs) {
        return nowMs - lastOpenedMs < REOPEN_DEBOUNCE_MS;
    }

    private static void begin(Activity activity, MotionEvent event) {
        detector = null;
        if (!PatchSettings.swipeToSettings() || event.getPointerCount() != 1) {
            return;
        }
        View decor = activity.getWindow().getDecorView();
        Object drawer = drawerState.get();
        if (drawer == null || decor.getLayoutDirection() != View.LAYOUT_DIRECTION_LTR || !isDrawerClosed(drawer)
                || isKeyboardVisible(decor)) {
            return;
        }
        EdgeSwipeDetector candidate = new EdgeSwipeDetector(metrics(activity, decor));
        candidate.down(event.getX(), event.getY(), event.getEventTime());
        if (candidate.isTracking()) {
            detector = candidate;
        }
    }

    private static void finish(MotionEvent event) {
        EdgeSwipeDetector finished = detector;
        detector = null;
        if (finished != null && finished.up(event.getX(), event.getY(), event.getEventTime())) {
            openSettings(event.getEventTime());
        }
    }

    private static void openSettings(long nowMs) {
        Object drawer = drawerState.get();
        Object controller = navigation.get();
        if (drawer == null || controller == null || isWithinDebounce(lastOpenedMs, nowMs)) {
            return;
        }
        try {
            if (isDrawerClosed(drawer) && isChatOnTop(controller)) {
                SettingsSwipeHost.openSettings(controller);
                lastOpenedMs = nowMs;
            }
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Opening settings from a swipe failed", ex);
        }
    }

    private static boolean isDrawerClosed(Object drawer) {
        try {
            return !SettingsSwipeHost.isDrawerOpen(drawer);
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Reading the sidebar state failed", ex);
            return false;
        }
    }

    private static boolean isChatOnTop(Object controller) {
        Object current = SettingsSwipeHost.currentEntry(controller);
        if (current == null) {
            return false;
        }
        Object chat;
        try {
            chat = SettingsSwipeHost.chatEntry(controller);
        } catch (IllegalArgumentException ex) {
            return false;
        }
        return current == chat && SettingsSwipeHost.isResumed(current);
    }

    private static SwipeMetrics metrics(Activity activity, View decor) {
        ViewConfiguration configuration = ViewConfiguration.get(activity);
        return new SwipeMetrics(decor.getWidth(), activity.getResources().getDisplayMetrics().density,
                gestureInsetRight(decor), configuration.getScaledTouchSlop(),
                configuration.getScaledMinimumFlingVelocity(), ViewConfiguration.getLongPressTimeout());
    }

    private static int gestureInsetRight(View decor) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return 0;
        }
        WindowInsets insets = decor.getRootWindowInsets();
        return (insets != null) ? insets.getSystemGestureInsets().right : 0;
    }

    @SuppressWarnings("deprecation")
    static boolean isKeyboardVisible(View decor) {
        WindowInsets insets = decor.getRootWindowInsets();
        if (insets == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return insets.getSystemWindowInsetBottom() > insets.getStableInsetBottom();
        }
        return insets.isVisible(WindowInsets.Type.ime());
    }

}
