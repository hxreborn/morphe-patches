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
package app.hxreborn.extension.tradingview.watchlist;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import app.hxreborn.extension.tradingview.PatchSettings;

@RunWith(RobolectricTestRunner.class)
public class WatchlistBarTest {

    private static final List<String> ONE_LIST = Collections.singletonList("Global CASH");

    private static final List<String> TWO_LISTS = Arrays.asList("Global CASH", "Red list");

    @Before
    public void turnSwitchOn() {
        PatchSettings.setEnabled(RuntimeEnvironment.getApplication(), PatchSettings.HIDE_WATCHLIST_BAR, true);
    }

    @After
    public void restoreStockState() {
        WatchlistBar.setPaidPlan(true);
        WatchlistBar.setEditing(false);
        WatchlistBar.setChips(Collections.emptyList());
    }

    @Test
    public void unknownPlanKeepsAddListChipAndBar() {
        WatchlistBar.setChips(ONE_LIST);

        assertTrue(WatchlistBar.showsAddListChip());
        assertFalse(WatchlistBar.isBarHidden());
    }

    @Test
    public void freePlanRemovesAddListChip() {
        WatchlistBar.setPaidPlan(false);

        assertFalse(WatchlistBar.showsAddListChip());
    }

    @Test
    public void freePlanWithOneListHidesBar() {
        WatchlistBar.setPaidPlan(false);
        WatchlistBar.setChips(ONE_LIST);

        assertTrue(WatchlistBar.isBarHidden());
    }

    @Test
    public void freePlanWithTwoListsKeepsBar() {
        WatchlistBar.setPaidPlan(false);
        WatchlistBar.setChips(TWO_LISTS);

        assertFalse(WatchlistBar.isBarHidden());
    }

    @Test
    public void freePlanWithoutLoadedListsKeepsBar() {
        WatchlistBar.setPaidPlan(false);
        WatchlistBar.setChips(Collections.emptyList());

        assertFalse(WatchlistBar.isBarHidden());
    }

    @Test
    public void paidPlanWithOneListKeepsBar() {
        WatchlistBar.setPaidPlan(true);
        WatchlistBar.setChips(ONE_LIST);

        assertFalse(WatchlistBar.isBarHidden());
    }

    @Test
    public void editModeHidesBarOnPaidPlan() {
        WatchlistBar.setChips(TWO_LISTS);
        WatchlistBar.setEditing(true);

        assertTrue(WatchlistBar.isEditing());
        assertTrue(WatchlistBar.isBarHidden());
    }

    @Test
    public void leavingEditModeRestoresBarOnPaidPlan() {
        WatchlistBar.setChips(TWO_LISTS);
        WatchlistBar.setEditing(true);
        WatchlistBar.setEditing(false);

        assertFalse(WatchlistBar.isBarHidden());
    }

}
