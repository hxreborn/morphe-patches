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
package app.hxreborn.extension.patreon.playback;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import app.hxreborn.extension.patreon.PatchSettings;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public final class AutomaticPlaybackTest {

    @Before
    @After
    public void restoreDefaults() {
        PatchSettings.resetToDefaults();
    }

    @Test
    public void openedPostStaysSilentByDefault() {
        assertFalse(AutomaticPlayback.playsOnOpen(true));
    }

    @Test
    public void nextItemWaitsForTheUserByDefault() {
        assertFalse(AutomaticPlayback.playsNextItem(false));
    }

    @Test
    public void nextButtonPlaysTheNextItem() {
        assertTrue(AutomaticPlayback.playsNextItem(true));
    }

    @Test
    public void disabledSwitchKeepsTheHostDecisionOnOpen() {
        // given
        PatchSettings.setEnabled(AutomaticPlayback.STOP_AUTOMATIC_PLAYBACK, false);

        // then
        assertTrue(AutomaticPlayback.playsOnOpen(true));
        assertFalse(AutomaticPlayback.playsOnOpen(false));
    }

    @Test
    public void disabledSwitchPlaysTheNextItem() {
        // given
        PatchSettings.setEnabled(AutomaticPlayback.STOP_AUTOMATIC_PLAYBACK, false);

        // then
        assertTrue(AutomaticPlayback.playsNextItem(false));
    }

}
