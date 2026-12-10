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
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.Window;

final class PauseButtonPress implements InvocationHandler {

    private static final String DISPATCH_TOUCH_EVENT = "dispatchTouchEvent";

    private static final long CLICK_AFTER_RELEASE_MS = 500L;

    private static long lastReleaseTime;

    private static long lastPressDuration;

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
        window.setCallback((Window.Callback) Proxy.newProxyInstance(PauseButtonPress.class.getClassLoader(),
                new Class<?>[] { Window.Callback.class }, new PauseButtonPress(callback)));
    }

    static boolean isLongPress() {
        final boolean releasedForThisClick = lastReleaseTime != 0L
                && SystemClock.uptimeMillis() - lastReleaseTime <= CLICK_AFTER_RELEASE_MS;
        lastReleaseTime = 0L;
        return releasedForThisClick && lastPressDuration >= ViewConfiguration.getLongPressTimeout();
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (DISPATCH_TOUCH_EVENT.equals(method.getName()) && args[0] instanceof MotionEvent) {
            recordPress((MotionEvent) args[0]);
        }
        try {
            return method.invoke(this.target, args);
        } catch (InvocationTargetException ex) {
            throw ex.getCause();
        }
    }

    private static void recordPress(MotionEvent event) {
        final int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_UP) {
            lastPressDuration = event.getEventTime() - event.getDownTime();
            lastReleaseTime = event.getEventTime();
        } else if (action == MotionEvent.ACTION_CANCEL) {
            lastReleaseTime = 0L;
        }
    }

}
