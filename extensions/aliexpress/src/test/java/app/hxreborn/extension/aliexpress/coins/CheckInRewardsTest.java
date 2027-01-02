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

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class CheckInRewardsTest {

    private static final String TITLE = "\"titleInfo\":{\"mainTitle\":{\"multilingualContent\":\"{0} day streak\","
            + "\"variablelist\":[\"3\"]}}";

    private static String signList(int amount, int multiple, String extra) {
        return "{\"data\":{\"signQuerySequenceNodeList\":[{\"dailySignNodeList\":["
                + "{\"calendarDayDistance\":-1,\"signResultList\":[{\"prizeInfoList\":[{\"prizeType\":\"coins\","
                + "\"prizeAmount\":99}]}]},"
                + "{\"calendarDayDistance\":0,\"signResultList\":[{\"prizeInfoList\":[{\"prizeType\":\"coupon\","
                + "\"prizeAmount\":5},{\"prizeType\":\"coins\",\"prizeAmount\":" + amount + ",\"multiple\":" + multiple
                + "}]}]}]}]" + extra + "}}";
    }

    @Test
    public void todayCoinsAreCounted() {
        Assert.assertEquals(10, CheckInRewards.collectedCoins(signList(10, 1, "")));
    }

    @Test
    public void multipleScalesTheAmount() {
        Assert.assertEquals(30, CheckInRewards.collectedCoins(signList(10, 3, "")));
    }

    @Test
    public void summaryNamesCoinsAndStreak() {
        Assert.assertEquals("Collected 10 coins, 3 day streak",
                CheckInRewards.collectedSummary(10, signList(10, 1, "," + TITLE)));
        Assert.assertEquals("Collected 1 coin", CheckInRewards.collectedSummary(1, signList(1, 1, "")));
    }

    @Test
    public void nextDayTimeComesFromTheSignList() {
        Assert.assertEquals(1798930800000L,
                CheckInRewards.nextDayTime(signList(10, 1, ",\"tomorrowStartMills\":1798930800000")));
        Assert.assertEquals(0, CheckInRewards.nextDayTime(signList(10, 1, "")));
        Assert.assertEquals(0, CheckInRewards.nextDayTime("not json"));
    }

    @Test
    public void unknownReplyHasNoCoins() {
        Assert.assertEquals(0, CheckInRewards.collectedCoins(null));
        Assert.assertEquals(0, CheckInRewards.collectedCoins("not json"));
        Assert.assertEquals(0, CheckInRewards.collectedCoins("{\"data\":{}}"));
        Assert.assertEquals(0, CheckInRewards.collectedCoins(signList(0, 1, "")));
    }

}
