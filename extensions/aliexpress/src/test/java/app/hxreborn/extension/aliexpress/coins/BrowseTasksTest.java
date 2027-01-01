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

import java.util.Map;

import android.app.ActivityManager;
import android.content.Context;

import org.json.JSONArray;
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
import app.hxreborn.extension.aliexpress.rewards.FakeRewardRequests;
import app.hxreborn.extension.aliexpress.rewards.RequestFailure;
import app.hxreborn.extension.aliexpress.settings.AppliedPatches;
import app.hxreborn.extension.aliexpress.settings.FakeHostStyle;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE, shadows = FakeHostStyle.class)
public class BrowseTasksTest {

    private static final String COIN_FEED_ID = "101003160003";

    @After
    public void clearPreferences() {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Test
    public void passInTheBackgroundPausesWithoutReplacingTheStoredResult() {
        FakeRewardRequests.start(AppliedPatches.COLLECT_DAILY_COINS);
        FakeRewardRequests.setImportance(ActivityManager.RunningAppProcessInfo.IMPORTANCE_CACHED);

        RequestFailure stop = BrowseTasks.completeAll();

        Assert.assertEquals(RequestFailure.PAUSED, stop);
        Assert.assertNull(PatchSettings.lastResult(AppliedPatches.BROWSE_TASKS));
    }

    @Test
    public void checkpointNamesTheTaskAndWhenItResumes() {
        Assert.assertEquals("Paused \u00B7 Explore sponsored items 1/2 \u00B7 resumes when you return",
                BrowseTasks.pausedCheckpoint("Explore sponsored items 1/2"));
        Assert.assertEquals("In progress \u00B7 Explore sponsored items 1/2",
                BrowseTasks.runningCheckpoint("Explore sponsored items 1/2"));
    }

    @Test
    public void productFeedParametersMatchTheCoinsPage() throws JSONException {
        Map<String, String> request = BrowseTasks.productFeedParameters("en_ES", "EUR");

        Assert.assertEquals("campaign-data", request.get("fcGroup"));
        Assert.assertEquals("index", request.get("fcName"));
        JSONObject parameters = new JSONObject(request.get("params"));
        Assert.assertEquals("ES", parameters.getString("shipToCountry"));
        Assert.assertEquals("en_ES", parameters.getString("aeLocale"));
        Assert.assertEquals("EUR", parameters.getString("aeCurrency"));
        Assert.assertEquals("coin/index", parameters.getString("pageId"));
        JSONObject resource = new JSONArray(parameters.getString("resources")).getJSONObject(0);
        Assert.assertEquals(COIN_FEED_ID, resource.getString("id"));
        Assert.assertEquals("EUR", resource.getJSONObject("resourceExpandInfo").getString("currency"));
    }

    @Test
    public void unknownRegionFallsBackToEnglishUs() throws JSONException {
        Map<String, String> request = BrowseTasks.productFeedParameters("broken", null);

        JSONObject parameters = new JSONObject(request.get("params"));
        Assert.assertEquals("US", parameters.getString("shipToCountry"));
        Assert.assertEquals("en_US", parameters.getString("aeLocale"));
        Assert.assertFalse(parameters.has("aeCurrency"));
    }

}
