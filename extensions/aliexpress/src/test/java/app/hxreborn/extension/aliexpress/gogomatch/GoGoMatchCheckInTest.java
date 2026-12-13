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
package app.hxreborn.extension.aliexpress.gogomatch;

import java.util.Map;

import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class GoGoMatchCheckInTest {

    private static final String SIGNED_TODAY = "{\"signDTO\":{\"isSignToday\":true,"
            + "\"continuousSignDTO\":{\"signDays\":3},\"accumulatedSignDTO\":{\"signDays\":9}}}";

    private static final String OPEN_TODAY = "{\"signDTO\":{\"isSignToday\":false,"
            + "\"continuousSignDTO\":{\"signDays\":2},\"accumulatedSignDTO\":{\"signDays\":8}}}";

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

}
