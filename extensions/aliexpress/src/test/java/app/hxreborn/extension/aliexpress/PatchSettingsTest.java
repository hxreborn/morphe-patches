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
package app.hxreborn.extension.aliexpress;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.aliexpress.settings.AppliedPatches;
import app.hxreborn.extension.aliexpress.settings.FakeHostStyle;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE, shadows = FakeHostStyle.class)
@SuppressWarnings({ "deprecation", "resource" })
public class PatchSettingsTest {

    private static final TimeZone DEFAULT_TIME_ZONE = TimeZone.getDefault();

    @Before
    public void initializePreferences() {
        Context application = RuntimeEnvironment.getApplication();
        application.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();
        PatchSettings.initialize(application);
    }

    @After
    public void clearPreferences() {
        TimeZone.setDefault(DEFAULT_TIME_ZONE);
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    private static final List<String> REWARD_KEYS = List.of(AppliedPatches.COLLECT_DAILY_COINS,
            AppliedPatches.USE_DAILY_SPIN, AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN);

    private static final List<String> OFF_BY_DEFAULT_KEYS = List.of(AppliedPatches.COLLECT_DAILY_COINS,
            AppliedPatches.USE_DAILY_SPIN, AppliedPatches.CLAIM_GOGO_MATCH_CHECK_IN,
            AppliedPatches.FLOATING_NAVIGATION_BAR);

    @Test
    public void enableAppliedFeaturesExceptOptInOnesByDefault() {
        for (String key : AppliedPatches.SWITCH_KEYS) {
            Assert.assertEquals(key, !OFF_BY_DEFAULT_KEYS.contains(key), PatchSettings.isFeatureEnabled(true, key));
            Assert.assertFalse(PatchSettings.isFeatureEnabled(false, key));
        }
    }

    @Test
    public void runRewardFeaturesOnlyWhileTurnedOn() {
        for (String key : REWARD_KEYS) {
            PatchSettings.setEnabled(key, true);
            Assert.assertTrue(PatchSettings.isFeatureEnabled(true, key));

            PatchSettings.setEnabled(key, false);
            Assert.assertFalse(PatchSettings.isFeatureEnabled(true, key));
        }
    }

    @Test
    public void resetTurnsRewardFeaturesOff() {
        for (String key : REWARD_KEYS) {
            PatchSettings.setEnabled(key, true);
        }

        PatchSettings.resetToDefaults();

        for (String key : REWARD_KEYS) {
            Assert.assertFalse(PatchSettings.isEnabled(key));
        }
        Assert.assertTrue(PatchSettings.isEnabled(AppliedPatches.REMOVE_SPONSORED_ITEMS));
    }

    @Test
    public void resetClearsFloatingBarStyleAndKeepsRewardResults() {
        SharedPreferences stored = RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE);
        stored.edit()
            .putInt("floating_navigation_bar_blur_radius", 12)
            .putString("floating_navigation_bar_tint_color", "blue")
            .commit();
        PatchSettings.saveLastResult(AppliedPatches.COLLECT_DAILY_COINS, "Collected 10 coins", true);

        PatchSettings.resetToDefaults();

        Assert.assertEquals(
                Set.of("Collect daily coins.result", "Collect daily coins.result_time",
                        "Collect daily coins.confirmed_time", "Collect daily coins.next_day_time"),
                stored.getAll().keySet());
    }

    @Test
    public void applyChangesWithoutRestart() {
        PatchSettings.setEnabled(AppliedPatches.REMOVE_PROMOTIONAL_POPUPS, false);

        Assert.assertFalse(PatchSettings.isFeatureEnabled(true, AppliedPatches.REMOVE_PROMOTIONAL_POPUPS));
        Assert.assertTrue(PatchSettings.isFeatureEnabled(true, AppliedPatches.SKIP_SPLASH_PROMOTIONS));
    }

    private static long millis(String time) {
        return Instant.parse(time).toEpochMilli();
    }

    @Test
    public void checkInFromTheEveningBeforeIsNotConfirmedAfterLocalMidnight() {
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Madrid"));

        long nextDay = PatchSettings.earliestMidnightAfter(millis("2027-01-01T17:04:45.222Z"));

        Assert.assertTrue(nextDay <= millis("2027-01-02T02:18:39Z"));
    }

    @Test
    public void pacificMidnightStartsANewDayAfterLocalMidnight() {
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Madrid"));

        Assert.assertEquals(millis("2027-01-02T08:00:00Z"),
                PatchSettings.earliestMidnightAfter(millis("2027-01-01T23:30:00Z")));
        Assert.assertEquals(millis("2026-07-04T07:00:00Z"),
                PatchSettings.earliestMidnightAfter(millis("2026-07-03T22:30:00Z")));
    }

    @Test
    public void unknownRewardCheckChoiceFallsBackToTheDefault() {
        PatchSettings.setRewardCheckMinutes(7);

        Assert.assertEquals(PatchSettings.CHECK_ON_RETURN, PatchSettings.rewardCheckMinutes());
    }

    @Test
    public void resetClearsTheRewardCheckChoice() {
        PatchSettings.setRewardCheckMinutes(5);

        PatchSettings.resetToDefaults();

        Assert.assertEquals(PatchSettings.CHECK_ON_RETURN, PatchSettings.rewardCheckMinutes());
    }

}
