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
package app.hxreborn.extension.shared.glass;

import org.junit.Assert;
import org.junit.Test;

public class SpringTest {

    private static final float STIFFNESS = 1000f;

    private static final float REST_DISTANCE = 0.5f;

    private static final float TARGET = 300f;

    private static final float FRAME_S = 0.016f;

    private static final int SETTLE_FRAMES = 120;

    @Test
    public void criticallyDampedSpringReachesTargetWithoutPassingIt() {
        Spring spring = new Spring(1f, STIFFNESS, REST_DISTANCE);
        spring.setTarget(TARGET);
        Assert.assertEquals(TARGET, highestValue(spring, SETTLE_FRAMES), REST_DISTANCE);
        Assert.assertTrue(spring.isAtRest());
    }

    @Test
    public void underdampedSpringPassesTargetBeforeSettling() {
        Spring spring = new Spring(0.6f, STIFFNESS, REST_DISTANCE);
        spring.setTarget(TARGET);
        Assert.assertTrue(highestValue(spring, SETTLE_FRAMES) > TARGET + REST_DISTANCE);
        Assert.assertTrue(spring.isAtRest());
    }

    @Test
    public void springMovesPartOfTheWayInOneFrame() {
        Spring spring = new Spring(1f, STIFFNESS, REST_DISTANCE);
        spring.setTarget(TARGET);
        spring.advance(FRAME_S);
        Assert.assertTrue(spring.value() > 0f && spring.value() < TARGET);
        Assert.assertTrue(spring.velocity() > 0f);
        Assert.assertFalse(spring.isAtRest());
    }

    @Test
    public void longFrameKeepsSpringBetweenStartAndTarget() {
        Spring spring = new Spring(1f, STIFFNESS, REST_DISTANCE);
        spring.setTarget(TARGET);
        spring.advance(10f);
        Assert.assertTrue(spring.value() > 0f && spring.value() <= TARGET + REST_DISTANCE);
    }

    @Test
    public void jumpLeavesSpringAtRest() {
        Spring spring = new Spring(1f, STIFFNESS, REST_DISTANCE);
        spring.setTarget(TARGET);
        spring.advance(FRAME_S);
        spring.jumpTo(TARGET);
        Assert.assertEquals(TARGET, spring.value(), 0f);
        Assert.assertEquals(0f, spring.velocity(), 0f);
        Assert.assertTrue(spring.isAtRest());
    }

    private static float highestValue(Spring spring, int frames) {
        float highest = spring.value();
        for (int frame = 0; frame < frames; frame++) {
            spring.advance(FRAME_S);
            highest = Math.max(highest, spring.value());
        }
        return highest;
    }

}
