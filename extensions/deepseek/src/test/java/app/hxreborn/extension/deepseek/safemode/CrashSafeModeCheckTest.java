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
package app.hxreborn.extension.deepseek.safemode;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;

import android.app.ActivityManager;
import android.app.Application;
import android.app.ApplicationExitInfo;
import android.content.Context;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowActivityManager;

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public final class CrashSafeModeCheckTest {

    private static final int PID = 4242;

    private static final long ONE_MINUTE_MS = 60000L;

    private static final String SECONDARY_PROCESS = ":push";

    @Before
    public void forgetEarlierChecks() throws ReflectiveOperationException {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
        resetFlags();
    }

    @After
    public void restoreFlags() throws ReflectiveOperationException {
        resetFlags();
        PatchSettings.resetToDefaults();
    }

    @Test
    public void pauseWhenTheNewestExitIsACrash() {
        Application application = RuntimeEnvironment.getApplication();
        recordExit(application, ApplicationExitInfo.REASON_CRASH);

        CrashSafeMode.check(application);

        Assert.assertTrue(PatchSettings.paused());
    }

    @Test
    public void keepPatchesWhenTheNewestExitIsASelfExit() {
        Application application = RuntimeEnvironment.getApplication();
        recordExit(application, ApplicationExitInfo.REASON_EXIT_SELF);

        CrashSafeMode.check(application);

        Assert.assertFalse(PatchSettings.paused());
    }

    @Test
    public void keepPatchesWhenTheCrashIsOlderThanTheWindow() {
        Application application = RuntimeEnvironment.getApplication();
        recordExit(application, ApplicationExitInfo.REASON_CRASH,
                System.currentTimeMillis() - CrashSafeMode.WINDOW_MS - ONE_MINUTE_MS);

        CrashSafeMode.check(application);

        Assert.assertFalse(PatchSettings.paused());
    }

    @Test
    public void keepPatchesWhenOnlyAnotherProcessCrashed() {
        Application application = RuntimeEnvironment.getApplication();
        recordExit(application, application.getPackageName() + SECONDARY_PROCESS, PID + 1,
                ApplicationExitInfo.REASON_CRASH, System.currentTimeMillis());

        CrashSafeMode.check(application);

        Assert.assertFalse(PatchSettings.paused());
    }

    @Test
    public void pauseWhenTheMainProcessCrashBehindANewerOtherExit() {
        Application application = RuntimeEnvironment.getApplication();
        long now = System.currentTimeMillis();
        recordExit(application, application.getPackageName(), PID, ApplicationExitInfo.REASON_CRASH,
                now - ONE_MINUTE_MS);
        recordExit(application, application.getPackageName() + SECONDARY_PROCESS, PID + 1,
                ApplicationExitInfo.REASON_EXIT_SELF, now);

        CrashSafeMode.check(application);

        Assert.assertTrue(PatchSettings.paused());
    }

    @Test
    public void keepPatchesWhenNoExitIsRecorded() {
        CrashSafeMode.check(RuntimeEnvironment.getApplication());

        Assert.assertFalse(PatchSettings.paused());
    }

    @Test
    public void keepPatchesWhenTheSwitchIsOff() {
        Application application = RuntimeEnvironment.getApplication();
        PatchSettings.setEnabled(PatchSettings.PAUSE_PATCHES_AFTER_CRASH, false);
        recordExit(application, ApplicationExitInfo.REASON_CRASH);

        CrashSafeMode.check(application);

        Assert.assertFalse(PatchSettings.paused());
    }

    @Test
    public void decideOnlyOncePerProcess() {
        Application application = RuntimeEnvironment.getApplication();

        CrashSafeMode.check(application);
        recordExit(application, ApplicationExitInfo.REASON_CRASH);
        CrashSafeMode.check(application);

        Assert.assertFalse(PatchSettings.paused());
    }

    @Test
    public void decideOnceWhenTheSwitchIsOffAtLaunch() {
        Application application = RuntimeEnvironment.getApplication();
        PatchSettings.setEnabled(PatchSettings.PAUSE_PATCHES_AFTER_CRASH, false);
        CrashSafeMode.check(application);

        PatchSettings.setEnabled(PatchSettings.PAUSE_PATCHES_AFTER_CRASH, true);
        recordExit(application, ApplicationExitInfo.REASON_CRASH);
        CrashSafeMode.check(application);

        Assert.assertFalse(PatchSettings.paused());
    }

    private static void recordExit(Context context, int reason) {
        recordExit(context, reason, System.currentTimeMillis());
    }

    private static void recordExit(Context context, int reason, long timestamp) {
        recordExit(context, context.getPackageName(), PID, reason, timestamp);
    }

    private static void recordExit(Context context, String processName, int pid, int reason, long timestamp) {
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        ApplicationExitInfo exit = ShadowActivityManager.ApplicationExitInfoBuilder.newBuilder()
            .setProcessName(processName)
            .setPid(pid)
            .setReason(reason)
            .setTimestamp(timestamp)
            .build();
        Shadow.<ShadowActivityManager>extract(manager).addApplicationExitInfo(exit);
    }

    private static void resetFlags() throws ReflectiveOperationException {
        Field checked = CrashSafeMode.class.getDeclaredField("CHECKED");
        checked.setAccessible(true);
        ((AtomicBoolean) checked.get(null)).set(false);
        Field paused = PatchSettings.class.getDeclaredField("paused");
        paused.setAccessible(true);
        paused.setBoolean(null, false);
    }

}
