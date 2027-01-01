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
package app.hxreborn.extension.aliexpress.coins;

import java.util.List;
import java.util.Map;

import android.app.ActivityManager;
import android.os.Looper;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.aliexpress.rewards.FakeRewardRequests;
import app.hxreborn.extension.aliexpress.settings.AppliedPatches;
import app.hxreborn.extension.aliexpress.settings.FakeHostStyle;
import app.hxreborn.extension.aliexpress.settings.PatchesSettingsDialogTest;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE,
        shadows = { FakeHostStyle.class, PatchesSettingsDialogTest.AllPatches.class, FakeRewardRequests.class })
public class DailyCoinsTest {

    private static final long SIGN_TIME_MILLIS = 1796254767930L;

    private static final String SIGN_API = "mtop.aliexpress.coin.channel.sign.execute";

    private static final String TASK_LIST_API = "mtop.aliexpress.interactive.task.delivery.query";

    private static final String COMPLETE_API = "mtop.aliexpress.interactive.task.process.complete";

    private static final String ALREADY_SIGNED = "{\"todayAlreadySign\":true}";

    private static final String COMPLETED = "{\"result\":{\"completeSuccess\":true,\"interestIssueResultMap\":"
            + "{\"coins\":{\"issueHandleResult\":true,\"interestNum\":1}}}}";

    private static final String REJECTED = "{\"result\":{\"completeSuccess\":false}}";

    private static final long THREAD_TIMEOUT_MS = 30000;

    private static final long PAUSE_POLL_MS = 50;

    @Before
    public void turnOnDailyCoins() {
        FakeRewardRequests.start(AppliedPatches.COLLECT_DAILY_COINS);
    }

    @Test
    public void checkInParametersMatchTheCoinsPage() {
        Map<String, String> parameters = DailyCoins.checkInParameters(SIGN_TIME_MILLIS);

        Assert.assertEquals("productSignInCoinChannel", parameters.get("playCode"));
        Assert.assertEquals("1796254767930", parameters.get("signTimeMills"));
        Assert.assertEquals("2E2280406IM61M8MG1F2FB", parameters.get("asac"));
        Assert.assertEquals(3, parameters.size());
    }

    private static String openTasks(String... instanceIds) {
        StringBuilder materials = new StringBuilder();
        for (String instanceId : instanceIds) {
            materials.append((materials.length() > 0) ? "," : "")
                .append("{\"type\":15,\"behaviorConfig\":\"{}\",\"timesLimit\":1,\"timesJoined\":0,")
                .append("\"taskInstanceId\":\"")
                .append(instanceId)
                .append("\"}");
        }
        return "{\"result\":[{\"materials\":[" + materials + "]}]}";
    }

    private static void checkInAndAwaitBrowseTasks() throws InterruptedException {
        DailyCoins.checkIn();
        awaitBrowseTasks();
    }

    private static void awaitBrowseTasks() throws InterruptedException {
        for (Thread thread : Thread.getAllStackTraces().keySet()) {
            if ("hxBrowseTasks".equals(thread.getName())) {
                thread.join(THREAD_TIMEOUT_MS);
                Assert.assertFalse(thread.isAlive());
            }
        }
    }

    @Test
    public void coinsAndBrowseTasksConfirmedTodaySendNothing() throws InterruptedException {
        PatchSettings.saveLastResult(AppliedPatches.COLLECT_DAILY_COINS, "Collected", true);
        PatchSettings.saveLastResult(AppliedPatches.BROWSE_TASKS, "Collected", true);

        checkInAndAwaitBrowseTasks();

        Assert.assertEquals(List.of(), FakeRewardRequests.apis());
    }

    @Test
    public void failedCheckInIsTriedAgainUntilConfirmed() throws InterruptedException {
        PatchSettings.saveLastResult(AppliedPatches.BROWSE_TASKS, "Collected", true);
        checkInAndAwaitBrowseTasks();
        FakeRewardRequests.reply(SIGN_API, ALREADY_SIGNED);

        checkInAndAwaitBrowseTasks();
        checkInAndAwaitBrowseTasks();

        Assert.assertEquals(List.of(SIGN_API, SIGN_API), FakeRewardRequests.apis());
    }

    @Test
    public void checkInConfirmedOnAnEarlierDayIsSentAgain() throws InterruptedException {
        PatchSettings.saveLastResult(AppliedPatches.BROWSE_TASKS, "Collected", true);
        FakeRewardRequests.confirmedDaysAgo(AppliedPatches.COLLECT_DAILY_COINS, 2);
        FakeRewardRequests.reply(SIGN_API, ALREADY_SIGNED);

        checkInAndAwaitBrowseTasks();

        Assert.assertEquals(List.of(SIGN_API), FakeRewardRequests.apis());
    }

    @Test
    public void rerunAfterAFailedTaskCompletesOnlyTheOpenOnes() throws InterruptedException {
        PatchSettings.saveLastResult(AppliedPatches.COLLECT_DAILY_COINS, "Collected", true);
        FakeRewardRequests.reply(TASK_LIST_API, openTasks("first", "second"), openTasks("second"), openTasks());
        FakeRewardRequests.reply(COMPLETE_API, COMPLETED, REJECTED, COMPLETED);

        checkInAndAwaitBrowseTasks();
        checkInAndAwaitBrowseTasks();
        checkInAndAwaitBrowseTasks();

        Assert.assertEquals(List.of("first", "second", "second"), FakeRewardRequests.sentValues("taskInstanceId"));
        Assert.assertEquals(
                List.of(TASK_LIST_API, COMPLETE_API, COMPLETE_API, TASK_LIST_API, COMPLETE_API, TASK_LIST_API),
                FakeRewardRequests.apis());
    }

    @Test
    public void pausedBrowseTasksResumeAfterTheReturnWithoutASecondCheckIn() throws InterruptedException {
        PatchSettings.saveLastResult(AppliedPatches.COLLECT_DAILY_COINS, "Collected", true);
        FakeRewardRequests.reply(TASK_LIST_API, openTasks("first", "second"), openTasks("second"), openTasks());
        FakeRewardRequests.reply(COMPLETE_API, COMPLETED);
        FakeRewardRequests.onSend(COMPLETE_API,
                () -> FakeRewardRequests.setImportance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_CACHED));
        DailyCoins.checkIn();
        long deadline = System.nanoTime() + THREAD_TIMEOUT_MS * 1000000;
        while (!String.valueOf(PatchSettings.lastResult(AppliedPatches.BROWSE_TASKS)).contains("Paused")) {
            Assert.assertTrue(System.nanoTime() < deadline);
            Thread.sleep(PAUSE_POLL_MS);
        }

        FakeRewardRequests.setImportance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND);
        checkInAndAwaitBrowseTasks();

        Assert.assertEquals(List.of("first", "second"), FakeRewardRequests.sentValues("taskInstanceId"));
        Assert.assertFalse(FakeRewardRequests.apis().contains(SIGN_API));
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        Assert.assertEquals(1, ShadowToast.shownToastCount());
        Assert.assertEquals("Browse tasks: 2 " + DailyCoins.COINS_EMOJI, ShadowToast.getTextOfLatestToast());
        Assert.assertTrue(PatchSettings.confirmedToday(AppliedPatches.BROWSE_TASKS));
    }

}
