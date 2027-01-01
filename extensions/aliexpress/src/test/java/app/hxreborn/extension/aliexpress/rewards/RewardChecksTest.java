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

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Looper;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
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
public class RewardChecksTest {

    private final AtomicInteger runs = new AtomicInteger();

    private final RewardChecks checks = new RewardChecks(Runnable::run, this.runs::incrementAndGet);

    private static SharedPreferences preferences() {
        return RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    private static void passTime(long millis) {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(millis));
    }

    private static void passMinutes(int minutes) {
        passTime(Duration.ofMinutes(minutes).toMillis());
    }

    @Before
    public void initializePreferences() {
        preferences().edit().clear().commit();
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
    }

    @After
    public void leaveAndClearPreferences() {
        this.checks.onActivityStopped(null);
        preferences().edit().clear().commit();
    }

    @Test
    public void startRunsTheCollectorOnce() {
        this.checks.onActivityStarted(null);
        passMinutes(60);

        Assert.assertEquals(1, this.runs.get());
    }

    @Test
    public void quickSwitchesAddNoRun() {
        this.checks.onActivityStarted(null);

        for (int switches = 0; switches < 3; switches++) {
            this.checks.onActivityStopped(null);
            passTime(1000);
            this.checks.onActivityStarted(null);
        }

        Assert.assertEquals(1, this.runs.get());
    }

    @Test
    public void returnAfterTheGapRunsOnce() {
        this.checks.onActivityStarted(null);
        this.checks.onActivityStopped(null);
        passTime(RewardChecks.MIN_RETURN_GAP_MS);

        this.checks.onActivityStarted(null);

        Assert.assertEquals(2, this.runs.get());
    }

    @Test
    public void movingBetweenScreensIsNoReturn() {
        this.checks.onActivityStarted(null);
        passTime(RewardChecks.MIN_RETURN_GAP_MS);

        this.checks.onActivityStarted(new Activity());
        this.checks.onActivityStopped(null);

        Assert.assertEquals(1, this.runs.get());
    }

    @Test
    public void stopOfAnUnseenScreenKeepsTheTimer() {
        PatchSettings.setRewardCheckMinutes(1);
        this.checks.onActivityStarted(null);
        this.checks.onActivityStopped(new Activity());

        passMinutes(1);

        Assert.assertEquals(2, this.runs.get());
    }

    @Test
    public void eachTimerChoiceRunsAtItsInterval() {
        for (int minutes : new int[] { 15, 5, 1 }) {
            PatchSettings.setRewardCheckMinutes(minutes);
            this.runs.set(0);
            RewardChecks timed = new RewardChecks(Runnable::run, this.runs::incrementAndGet);
            timed.onActivityStarted(null);

            passTime(Duration.ofMinutes(minutes).toMillis() - 1);
            Assert.assertEquals(1, this.runs.get());
            passTime(1);
            Assert.assertEquals(2, this.runs.get());
            passMinutes(minutes);
            Assert.assertEquals(3, this.runs.get());

            timed.onActivityStopped(null);
        }
    }

    @Test
    public void defaultChoiceNeverPolls() {
        this.checks.onActivityStarted(null);
        passMinutes(24 * 60);

        Assert.assertEquals(1, this.runs.get());
    }

    @Test
    public void backgroundDoesNotPoll() {
        PatchSettings.setRewardCheckMinutes(1);
        this.checks.onActivityStarted(null);
        this.checks.onActivityStopped(null);

        passMinutes(10);

        Assert.assertEquals(1, this.runs.get());
    }

    @Test
    public void choiceChangedWhileOpenReschedules() {
        preferences().registerOnSharedPreferenceChangeListener(this.checks);
        this.checks.onActivityStarted(null);

        PatchSettings.setRewardCheckMinutes(1);
        passMinutes(1);
        Assert.assertEquals(2, this.runs.get());

        PatchSettings.setRewardCheckMinutes(PatchSettings.CHECK_ON_RETURN);
        passMinutes(10);
        Assert.assertEquals(2, this.runs.get());
        preferences().unregisterOnSharedPreferenceChangeListener(this.checks);
    }

    @Test
    public void rewardSwitchedOnWhileOpenRunsAtOnce() {
        preferences().registerOnSharedPreferenceChangeListener(this.checks);
        this.checks.onActivityStarted(null);

        PatchSettings.setEnabled(AppliedPatches.USE_DAILY_SPIN, true);
        PatchSettings.setEnabled(AppliedPatches.COLLECT_DAILY_COINS, true);
        Assert.assertEquals(3, this.runs.get());

        PatchSettings.setEnabled(AppliedPatches.USE_DAILY_SPIN, false);
        PatchSettings.setEnabled(AppliedPatches.DISABLE_ANALYTICS, true);
        PatchSettings.saveLastResult(AppliedPatches.USE_DAILY_SPIN, "Won 1 game point", true);
        Assert.assertEquals(3, this.runs.get());
        preferences().unregisterOnSharedPreferenceChangeListener(this.checks);
    }

    @Test
    public void runStillInProgressIsNotStartedTwice() {
        List<Runnable> queued = new ArrayList<>();
        RewardChecks slow = new RewardChecks(queued::add, this.runs::incrementAndGet);
        slow.onActivityStarted(null);
        slow.onActivityStopped(null);
        passTime(RewardChecks.MIN_RETURN_GAP_MS);

        slow.onActivityStarted(null);
        Assert.assertEquals(1, queued.size());

        queued.get(0).run();
        slow.onActivityStopped(null);
        passTime(RewardChecks.MIN_RETURN_GAP_MS);
        slow.onActivityStarted(null);
        Assert.assertEquals(2, queued.size());
    }

    @Test
    public void failedRunReleasesTheGuard() {
        RewardChecks failing = new RewardChecks(Runnable::run, () -> {
            this.runs.incrementAndGet();
            throw new IllegalStateException("collector failed");
        });
        Assert.assertThrows(IllegalStateException.class, () -> failing.onActivityStarted(null));
        failing.onActivityStopped(null);
        passTime(RewardChecks.MIN_RETURN_GAP_MS);

        Assert.assertThrows(IllegalStateException.class, () -> failing.onActivityStarted(null));

        Assert.assertEquals(2, this.runs.get());
    }

}
