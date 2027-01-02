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
package app.hxreborn.extension.aliexpress.rewards;

import java.util.HashMap;
import java.util.Set;

import android.app.ActivityManager;
import android.os.SystemClock;
import android.util.Log;

import app.hxreborn.extension.aliexpress.PatchSettings;

@SuppressWarnings("unused")
public final class RewardRequests {

    private static final int ATTEMPTS = 3;

    private static final long RETRY_DELAY_MS = 3000;

    private static final long SIGN_IN_WAIT_MS = 60000;

    private static final long SIGN_IN_RETRY_DELAY_MS = 5000;

    private static final long FOREGROUND_WAIT_MS = 600000;

    private static final long FOREGROUND_POLL_MS = 5000;

    private static final long FOREGROUND_GRACE_MS = 3000;

    private static final long FOREGROUND_GRACE_POLL_MS = 250;

    private static final String SCENE_NOT_FOUND_CODE = "E2-14-1";

    private static final Set<String> SESSION_REFUSED_CODES = Set.of("FAIL_SYS_SESSION_EXPIRED",
            "ANDROID_SYS_LOGIN_FAIL", "FAIL_SYS_USER_VALIDATE", "RGV587_ERROR", "ANDROID_SYS_API_41X_ANTI_ATTACK",
            "ANDROID_SYS_MTOP_APICALL_ASYNC_TIMEOUT");

    private static volatile boolean sessionRefused;

    private RewardRequests() {
    }

    public static Object request(String feature, String api, String version, HashMap<String, String> parameters,
            String asac) {
        return request(true, feature, api, version, parameters, asac);
    }

    public static Object requestInFront(String feature, String api, String version,
            HashMap<String, String> parameters, String asac) {
        return request(false, feature, api, version, parameters, asac);
    }

    private static Object request(boolean waitForFront, String feature, String api, String version,
            HashMap<String, String> parameters, String asac) {
        long signInDeadline = 0;
        int connectionFailures = 0;
        while (true) {
            Object response = requestOnce(waitForFront, feature, api, version, parameters, asac);
            long delay;
            if (sessionRefused) {
                return response;
            }
            if (response == RequestFailure.SIGN_IN_NEEDED) {
                long now = SystemClock.elapsedRealtime();
                if (signInDeadline == 0) {
                    signInDeadline = now + SIGN_IN_WAIT_MS;
                } else if (now >= signInDeadline) {
                    sessionRefused = true;
                    return response;
                }
                delay = SIGN_IN_RETRY_DELAY_MS;
            } else if (response == RequestFailure.CONNECTION) {
                connectionFailures++;
                if (connectionFailures >= ATTEMPTS) {
                    return response;
                }
                delay = RETRY_DELAY_MS * connectionFailures;
            } else {
                return response;
            }
            try {
                Thread.sleep(delay);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return RequestFailure.CONNECTION;
            }
        }
    }

    public static Object requestOnce(String feature, String api, String version, HashMap<String, String> parameters,
            String asac) {
        return requestOnce(true, feature, api, version, parameters, asac);
    }

    public static Object requestOnceInFront(String feature, String api, String version,
            HashMap<String, String> parameters, String asac) {
        return requestOnce(false, feature, api, version, parameters, asac);
    }

    private static Object requestOnce(boolean waitForFront, String feature, String api, String version,
            HashMap<String, String> parameters, String asac) {
        if (sessionRefused) {
            return RequestFailure.SIGN_IN_NEEDED;
        }
        if (waitForFront && !awaitForeground()) {
            return RequestFailure.IN_BACKGROUND;
        }
        if (!waitForFront && !awaitReturnGrace()) {
            return RequestFailure.PAUSED;
        }
        if (!PatchSettings.isEnabled(feature)) {
            return RequestFailure.TURNED_OFF;
        }
        Object response = send(api, version, parameters, asac);
        if (sessionRefused) {
            return RequestFailure.SIGN_IN_NEEDED;
        }
        if (response instanceof Exception) {
            Log.w(PatchSettings.LOG_TAG, "Request " + api + " failed with " + response.getClass().getName());
            if (signInNeeded(response)) {
                return RequestFailure.SIGN_IN_NEEDED;
            }
            return SCENE_NOT_FOUND_CODE.equals(serverErrorCode(response)) ? RequestFailure.SCENE_NOT_FOUND
                    : RequestFailure.CONNECTION;
        }
        return (response != null) ? response : RequestFailure.CONNECTION;
    }

    public static void stopWhenSessionRefused(String returnCode) {
        if (returnCode != null && SESSION_REFUSED_CODES.contains(returnCode)) {
            Log.w(PatchSettings.LOG_TAG,
                    "Reward requests stopped until the next app start, return code " + returnCode);
            sessionRefused = true;
        }
    }

    public static boolean awaitForeground() {
        if (inForeground()) {
            return true;
        }
        Log.i(PatchSettings.LOG_TAG, "Reward requests wait until the app is back in front");
        if (pollForeground(FOREGROUND_WAIT_MS, FOREGROUND_POLL_MS)) {
            return true;
        }
        Log.i(PatchSettings.LOG_TAG, "Reward requests stopped, the app stayed in the background");
        return false;
    }

    private static boolean awaitReturnGrace() {
        return inForeground() || pollForeground(FOREGROUND_GRACE_MS, FOREGROUND_GRACE_POLL_MS);
    }

    private static boolean pollForeground(long limitMs, long pollMs) {
        for (long waited = 0; waited < limitMs; waited += pollMs) {
            try {
                Thread.sleep(pollMs);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return false;
            }
            if (inForeground()) {
                return true;
            }
        }
        return false;
    }

    static boolean inForeground() {
        ActivityManager.RunningAppProcessInfo state = new ActivityManager.RunningAppProcessInfo();
        ActivityManager.getMyMemoryState(state);
        return state.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND;
    }

    private static Object send(String api, String version, HashMap<String, String> parameters, String asac) {
        return null;
    }

    private static boolean signInNeeded(Object failure) {
        return false;
    }

    private static String serverErrorCode(Object failure) {
        return null;
    }

    public static String languageAndCountry() {
        return null;
    }

    public static String currency() {
        return null;
    }

}
