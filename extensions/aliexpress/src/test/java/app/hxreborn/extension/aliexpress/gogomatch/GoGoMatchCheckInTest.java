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
package app.hxreborn.extension.aliexpress.gogomatch;

import java.util.List;
import java.util.Map;

import org.json.JSONObject;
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
public class GoGoMatchCheckInTest {

    private static final String SIGNED_TODAY = "{\"signDTO\":{\"isSignToday\":true,"
            + "\"continuousSignDTO\":{\"signDays\":3},\"accumulatedSignDTO\":{\"signDays\":9}}}";

    private static final String OPEN_TODAY = "{\"signDTO\":{\"isSignToday\":false,"
            + "\"continuousSignDTO\":{\"signDays\":2},\"accumulatedSignDTO\":{\"signDays\":8}}}";

    private static final String LIST_API = "mtop.aliexpress.interactive.gogomatch.sign.list";

    @Before
    public void turnOnCheckIn() {
        FakeRewardRequests.start(AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN);
    }

    @Test
    public void parametersMatchTheGameCheckInPanel() {
        Map<String, String> parameters = GoGoMatchCheckIn.parameters("es_ES");

        Assert.assertEquals("0", parameters.get("userId"));
        Assert.assertEquals("happy_erase", parameters.get("gameCode"));
        Assert.assertEquals("es", parameters.get("language"));
        Assert.assertEquals("ES", parameters.get("country"));
        Assert.assertEquals("", parameters.get("currency"));
        Assert.assertEquals(5, parameters.size());
    }

    @Test
    public void unknownLanguageOrCountryBuildsNoRequest() {
        Assert.assertNull(GoGoMatchCheckIn.parameters(null));
        Assert.assertNull(GoGoMatchCheckIn.parameters("es"));
    }

    @Test
    public void readTodaysCheckInFromTheList() {
        JSONObject signed = GoGoMatchResponses.checkInState(GoGoMatchResponses.parse(SIGNED_TODAY));
        JSONObject open = GoGoMatchResponses.checkInState(GoGoMatchResponses.parse(OPEN_TODAY));

        Assert.assertTrue(GoGoMatchResponses.checkedInToday(signed));
        Assert.assertFalse(GoGoMatchResponses.checkedInToday(open));
    }

    @Test
    public void listWithoutCheckInStateIsNotConfirmed() {
        Assert.assertNull(GoGoMatchResponses.checkInState(GoGoMatchResponses.parse("{\"state\":{\"success\":true}}")));
        Assert.assertNull(GoGoMatchResponses.checkInState(null));
        Assert.assertNull(GoGoMatchResponses.parse("not json"));
        Assert.assertNull(GoGoMatchResponses.parse(new Object()));
    }

    @Test
    public void confirmCheckInOnlyWhenTheServerReportsSuccess() {
        Assert.assertEquals(GoGoMatchResponses.CHECKED_IN,
                GoGoMatchResponses.checkInSummary(GoGoMatchResponses.parse("{\"signSuccess\":true}")));
        Assert.assertEquals(GoGoMatchResponses.NOT_CONFIRMED,
                GoGoMatchResponses.checkInSummary(GoGoMatchResponses.parse("{\"signSuccess\":false}")));
        Assert.assertEquals(GoGoMatchResponses.NOT_CONFIRMED, GoGoMatchResponses.checkInSummary(null));
    }

    @Test
    public void checkInConfirmedTodaySendsNothing() {
        PatchSettings.saveLastResult(AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN, GoGoMatchResponses.CHECKED_IN, true);

        GoGoMatchCheckIn.checkIn();

        Assert.assertEquals(List.of(), FakeRewardRequests.apis());
    }

    @Test
    public void failedCheckInIsTriedAgainUntilConfirmed() {
        GoGoMatchCheckIn.checkIn();
        FakeRewardRequests.reply(LIST_API, SIGNED_TODAY);

        GoGoMatchCheckIn.checkIn();
        GoGoMatchCheckIn.checkIn();

        Assert.assertEquals(List.of(LIST_API, LIST_API), FakeRewardRequests.apis());
    }

    @Test
    public void checkInConfirmedOnAnEarlierDayIsSentAgain() {
        FakeRewardRequests.confirmedDaysAgo(AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN, 2);

        GoGoMatchCheckIn.checkIn();

        Assert.assertEquals(List.of(LIST_API), FakeRewardRequests.apis());
    }

}
