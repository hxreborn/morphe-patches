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
package app.hxreborn.extension.aliexpress.rewards;

import java.util.Collections;
import java.util.HashMap;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Process;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.aliexpress.settings.AppliedPatches;
import app.hxreborn.extension.aliexpress.settings.FakeHostStyle;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE, shadows = FakeHostStyle.class)
public class RewardRequestsTest {

    @After
    public void clearPreferences() {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    private static void setImportance(int importance) {
        ActivityManager.RunningAppProcessInfo process = new ActivityManager.RunningAppProcessInfo();
        process.pid = Process.myPid();
        process.importance = importance;
        ActivityManager activityManager = (ActivityManager) RuntimeEnvironment.getApplication()
            .getSystemService(Context.ACTIVITY_SERVICE);
        Shadows.shadowOf(activityManager).setProcesses(Collections.singletonList(process));
    }

    @Test
    public void appOnScreenIsInForeground() {
        setImportance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND);

        Assert.assertTrue(RewardRequests.inForeground());
    }

    @Test
    public void appBehindAnotherAppIsNotInForeground() {
        setImportance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_CACHED);

        Assert.assertFalse(RewardRequests.inForeground());
    }

    @Test
    public void appWithOnlyAServiceRunningIsNotInForeground() {
        setImportance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_SERVICE);

        Assert.assertFalse(RewardRequests.inForeground());
    }

    @Test
    public void rewardSwitchedOffSendsNothing() {
        setImportance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND);
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        PatchSettings.setEnabled(AppliedPatches.COLLECT_DAILY_COINS, false);
        Assert.assertEquals(RequestFailure.TURNED_OFF,
                RewardRequests.requestOnce(AppliedPatches.COLLECT_DAILY_COINS, "api", "1.0", new HashMap<>(), ""));

        PatchSettings.setEnabled(AppliedPatches.COLLECT_DAILY_COINS, true);
        Assert.assertEquals(RequestFailure.CONNECTION,
                RewardRequests.requestOnce(AppliedPatches.COLLECT_DAILY_COINS, "api", "1.0", new HashMap<>(), ""));
    }

    @Test
    public void browseRequestInTheBackgroundPausesAfterTheReturnGrace() {
        setImportance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_CACHED);
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(AppliedPatches.COLLECT_DAILY_COINS, true);

        Object response = RewardRequests.requestInFront(AppliedPatches.COLLECT_DAILY_COINS, "api", "1.0",
                new HashMap<>(), "");

        Assert.assertEquals(RequestFailure.PAUSED, response);
    }

    @Test
    public void browseRequestInFrontStillHonoursTheSwitch() {
        setImportance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND);
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(AppliedPatches.COLLECT_DAILY_COINS, false);

        Assert.assertEquals(RequestFailure.TURNED_OFF, RewardRequests.requestOnceInFront(
                AppliedPatches.COLLECT_DAILY_COINS, "api", "1.0", new HashMap<>(), ""));
    }

    @Test
    public void stopSummariesAreRecognized() {
        Assert.assertTrue(RequestFailure.isStop(RequestFailure.TURNED_OFF.summary));
        Assert.assertTrue(RequestFailure.isStop(RequestFailure.IN_BACKGROUND.summary));
        Assert.assertTrue(RequestFailure.isStop(RequestFailure.PAUSED.summary));
        Assert.assertFalse(RequestFailure.isStop(RequestFailure.SIGN_IN_NEEDED.summary));
    }

}
