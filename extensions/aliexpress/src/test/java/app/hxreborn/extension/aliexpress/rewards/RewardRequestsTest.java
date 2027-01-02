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

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;

import android.app.ActivityManager;
import android.content.Context;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.aliexpress.settings.AppliedPatches;
import app.hxreborn.extension.aliexpress.settings.FakeHostStyle;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE, shadows = FakeHostStyle.class)
public class RewardRequestsTest {

    private static final String CHECK_IN_API = "mtop.aliexpress.coin.channel.sign.execute";

    private static final String SPIN_API = "spin";

    private static final String SESSION_EXPIRED_REPLY = "{\"api\":\"mtop.aliexpress.coin.channel.sign.execute\","
            + "\"data\":{},\"ret\":[\"FAIL_SYS_SESSION_EXPIRED::Session过期\"],\"v\":\"1.0\"}";

    private static final String CAPTCHA_REPLY = "{\"ret\":[\"FAIL_SYS_USER_VALIDATE::哎哟喂,被挤爆啦,请稍后重试!\"],\"data\":{}}";

    private static final String UNDELIVERED_REPLY = "{\"ret\":[\"ANDROID_SYS_MTOP_APICALL_ASYNC_TIMEOUT::\"]}";

    private static final String BUSY_REPLY = "{\"ret\":[\"FAIL_SYS_TRAFFIC_LIMIT::\"]}";

    @After
    public void clearPreferences() {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
        FakeRewardRequests.clearSessionRefusal();
    }

    @Test
    public void appOnScreenIsInForeground() {
        FakeRewardRequests.setImportance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND);

        Assert.assertTrue(RewardRequests.inForeground());
    }

    @Test
    public void appBehindAnotherAppIsNotInForeground() {
        FakeRewardRequests.setImportance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_CACHED);

        Assert.assertFalse(RewardRequests.inForeground());
    }

    @Test
    public void appWithOnlyAServiceRunningIsNotInForeground() {
        FakeRewardRequests.setImportance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_SERVICE);

        Assert.assertFalse(RewardRequests.inForeground());
    }

    @Test
    public void rewardSwitchedOffSendsNothing() {
        FakeRewardRequests.setImportance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND);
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
        FakeRewardRequests.setImportance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_CACHED);
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(AppliedPatches.COLLECT_DAILY_COINS, true);

        Object response = RewardRequests.requestInFront(AppliedPatches.COLLECT_DAILY_COINS, "api", "1.0",
                new HashMap<>(), "");

        Assert.assertEquals(RequestFailure.PAUSED, response);
    }

    @Test
    public void browseRequestInFrontStillHonoursTheSwitch() {
        FakeRewardRequests.setImportance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND);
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

    @Test
    @Config(shadows = { FakeHostStyle.class, FakeRewardRequests.class })
    public void expiredSessionStopsEveryRewardAfterOneRequest() throws JSONException {
        assertStopsAfterOneRequest(SESSION_EXPIRED_REPLY);
    }

    @Test
    @Config(shadows = { FakeHostStyle.class, FakeRewardRequests.class })
    public void captchaStopsEveryRewardAfterOneRequest() throws JSONException {
        assertStopsAfterOneRequest(CAPTCHA_REPLY);
    }

    @Test
    @Config(shadows = { FakeHostStyle.class, FakeRewardRequests.class })
    public void undeliveredReplyStopsEveryRewardAfterOneRequest() throws JSONException {
        assertStopsAfterOneRequest(UNDELIVERED_REPLY);
    }

    @Test
    @Config(shadows = { FakeHostStyle.class, FakeRewardRequests.class })
    public void otherServerErrorLeavesLaterRequestsRunning() throws JSONException {
        prepareCheckIn(BUSY_REPLY);

        Assert.assertEquals(RequestFailure.CONNECTION, RewardRequests.requestOnce(AppliedPatches.COLLECT_DAILY_COINS,
                CHECK_IN_API, "1.0", new HashMap<>(), ""));
        Assert.assertEquals("unexpected", sendSpin());
        Assert.assertEquals(Arrays.asList(CHECK_IN_API, SPIN_API), FakeRewardRequests.apis());
    }

    private static void assertStopsAfterOneRequest(String reply) throws JSONException {
        prepareCheckIn(reply);

        Assert.assertEquals(RequestFailure.SIGN_IN_NEEDED, RewardRequests.request(AppliedPatches.COLLECT_DAILY_COINS,
                CHECK_IN_API, "1.0", new HashMap<>(), ""));
        Assert.assertEquals(RequestFailure.SIGN_IN_NEEDED, sendSpin());
        Assert.assertEquals(Collections.singletonList(CHECK_IN_API), FakeRewardRequests.apis());
    }

    private static void prepareCheckIn(String reply) throws JSONException {
        FakeRewardRequests.start(AppliedPatches.COLLECT_DAILY_COINS, AppliedPatches.USE_DAILY_SPIN);
        String returnCode = new JSONObject(reply).getJSONArray("ret").getString(0).split("::")[0];
        FakeRewardRequests.reply(CHECK_IN_API, new IllegalStateException());
        FakeRewardRequests.onSend(CHECK_IN_API, () -> RewardRequests.stopWhenSessionRefused(returnCode));
    }

    private static Object sendSpin() {
        return RewardRequests.request(AppliedPatches.USE_DAILY_SPIN, SPIN_API, "1.0", new HashMap<>(), "");
    }

}
