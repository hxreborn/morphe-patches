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
package app.hxreborn.extension.deepseek.textwave;

import org.junit.Assert;
import org.junit.Test;

public final class WaveGateTest {

    @Test
    public void animateWithDefaultSystemSettings() {
        Assert.assertTrue(WaveGate.animates(false, 1f));
    }

    @Test
    public void stopInBatterySaver() {
        Assert.assertFalse(WaveGate.animates(true, 1f));
    }

    @Test
    public void stopWhenAnimationsAreOff() {
        Assert.assertFalse(WaveGate.animates(false, 0f));
    }

    @Test
    public void animateWithFasterAnimationScales() {
        Assert.assertTrue(WaveGate.animates(false, 0.5f));
    }

}
