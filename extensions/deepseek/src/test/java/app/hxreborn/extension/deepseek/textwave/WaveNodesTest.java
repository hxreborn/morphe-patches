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
package app.hxreborn.extension.deepseek.textwave;

import org.junit.Assert;
import org.junit.Test;

public final class WaveNodesTest {

    private static final long WINDOW_MS = 1500L;

    private static final class Counter implements Runnable {

        private int runs;

        @Override
        public void run() {
            this.runs++;
        }

    }

    @Test
    public void reportNothingActiveWithoutNodes() {
        Assert.assertFalse(new WaveNodes().hasActive(0L, WINDOW_MS));
    }

    @Test
    public void invalidateANodeDrawnInsideTheWindow() {
        WaveNodes nodes = new WaveNodes();
        Counter node = new Counter();
        nodes.touch(node, 1000L);

        nodes.invalidateActive(2000L, WINDOW_MS);

        Assert.assertEquals(1, node.runs);
    }

    @Test
    public void skipANodeDrawnOutsideTheWindow() {
        WaveNodes nodes = new WaveNodes();
        Counter node = new Counter();
        nodes.touch(node, 1000L);

        nodes.invalidateActive(1000L + WINDOW_MS + 1L, WINDOW_MS);

        Assert.assertEquals(0, node.runs);
        Assert.assertFalse(nodes.hasActive(1000L + WINDOW_MS + 1L, WINDOW_MS));
    }

    @Test
    public void refreshTheWindowWhenANodeDrawsAgain() {
        WaveNodes nodes = new WaveNodes();
        Counter node = new Counter();
        nodes.touch(node, 1000L);
        nodes.touch(node, 2500L);

        nodes.invalidateActive(3000L, WINDOW_MS);

        Assert.assertEquals(1, node.runs);
    }

    @Test
    public void trackARepeatedNodeOnce() {
        WaveNodes nodes = new WaveNodes();
        Counter node = new Counter();
        nodes.touch(node, 1000L);
        nodes.touch(node, 1100L);

        nodes.invalidateActive(1200L, WINDOW_MS);

        Assert.assertEquals(1, node.runs);
    }

    @Test
    public void dropTheOldestNodeAtTheLimit() {
        WaveNodes nodes = new WaveNodes();
        Counter oldest = new Counter();
        nodes.touch(oldest, 1000L);
        Counter[] newer = new Counter[WaveNodes.MAX_NODES];
        for (int index = 0; index < newer.length; index++) {
            newer[index] = new Counter();
            nodes.touch(newer[index], 1000L);
        }

        nodes.invalidateActive(1000L, WINDOW_MS);

        Assert.assertEquals(0, oldest.runs);
        Assert.assertEquals(1, newer[0].runs);
        Assert.assertEquals(1, newer[newer.length - 1].runs);
    }

}
