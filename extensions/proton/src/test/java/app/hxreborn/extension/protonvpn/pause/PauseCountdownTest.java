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
package app.hxreborn.extension.protonvpn.pause;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class PauseCountdownTest {

    @Test
    public void roundsThePartialSecondUp() {
        assertEquals(1L, PauseCountdown.secondsLeft(1L));
        assertEquals(1L, PauseCountdown.secondsLeft(1_000L));
        assertEquals(2L, PauseCountdown.secondsLeft(1_001L));
        assertEquals(0L, PauseCountdown.secondsLeft(0L));
    }

    @Test
    public void waitsUntilTheShownSecondChanges() {
        assertEquals(250L, PauseCountdown.delayToNextSecond(5_250L));
        assertEquals(1_000L, PauseCountdown.delayToNextSecond(5_000L));
    }

}
