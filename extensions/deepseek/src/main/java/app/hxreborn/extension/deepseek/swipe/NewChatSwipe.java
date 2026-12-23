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
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class NewChatSwipe {

    private static WeakReference<Object> messageList = new WeakReference<>(null);

    private static WeakReference<Object> newChatAction = new WeakReference<>(null);

    private static NewChatPull pull;

    private NewChatSwipe() {
    }

    public static void onMessageList(Object listState) {
        if (messageList.get() != listState) {
            messageList = new WeakReference<>(listState);
        }
    }

    public static void onListScroll(Object listState, Object priority, Object userInput) {
        if (pull != null && priority == userInput) {
            pull.onListDragged(listState);
        }
    }

    public static void onNewChatButton(Object action) {
        if (newChatAction.get() != action) {
            newChatAction = new WeakReference<>(action);
        }
    }

    public static void onSelectionBar() {
        newChatAction.clear();
    }

    public static void observe(Activity activity, MotionEvent event) {
        try {
            follow(activity, event);
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Following a new chat swipe failed", ex);
            cancel();
        }
    }

    private static void follow(Activity activity, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                cancel();
                begin(activity, event);
                break;
            case MotionEvent.ACTION_MOVE:
                if (pull != null && !pull.move(event)) {
                    cancel();
                }
                break;
            case MotionEvent.ACTION_UP:
                finish(activity);
                break;
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_POINTER_DOWN:
                cancel();
                break;
            default:
                break;
        }
    }

    private static void begin(Activity activity, MotionEvent event) {
        Object list = messageList.get();
        if (!PatchSettings.swipeUpForNewChat() || list == null || newChatAction.get() == null
                || NewChatSwipeHost.canScrollForward(list)) {
            return;
        }
        View decor = activity.getWindow().getDecorView();
        if (SettingsSwipe.isKeyboardVisible(decor)) {
            return;
        }
        PullTracker tracker = new PullTracker(NewChatSwipeHost.viewportHeight(list),
                decor.getResources().getDisplayMetrics().density, ViewConfiguration.get(activity).getScaledTouchSlop(),
                ViewConfiguration.getLongPressTimeout());
        tracker.down(event.getX(), event.getY(), event.getEventTime());
        float centerX = decor.getWidth() - NewChatSwipeHost.viewportWidth(list) / 2f;
        pull = new NewChatPull(decor, list, tracker, centerX, decor.getHeight() - NewChatSwipeHost.bottomPadding(list));
    }

    private static void finish(Activity activity) {
        NewChatPull finished = pull;
        cancel();
        if (finished != null && finished.isReady()) {
            activity.getWindow().getDecorView().post(NewChatSwipe::startNewChat);
        }
    }

    private static void startNewChat() {
        Object action = newChatAction.get();
        if (action == null) {
            return;
        }
        try {
            NewChatSwipeHost.startNewChat(action);
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Starting a new chat from a swipe failed", ex);
        }
    }

    private static void cancel() {
        if (pull != null) {
            pull.end();
            pull = null;
        }
    }

}
