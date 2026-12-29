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
package app.hxreborn.extension.protonvpn.country.map.globe;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class GlobeMotionTest {

    private static final float FRAME_S = 1f / 60;

    private final GlobeMotion motion = new GlobeMotion();

    @Test
    public void staysWhereTheFingerHoldsIt() {
        this.motion.hold();
        this.motion.drag(40f, 10f);
        advance(1f);

        assertEquals(40f, this.motion.getLongitude(), 0f);
        assertEquals(GlobeMotion.RESTING_TILT + 10f, this.motion.getTilt(), 0f);
    }

    @Test
    public void slowsAFlingDownToTheUsualSpin() {
        this.motion.hold();
        this.motion.fling(400f, 0f);
        this.motion.release();
        advance(0.2f);
        final float early = this.motion.getSpeed();
        advance(10f);

        assertTrue(early > 200f);
        assertEquals(-GlobeMotion.CRUISE_DEGREES_PER_S, this.motion.getSpeed(), 0.1f);
    }

    @Test
    public void returnsToItsTiltAndSizeAfterwards() {
        this.motion.hold();
        this.motion.drag(0f, 500f);
        this.motion.pinch(9f);
        assertEquals(GlobeMotion.MAX_ZOOM, this.motion.getZoom(), 0f);
        assertTrue(this.motion.getTilt() < 90f);

        this.motion.release();
        advance(10f);

        assertEquals(1f, this.motion.getZoom(), 0.01f);
        assertEquals(GlobeMotion.RESTING_TILT, this.motion.getTilt(), 0.1f);
    }

    private void advance(float seconds) {
        for (float elapsed = 0f; elapsed < seconds; elapsed += FRAME_S) {
            this.motion.advance(FRAME_S);
        }
    }

}
