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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public final class TabOrderTest {

    private static final int ALL_ENABLED = 7;

    private static final List<Integer> STOCK_ORDER = Arrays.asList(0, 1, 2, 3, 4, 6, 5);

    private static final List<Integer> QUEUES_OFF_ORDER = Arrays.asList(1, 2, 3, 4, 6, 5, 0);

    private static final int QUEUES_OFF_ENABLED = 6;

    private static List<Integer> orderAfterDrop(int enabledCount, Integer... tabs) {
        List<Integer> order = new ArrayList<>(Arrays.asList(tabs));
        TabOrder.returnQueuesToFront(new View(RuntimeEnvironment.getApplication()), order, enabledCount);
        return order;
    }

    @Test
    public void movesQueuesPastNowPlaying() {
        assertTrue(TabOrder.canMove(STOCK_ORDER, ALL_ENABLED, 0, 1));
    }

    @Test
    public void movesQueuesAcrossTheDivider() {
        assertTrue(TabOrder.canMove(QUEUES_OFF_ORDER, ALL_ENABLED, 6, 7));
        assertTrue(TabOrder.canMove(QUEUES_OFF_ORDER, QUEUES_OFF_ENABLED, 7, 6));
    }

    @Test
    public void keepsNowPlayingInPlace() {
        assertFalse(TabOrder.canMove(STOCK_ORDER, ALL_ENABLED, 1, 2));
        assertFalse(TabOrder.canMove(STOCK_ORDER, ALL_ENABLED, 2, 1));
        assertFalse(TabOrder.canMove(QUEUES_OFF_ORDER, QUEUES_OFF_ENABLED, 1, 0));
    }

    @Test
    public void movesOtherTabs() {
        assertTrue(TabOrder.canMove(STOCK_ORDER, ALL_ENABLED, 3, 2));
        assertTrue(TabOrder.canMove(STOCK_ORDER, ALL_ENABLED, 5, 6));
        assertTrue(TabOrder.canMove(QUEUES_OFF_ORDER, QUEUES_OFF_ENABLED, 2, 1));
    }

    @Test
    public void reordersTurnedOffTabsAroundQueues() {
        List<Integer> twoOff = Arrays.asList(1, 2, 3, 4, 5, 6, 0);

        assertTrue(TabOrder.canMove(twoOff, 5, 6, 7));
    }

    @Test
    public void returnsEnabledQueuesToTheFront() {
        assertEquals(STOCK_ORDER, orderAfterDrop(ALL_ENABLED, 1, 2, 3, 0, 4, 6, 5));
    }

    @Test
    public void leavesTurnedOffQueuesBelowTheDivider() {
        assertEquals(QUEUES_OFF_ORDER, orderAfterDrop(QUEUES_OFF_ENABLED, 1, 2, 3, 4, 6, 5, 0));
    }

}
