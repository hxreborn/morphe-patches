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

import android.os.Looper;
import android.widget.Toast;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.aliexpress.settings.AppliedPatches;
import app.hxreborn.extension.aliexpress.settings.FakeHostStyle;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE, shadows = FakeHostStyle.class)
public class RewardToastTest {

    private static final String PROBLEM = "Failed: connection or server error";

    private final RewardToast toast = new RewardToast();

    @Before
    public void startWithoutEarlierProblems() {
        FakeRewardRequests.start();
        RewardToast.forgetProblem(AppliedPatches.USE_DAILY_SPIN);
        RewardToast.forgetProblem(AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN);
    }

    private void show() {
        this.toast.show();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    @Test
    public void severalResultsShareOneShortToast() {
        this.toast.addCollected(AppliedPatches.COLLECT_DAILY_COINS, "10 coins");
        this.toast.addCollected(AppliedPatches.USE_DAILY_SPIN, "Won 1 game point");
        show();

        Assert.assertEquals(1, ShadowToast.shownToastCount());
        Assert.assertEquals("Coins: 10 coins \u00B7 Spin: Won 1 game point",
                ShadowToast.getTextOfLatestToast());
        Assert.assertEquals(Toast.LENGTH_SHORT, ShadowToast.getLatestToast().getDuration());
    }

    @Test
    public void problemsShareTheToastAndMakeItLong() {
        this.toast.addCollected(AppliedPatches.COLLECT_DAILY_COINS, "10 coins");
        this.toast.addProblem(AppliedPatches.USE_DAILY_SPIN, PROBLEM);
        this.toast.addProblem(AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN, PROBLEM);
        show();

        Assert.assertEquals(1, ShadowToast.shownToastCount());
        Assert.assertEquals("Coins: 10 coins \u00B7 Not finished: Spin, GoGo Match",
                ShadowToast.getTextOfLatestToast());
        Assert.assertEquals(Toast.LENGTH_LONG, ShadowToast.getLatestToast().getDuration());
    }

    @Test
    public void sameProblemAgainShowsNothingUntilItWasSolved() {
        this.toast.addProblem(AppliedPatches.USE_DAILY_SPIN, PROBLEM);
        show();
        this.toast.addProblem(AppliedPatches.USE_DAILY_SPIN, PROBLEM);
        show();
        Assert.assertEquals(1, ShadowToast.shownToastCount());

        RewardToast.forgetProblem(AppliedPatches.USE_DAILY_SPIN);
        this.toast.addProblem(AppliedPatches.USE_DAILY_SPIN, PROBLEM);
        show();
        Assert.assertEquals(2, ShadowToast.shownToastCount());
    }

    @Test
    public void nothingNewShowsNothing() {
        show();

        Assert.assertEquals(0, ShadowToast.shownToastCount());
    }

    @Test
    public void switchOffShowsNothingAndKeepsNothingForLater() {
        PatchSettings.setEnabled(AppliedPatches.SHOW_REWARD_MESSAGES, false);
        this.toast.addCollected(AppliedPatches.COLLECT_DAILY_COINS, "10 coins");
        show();

        PatchSettings.setEnabled(AppliedPatches.SHOW_REWARD_MESSAGES, true);
        show();

        Assert.assertEquals(0, ShadowToast.shownToastCount());
    }

}
