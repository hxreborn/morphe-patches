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
package app.hxreborn.extension.aliexpress.spin;

import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class SpinResponsesTest {

    private static final String HOME_WITH_SPIN = "{\"result\":{\"lotteryDTO\":{\"canLottery\":true,"
            + "\"lotteryConfigs\":[{\"prizeAmount\":300,\"prizeId\":1652001,"
            + "\"prizeName\":\"game.record.game.points\"},{\"prizeAmount\":1,\"prizeId\":77,"
            + "\"prizeName\":\"game.record.coupon\"}]}}}";

    private static final String HOME_WITHOUT_SPIN = "{\"result\":{\"lotteryDTO\":{\"canLottery\":false}}}";

    @Test
    public void homeWithCanLotteryOffersASpin() {
        Assert.assertTrue(SpinResponses.spinAvailable(SpinResponses.result(HOME_WITH_SPIN)));
    }

    @Test
    public void homeWithoutCanLotteryOffersNoSpin() {
        Assert.assertFalse(SpinResponses.spinAvailable(SpinResponses.result(HOME_WITHOUT_SPIN)));
        Assert.assertFalse(SpinResponses.spinAvailable(SpinResponses.result("{\"result\":{}}")));
    }

    @Test
    public void missingOrMalformedResponseHasNoResult() {
        Assert.assertNull(SpinResponses.result(null));
        Assert.assertNull(SpinResponses.result("not json"));
        Assert.assertNull(SpinResponses.result("{\"retry\":false}"));
    }

    @Test
    public void gamePointsPrizeNamesItsAmount() {
        JSONObject prize = SpinResponses.result("{\"result\":{\"prizeId\":1652001,\"prizeAmount\":300}}");

        Assert.assertEquals("Won 300 game points",
                SpinResponses.prizeSummary(SpinResponses.result(HOME_WITH_SPIN), prize));
    }

    @Test
    public void singleGamePointIsSingular() {
        JSONObject prize = SpinResponses.result("{\"result\":{\"prizeId\":1652001,\"prizeAmount\":1}}");

        Assert.assertEquals("Won 1 game point",
                SpinResponses.prizeSummary(SpinResponses.result(HOME_WITH_SPIN), prize));
    }

    @Test
    public void otherPrizeIsNotCalledGamePoints() {
        JSONObject prize = SpinResponses.result("{\"result\":{\"prizeId\":77,\"prizeAmount\":1}}");

        Assert.assertEquals(SpinResponses.WON_A_PRIZE,
                SpinResponses.prizeSummary(SpinResponses.result(HOME_WITH_SPIN), prize));
        Assert.assertEquals(SpinResponses.WON_A_PRIZE,
                SpinResponses.prizeSummary(SpinResponses.result(HOME_WITHOUT_SPIN), prize));
    }

    @Test
    public void resultWithoutPrizeIsNotConfirmed() {
        Assert.assertEquals(SpinResponses.NOT_CONFIRMED, SpinResponses
            .prizeSummary(SpinResponses.result(HOME_WITH_SPIN), SpinResponses.result("{\"result\":{}}")));
    }

    @Test
    public void onlyWonResultsArePrizes() {
        Assert.assertTrue(SpinResponses.isPrize("Won 1 game point"));
        Assert.assertTrue(SpinResponses.isPrize(SpinResponses.WON_A_PRIZE));
        Assert.assertFalse(SpinResponses.isPrize(SpinResponses.NOT_CONFIRMED));
    }

}
