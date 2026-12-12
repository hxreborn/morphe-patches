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

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.Window;

final class PauseButtonPress implements InvocationHandler {

    private static final String DISPATCH_TOUCH_EVENT = "dispatchTouchEvent";

    private static final long CLICK_AFTER_RELEASE_MS = 500L;

    private static final Handler MAIN_THREAD = new Handler(Looper.getMainLooper());

    private static final Runnable OPEN_OPTIONS = PauseButtonPress::openOptions;

    private static Object buttonTouchState;

    private static Object pointerInputHandler;

    private static long buttonTouchCount;

    private static int touchSlop;

    private static boolean fingerDown;

    private static boolean movedAway;

    private static long downTime;

    private static float downX;

    private static float downY;

    private static boolean optionsOpened;

    private static long releaseTime;

    private final Window.Callback target;

    private PauseButtonPress(Window.Callback target) {
        this.target = target;
    }

    static void attach(Activity activity) {
        if (activity == null) {
            return;
        }
        final Window window = activity.getWindow();
        final Window.Callback callback = window.getCallback();
        if (callback == null || (Proxy.isProxyClass(callback.getClass())
                && Proxy.getInvocationHandler(callback) instanceof PauseButtonPress)) {
            return;
        }
        touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();
        window.setCallback((Window.Callback) Proxy.newProxyInstance(PauseButtonPress.class.getClassLoader(),
                new Class<?>[] { Window.Callback.class }, new PauseButtonPress(callback)));
    }

    static Object watchTouches(Object modifier) {
        buttonTouchState = SnapshotStates.observe(buttonTouchState);
        if (pointerInputHandler == null) {
            pointerInputHandler = Proxy.newProxyInstance(PauseButtonPress.class.getClassLoader(),
                    new Class<?>[] { pointerInputHandlerType() }, new PauseButtonPointerHandler());
        }
        return addPointerInput(modifier, buttonTouchCount, pointerInputHandler);
    }

    static boolean consumeClickAfterOptions() {
        final boolean releasedAfterOptions = optionsOpened && !fingerDown
                && SystemClock.uptimeMillis() - releaseTime <= CLICK_AFTER_RELEASE_MS;
        optionsOpened = false;
        return releasedAfterOptions;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (DISPATCH_TOUCH_EVENT.equals(method.getName()) && args[0] instanceof MotionEvent) {
            recordTouch((MotionEvent) args[0]);
        }
        try {
            return method.invoke(this.target, args);
        } catch (InvocationTargetException ex) {
            throw ex.getCause();
        }
    }

    private static void recordTouch(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN -> {
                MAIN_THREAD.removeCallbacks(OPEN_OPTIONS);
                fingerDown = true;
                movedAway = false;
                optionsOpened = false;
                downTime = event.getDownTime();
                downX = event.getX();
                downY = event.getY();
            }
            case MotionEvent.ACTION_MOVE -> {
                if (Math.hypot(event.getX() - downX, event.getY() - downY) > touchSlop) {
                    movedAway = true;
                    MAIN_THREAD.removeCallbacks(OPEN_OPTIONS);
                }
            }
            case MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                MAIN_THREAD.removeCallbacks(OPEN_OPTIONS);
                fingerDown = false;
                releaseTime = event.getEventTime();
            }
        }
    }

    static void onButtonTouched() {
        buttonTouchCount++;
        if (buttonTouchState != null) {
            SnapshotStates.write(buttonTouchState, buttonTouchCount);
        }
        if (fingerDown && !movedAway && !optionsOpened) {
            MAIN_THREAD.removeCallbacks(OPEN_OPTIONS);
            MAIN_THREAD.postAtTime(OPEN_OPTIONS, downTime + ViewConfiguration.getLongPressTimeout());
        }
    }

    private static void openOptions() {
        if (fingerDown) {
            optionsOpened = true;
            PauseVpn.openOptions();
        }
    }

    static Class<?> pointerInputHandlerType() {
        return null;
    }

    static Object addPointerInput(Object modifier, Object key, Object handler) {
        return modifier;
    }

}
