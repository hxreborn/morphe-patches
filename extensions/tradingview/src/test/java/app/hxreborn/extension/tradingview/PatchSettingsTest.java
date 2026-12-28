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
package app.hxreborn.extension.tradingview;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;

import android.content.Context;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import app.hxreborn.extension.tradingview.chart.ChartRefreshRate;
import app.hxreborn.extension.tradingview.navigation.StartTab;

@RunWith(RobolectricTestRunner.class)
public class PatchSettingsTest {

    private static final List<String> OFF_BY_DEFAULT_KEYS = List.of(PatchSettings.HIDE_BUY_SELL_BAR,
            PatchSettings.HIDE_COMMUNITY_TAB, PatchSettings.HIDE_MINDS_IDEAS_TABS,
            PatchSettings.FLOATING_NAVIGATION_BAR, PatchSettings.HIDE_WATCHLIST_BAR, PatchSettings.SHOW_ULTIMATE_BADGE);

    private static final List<String> ON_BY_DEFAULT_KEYS = List.of(PatchSettings.HIDE_BROKER_UI,
            PatchSettings.HIDE_REFER_FRIEND, PatchSettings.HIDE_RATE_US, PatchSettings.HIDE_UPGRADE_PROMOTIONS,
            PatchSettings.SKIP_CHART_TOUR, PatchSettings.REMOVE_RATING_PROMPT, PatchSettings.SKIP_SIGN_UP);

    private final Context context = RuntimeEnvironment.getApplication();

    @After
    public void clearPreferences() {
        PatchSettings.resetToDefaults(this.context);
    }

    @Test
    public void offByDefaultSwitchesStartOff() {
        for (String key : OFF_BY_DEFAULT_KEYS) {
            assertFalse(key, PatchSettings.isEnabled(this.context, key));
        }
    }

    @Test
    public void otherSwitchesStartOn() {
        for (String key : ON_BY_DEFAULT_KEYS) {
            assertTrue(key, PatchSettings.isEnabled(this.context, key));
        }
    }

    @Test
    public void savedChoiceOverridesDefault() {
        PatchSettings.setEnabled(this.context, PatchSettings.HIDE_COMMUNITY_TAB, true);
        PatchSettings.setEnabled(this.context, PatchSettings.HIDE_BROKER_UI, false);

        assertTrue(PatchSettings.isEnabled(this.context, PatchSettings.HIDE_COMMUNITY_TAB));
        assertFalse(PatchSettings.isEnabled(this.context, PatchSettings.HIDE_BROKER_UI));
    }

    @Test
    public void resetRestoresDefaults() {
        PatchSettings.setEnabled(this.context, PatchSettings.HIDE_COMMUNITY_TAB, true);
        PatchSettings.setEnabled(this.context, PatchSettings.HIDE_BROKER_UI, false);

        PatchSettings.resetToDefaults(this.context);

        assertFalse(PatchSettings.isEnabled(this.context, PatchSettings.HIDE_COMMUNITY_TAB));
        assertTrue(PatchSettings.isEnabled(this.context, PatchSettings.HIDE_BROKER_UI));
    }

    @Test
    public void chartRefreshRateIsKeptUntilReset() {
        assertEquals(ChartRefreshRate.EVERY_SECOND, PatchSettings.chartRefreshRate(this.context));

        PatchSettings.setChartRefreshRate(this.context, ChartRefreshRate.EVERY_5_SECONDS);
        assertEquals(ChartRefreshRate.EVERY_5_SECONDS, PatchSettings.chartRefreshRate(this.context));

        PatchSettings.resetToDefaults(this.context);
        assertEquals(ChartRefreshRate.EVERY_SECOND, PatchSettings.chartRefreshRate(this.context));
    }

    @Test
    public void unknownChartRefreshRateFallsBackToDefault() {
        PatchSettings.preferences(this.context).edit().putString(PatchSettings.CHART_REFRESH_RATE, "REMOVED").commit();

        assertEquals(ChartRefreshRate.EVERY_SECOND, PatchSettings.chartRefreshRate(this.context));
    }

    @Test
    public void startTabIsKeptUntilReset() {
        assertEquals(StartTab.WATCHLIST, PatchSettings.startTab(this.context));

        PatchSettings.setStartTab(this.context, StartTab.CHART);
        assertEquals(StartTab.CHART, PatchSettings.startTab(this.context));

        PatchSettings.resetToDefaults(this.context);
        assertEquals(StartTab.WATCHLIST, PatchSettings.startTab(this.context));
    }

    @Test
    public void unknownStartTabFallsBackToWatchlist() {
        PatchSettings.preferences(this.context).edit().putString(PatchSettings.START_TAB, "REMOVED").commit();

        assertEquals(StartTab.WATCHLIST, PatchSettings.startTab(this.context));
    }

}
