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
package app.hxreborn.extension.blockit.suitcases;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.content.Context;
import android.content.SharedPreferences;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public final class SuitcaseAppsTest {

    private static final String FIRST_SUITCASE = "maps##mail###";

    private static final String SECOND_SUITCASE = "music#mail#notes#bank##";

    private SharedPreferences preferences;

    @Before
    public void packTwoSuitcases() {
        this.preferences = RuntimeEnvironment.getApplication().getSharedPreferences("Focused", Context.MODE_PRIVATE);
        this.preferences.edit()
            .clear()
            .putBoolean("is_ad_remove", true)
            .putBoolean("bag_six_owned", true)
            .putString("whitelist_apps", FIRST_SUITCASE)
            .putString("whitelist_apps_1", SECOND_SUITCASE)
            .commit();
    }

    @Test
    public void appsOfEverySuitcaseAreAllowedOnce() {
        Assert.assertEquals(Arrays.asList("maps", "", "mail", "music", "notes", "bank"), allowedApps());
    }

    @Test
    public void switchedOffAllowsOnlyTheActiveSuitcase() {
        SuitcaseApps.saveAllUsable(this.preferences, false);

        Assert.assertEquals(Arrays.asList("maps", "", "mail"), allowedApps());
        Assert.assertEquals(Arrays.asList("maps", "", "mail"), rowApps());
    }

    @Test
    public void withoutPremiumOnlyTheActiveSuitcaseIsAllowed() {
        this.preferences.edit().putBoolean("is_ad_remove", false).commit();

        Assert.assertEquals(Arrays.asList("maps", "", "mail"), allowedApps());
    }

    @Test
    public void smallSuitcaseCountsOnlyItsFirstThreeSlots() {
        this.preferences.edit().putBoolean("bag_six_owned", false).commit();

        Assert.assertEquals(Arrays.asList("maps", "", "mail", "music", "notes"), allowedApps());
    }

    @Test
    public void activeSuitcaseComesFirstAndEmptyOnesAreLeftOut() {
        this.preferences.edit().putInt("active_bag", 1).commit();

        Assert.assertEquals(
                Arrays.asList(Arrays.asList("music", "mail", "notes", "bank"), Arrays.asList("maps", "mail")),
                SuitcaseApps.usableSuitcases(this.preferences));
    }

    @Test
    public void rowStartsWithTheActiveSuitcase() {
        Assert.assertEquals(Arrays.asList("maps", "mail"), rowApps());
    }

    @Test
    public void rowStaysEmptyWhenNoSuitcaseIsPacked() {
        this.preferences.edit().remove("whitelist_apps").remove("whitelist_apps_1").commit();
        List<String> row = new ArrayList<>(Collections.singletonList(""));

        BlockedAppRow.selectApps(row, this.preferences);

        Assert.assertEquals(Collections.singletonList(""), row);
    }

    private List<String> allowedApps() {
        List<String> allowed = new ArrayList<>(Arrays.asList("maps", "", "mail"));
        SuitcaseApps.addOtherSuitcases(allowed, this.preferences);
        return allowed;
    }

    private List<String> rowApps() {
        List<String> row = new ArrayList<>(Arrays.asList("maps", "", "mail"));
        BlockedAppRow.selectApps(row, this.preferences);
        return row;
    }

}
