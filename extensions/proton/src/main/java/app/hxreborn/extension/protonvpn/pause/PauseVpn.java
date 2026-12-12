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
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import app.morphe.extension.shared.Utils;

import app.hxreborn.extension.proton.settings.PatchContext;
import app.hxreborn.extension.protonvpn.settings.VpnSettings;
import app.hxreborn.extension.shared.proxy.ProxyHandler;

@SuppressWarnings("unused")
public final class PauseVpn {

    static final String NO_OPTIONS_HOST = "No screen or connection manager for the pause options";

    private static volatile Object connectionManager;

    private static volatile Object cachedClickAction;

    private PauseVpn() {

    }

    public static void onConnect(Object manager, Object connectIntent) {
        connectionManager = manager;
        final Context context = Utils.getContext();
        if (context != null && !isGuestHole(connectIntent)) {
            new PauseSchedule(context, receiverClass()).cancel();
        }
    }

    public static String preparePauseButton() {
        PauseButtonPress.attach(PatchContext.resumedActivity());
        final Context context = Utils.getContext();
        return (context != null) ? new PauseStrings(context).button() : "Pause";
    }

    public static Object pauseButtonModifier(Object modifier) {
        return PauseButtonPress.watchTouches(modifier);
    }

    public static String connectLabel(String original) {
        final Context context = Utils.getContext();
        if (context == null) {
            return original;
        }
        final long resumeAt = new PauseSchedule(context, receiverClass()).resumeAt();
        PauseCountdown.subscribe(resumeAt);
        return (resumeAt == 0L) ? original
                : new PauseStrings(context).resumeCountdown(resumeAt - System.currentTimeMillis());
    }

    public static Object clickAction(Class<?> functionType) {
        Object action = cachedClickAction;
        if (action == null) {
            action = Proxy.newProxyInstance(PauseVpn.class.getClassLoader(), new Class<?>[] { functionType },
                    new ClickHandler());
            cachedClickAction = action;
        }
        return action;
    }

    public static void onReceive(Object receiver, Context context, Intent intent) {
        if (intent == null || !PauseSchedule.ACTION_RESUME.equals(intent.getAction())) {
            return;
        }
        new PauseSchedule(context, receiverClass()).cancel();
        final Object manager = receiverConnectionManager(receiver);
        final Object connectIntent = intent.getSerializableExtra(PauseSchedule.EXTRA_CONNECT_INTENT);
        if (manager == null || connectIntent == null) {
            Log.w(VpnSettings.LOG_TAG, "Pause ended without a connection to restore");
            return;
        }
        connect(manager, connectIntent);
        Log.i(VpnSettings.LOG_TAG, "Pause ended, reconnecting");
    }

    static void pause(Context context, Object manager, int minutes) {
        final Object connectIntent = lastConnectIntent(manager);
        if (connectIntent == null || isGuestHole(connectIntent)) {
            Log.w(VpnSettings.LOG_TAG, "No connection to pause");
            return;
        }
        new PauseSchedule(context, receiverClass()).schedule(minutes, connectIntentData(connectIntent));
        disconnect(manager);
        Utils.showToastLong(new PauseStrings(context).pausedFor(minutes));
    }

    static void openOptions() {
        final Activity activity = PatchContext.resumedActivity();
        final Object manager = connectionManager;
        if (activity == null || manager == null) {
            Log.w(VpnSettings.LOG_TAG, NO_OPTIONS_HOST);
            return;
        }
        final Context context = activity.getApplicationContext();
        activity.getWindow().getDecorView().performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        PauseDialog.showPause(activity, (minutes) -> pause(context, manager, minutes));
    }

    private static void onPauseClick() {
        if (PauseButtonPress.consumeClickAfterOptions()) {
            return;
        }
        final Context context = Utils.getContext();
        final Object manager = connectionManager;
        if (context == null || manager == null) {
            Log.w(VpnSettings.LOG_TAG, "No connection manager for the pause button");
            return;
        }
        pause(context, manager, new PausePreferences(context).defaultMinutes());
    }

    static Class<?> receiverClass() {
        return null;
    }

    static boolean isGuestHole(Object connectIntent) {
        return false;
    }

    static Object lastConnectIntent(Object manager) {
        return null;
    }

    static Serializable connectIntentData(Object connectIntent) {
        return null;
    }

    static void disconnect(Object manager) {

    }

    static void connect(Object manager, Object connectIntentData) {

    }

    static Object receiverConnectionManager(Object receiver) {
        return null;
    }

    private static final class ClickHandler extends ProxyHandler {

        @Override
        protected Object handle(Method method, Object[] args) {
            onPauseClick();
            return null;
        }

    }

}
