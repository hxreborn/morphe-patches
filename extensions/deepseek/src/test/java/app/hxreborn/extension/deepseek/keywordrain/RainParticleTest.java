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
package app.hxreborn.extension.deepseek.keywordrain;

import org.junit.Assert;
import org.junit.Test;

import java.util.Random;

public final class RainParticleTest {

    private static final float DELTA = 0.0001f;

    @Test
    public void waitUntilTheStartDelayPasses() {
        Assert.assertEquals(0f, RainParticle.fallProgress(0.1f, 0.3f), DELTA);
    }

    @Test
    public void finishAtTheEndOfTheAnimation() {
        Assert.assertEquals(1f, RainParticle.fallProgress(1f, 0.3f), DELTA);
    }

    @Test
    public void fallLinearlyBetweenDelayAndEnd() {
        Assert.assertEquals(0.5f, RainParticle.fallProgress(0.65f, 0.3f), DELTA);
    }

    @Test
    public void startAboveTheViewAndEndBelowIt() {
        Assert.assertEquals(-40f, RainParticle.fallY(0f, 800f, 40f), DELTA);
        Assert.assertEquals(840f, RainParticle.fallY(1f, 800f, 40f), DELTA);
    }

    @Test
    public void keepSizeWithinTheDpRange() {
        Random random = new Random(7);
        for (int index = 0; index < 100; index++) {
            float size = new RainParticle(random).size(1f);

            Assert.assertTrue(size >= 24f && size <= 48f);
        }
    }

    @Test
    public void scaleSizeWithDensity() {
        RainParticle particle = new RainParticle(new Random(3));

        Assert.assertEquals(particle.size(1f) * 2f, particle.size(2f), DELTA);
    }

    @Test
    public void turnByNothingBeforeTheFall() {
        Assert.assertEquals(0f, new RainParticle(new Random(5)).rotation(0f), DELTA);
    }

}
