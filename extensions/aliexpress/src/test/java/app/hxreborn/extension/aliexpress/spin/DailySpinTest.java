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
package app.hxreborn.extension.aliexpress.spin;

import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.aliexpress.PatchSettings;
import app.hxreborn.extension.aliexpress.rewards.FakeRewardRequests;
import app.hxreborn.extension.aliexpress.settings.AppliedPatches;
import app.hxreborn.extension.aliexpress.settings.FakeHostStyle;
import app.hxreborn.extension.aliexpress.settings.PatchesSettingsDialogTest;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE,
        shadows = { FakeHostStyle.class, PatchesSettingsDialogTest.AllPatches.class, FakeRewardRequests.class })
public class DailySpinTest {

    private static final String ASAC = "2E248307SAK521T42BMOEB";

    private static final String HOME_API = "mtop.aliexpress.interactive.gamecenter.queryhome";

    private static final String SPIN_API = "mtop.aliexpress.interactive.gamecenter.lottery";

    private static final String SPIN_OPEN = "{\"result\":{\"lotteryDTO\":{\"canLottery\":true}}}";

    private static final String SPIN_USED = "{\"result\":{\"lotteryDTO\":{\"canLottery\":false}}}";

    @Before
    public void turnOnDailySpin() {
        FakeRewardRequests.start(AppliedPatches.USE_DAILY_SPIN);
    }

    @Test
    public void parametersMatchThePlayAndEarnPage() {
        Map<String, String> parameters = DailySpin.parameters("en_ES", "EUR", ASAC);

        Assert.assertEquals("GAME_CENTER_NEW_1.0", parameters.get("playCode"));
        Assert.assertEquals("en", parameters.get("lang"));
        Assert.assertEquals("ES", parameters.get("country"));
        Assert.assertEquals("EUR", parameters.get("currency"));
        Assert.assertEquals(ASAC, parameters.get("asac"));
        Assert.assertEquals(5, parameters.size());
    }

    @Test
    public void unknownLanguageOrCurrencyBuildsNoRequest() {
        Assert.assertNull(DailySpin.parameters(null, "EUR", ASAC));
        Assert.assertNull(DailySpin.parameters("en_ES", null, ASAC));
        Assert.assertNull(DailySpin.parameters("en", "EUR", ASAC));
    }

    @Test
    public void spinConfirmedTodaySendsNothing() {
        PatchSettings.saveLastResult(AppliedPatches.USE_DAILY_SPIN, DailySpin.NO_SPIN_LEFT, true);

        DailySpin.spin();

        Assert.assertEquals(List.of(), FakeRewardRequests.apis());
    }

    @Test
    public void failedSpinIsTriedAgainUntilConfirmed() {
        DailySpin.spin();
        FakeRewardRequests.reply(HOME_API, SPIN_USED);

        DailySpin.spin();
        DailySpin.spin();

        Assert.assertEquals(List.of(HOME_API, HOME_API), FakeRewardRequests.apis());
    }

    @Test
    public void spinConfirmedOnAnEarlierDayIsSentAgain() {
        FakeRewardRequests.confirmedDaysAgo(AppliedPatches.USE_DAILY_SPIN, 2);

        DailySpin.spin();

        Assert.assertEquals(List.of(HOME_API), FakeRewardRequests.apis());
    }

    @Test
    public void lostSpinAnswerAsksBeforeSpinningAgain() {
        FakeRewardRequests.reply(HOME_API, SPIN_OPEN, SPIN_USED);
        FakeRewardRequests.reply(SPIN_API, new Exception("answer lost"));

        DailySpin.spin();
        DailySpin.spin();

        Assert.assertEquals(List.of(HOME_API, SPIN_API, HOME_API), FakeRewardRequests.apis());
    }

}
