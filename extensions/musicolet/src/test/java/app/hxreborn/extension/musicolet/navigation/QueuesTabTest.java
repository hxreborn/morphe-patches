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
package app.hxreborn.extension.musicolet.navigation;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public final class QueuesTabTest {

    private static final String STOCK_ORDER = "[0,1,2,3,4,6,5]";

    private static final String QUEUES_OFF_ORDER = "[1,2,3,4,6,5]";

    private static final float EXACT = 0f;

    private FrameLayout tabBar;

    private View queuesTab;

    private View nowPlayingTab;

    private View pager;

    @Before
    public void createTabs() {
        Context context = RuntimeEnvironment.getApplication();
        this.queuesTab = new View(context);
        this.nowPlayingTab = new View(context);
        LinearLayout tabs = new LinearLayout(context);
        tabs.addView(this.queuesTab);
        tabs.addView(this.nowPlayingTab);
        this.tabBar = new FrameLayout(context);
        this.tabBar.addView(tabs);
        this.pager = new View(context);
    }

    private void openWithOrder(String order) {
        QueuesTab.withQueuesFirst(order, this.pager);
        QueuesTab.hideIfTurnedOff(this.tabBar, this.pager);
    }

    @Test
    public void keepsTheStockOrder() {
        assertEquals(STOCK_ORDER, QueuesTab.withQueuesFirst("[0, 1, 2, 3, 4, 6, 5]", this.pager));
    }

    @Test
    public void addsTurnedOffQueuesAsTheFirstPage() {
        assertEquals("[0,1,4,5]", QueuesTab.withQueuesFirst("[1,4,5]", this.pager));
    }

    @Test
    public void movesMisplacedQueuesToTheFirstPage() {
        assertEquals("[0,1,2,5]", QueuesTab.withQueuesFirst("[1,2,0,5]", this.pager));
    }

    @Test
    public void returnsAnUnreadableOrderUnchanged() {
        assertEquals("broken", QueuesTab.withQueuesFirst("broken", this.pager));
    }

    @Test
    public void hidesOnlyTheTurnedOffQueuesTab() {
        openWithOrder(QUEUES_OFF_ORDER);

        assertEquals(View.GONE, this.queuesTab.getVisibility());
        assertEquals(View.VISIBLE, this.nowPlayingTab.getVisibility());
        assertEquals(View.GONE, QueuesTab.tabVisibility(this.queuesTab, View.VISIBLE));
        assertEquals(View.VISIBLE, QueuesTab.tabVisibility(this.nowPlayingTab, View.VISIBLE));
    }

    @Test
    public void startsPagingAtNowPlayingWhenQueuesIsOff() {
        openWithOrder(QUEUES_OFF_ORDER);

        assertEquals(1f, QueuesTab.firstPageOffset(this.pager, 0f, 1f), EXACT);
        assertEquals(0, QueuesTab.pagesToTheLeft(this.pager, 1));
        assertEquals(2, QueuesTab.pagesToTheLeft(this.pager, 2));
    }

    @Test
    public void keepsStockPagingWhenQueuesIsOn() {
        openWithOrder(STOCK_ORDER);

        assertEquals(View.VISIBLE, this.queuesTab.getVisibility());
        assertEquals(0f, QueuesTab.firstPageOffset(this.pager, 0f, 1f), EXACT);
        assertEquals(1, QueuesTab.pagesToTheLeft(this.pager, 1));
    }

    @Test
    public void keepsQueuesWhenTheOrderIsUnreadable() {
        openWithOrder("broken");

        assertEquals(View.VISIBLE, this.queuesTab.getVisibility());
    }

}
