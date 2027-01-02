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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Process;
import android.text.format.DateUtils;

import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.util.ReflectionHelpers;

import app.hxreborn.extension.aliexpress.PatchSettings;

@Implements(value = RewardRequests.class, isInAndroidSdk = false)
public final class FakeRewardRequests {

    private static final String UNEXPECTED_REPLY = "unexpected";

    private static final List<String> apis = Collections.synchronizedList(new ArrayList<>());

    private static final List<Map<String, String>> sentParameters = Collections.synchronizedList(new ArrayList<>());

    private static final Map<String, Deque<Object>> replies = new HashMap<>();

    private static final Map<String, Runnable> actions = new HashMap<>();

    public static void start(String... enabledKeys) {
        apis.clear();
        sentParameters.clear();
        replies.clear();
        actions.clear();
        clearSessionRefusal();
        Context application = RuntimeEnvironment.getApplication();
        application.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();
        PackageInfo info = new PackageInfo();
        info.packageName = application.getPackageName();
        info.versionName = "8.182.2";
        Shadows.shadowOf(application.getPackageManager()).installPackage(info);
        PatchSettings.initialize(application);
        for (String key : enabledKeys) {
            PatchSettings.setEnabled(key, true);
        }
        setImportance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND);
    }

    public static void clearSessionRefusal() {
        ReflectionHelpers.setStaticField(RewardRequests.class, "sessionRefused", false);
    }

    public static void setImportance(int importance) {
        ActivityManager.RunningAppProcessInfo process = new ActivityManager.RunningAppProcessInfo();
        process.pid = Process.myPid();
        process.importance = importance;
        ActivityManager activityManager = (ActivityManager) RuntimeEnvironment.getApplication()
            .getSystemService(Context.ACTIVITY_SERVICE);
        Shadows.shadowOf(activityManager).setProcesses(Collections.singletonList(process));
    }

    public static void confirmedDaysAgo(String key, int days) {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(key + ".confirmed_time", System.currentTimeMillis() - days * DateUtils.DAY_IN_MILLIS)
            .commit();
    }

    public static void reply(String api, Object... answers) {
        replies.put(api, new ArrayDeque<>(Arrays.asList(answers)));
    }

    public static void onSend(String api, Runnable action) {
        actions.put(api, action);
    }

    public static List<String> apis() {
        return new ArrayList<>(apis);
    }

    public static List<String> sentValues(String parameter) {
        List<String> values = new ArrayList<>();
        synchronized (sentParameters) {
            for (Map<String, String> parameters : sentParameters) {
                String value = parameters.get(parameter);
                if (value != null) {
                    values.add(value);
                }
            }
        }
        return values;
    }

    @Implementation
    protected static Object send(String api, String version, HashMap<String, String> parameters, String asac) {
        apis.add(api);
        sentParameters.add(new HashMap<>(parameters));
        Runnable action = actions.remove(api);
        if (action != null) {
            action.run();
        }
        Deque<Object> answers = replies.get(api);
        if (answers == null) {
            return UNEXPECTED_REPLY;
        }
        return (answers.size() > 1) ? answers.poll() : answers.peek();
    }

    @Implementation
    protected static String languageAndCountry() {
        return "en_ES";
    }

    @Implementation
    protected static String currency() {
        return "EUR";
    }

}
