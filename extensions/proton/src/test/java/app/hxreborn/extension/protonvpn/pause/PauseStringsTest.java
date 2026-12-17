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
package app.hxreborn.extension.protonvpn.pause;

import static org.junit.Assert.assertEquals;

import android.content.Context;

import app.hxreborn.extension.proton.PatchedBuild;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public final class PauseStringsTest {

    private PauseStrings strings;

    @Before
    public void createStrings() {
        final Context context = PatchedBuild.useApplicationContext();
        this.strings = new PauseStrings(context);
    }

    @Test
    public void labelsWholeHoursAsHours() {
        assertEquals("5 minutes", this.strings.duration(5));
        assertEquals("1 minute", this.strings.duration(1));
        assertEquals("1 hour", this.strings.duration(60));
        assertEquals("2 hours", this.strings.duration(120));
        assertEquals("90 minutes", this.strings.duration(90));
    }

    @Test
    public void countsDownTheTimeLeftOnTheResumeLabel() {
        assertEquals("Resume (14:59 left)", this.strings.resumeCountdown(14 * 60_000L + 58_001L));
        assertEquals("Resume (1:00:00 left)", this.strings.resumeCountdown(60 * 60_000L));
        assertEquals("Resume (00:01 left)", this.strings.resumeCountdown(1L));
    }

    @Test
    public void namesTheDurationInTheToast() {
        assertEquals("VPN paused for 15 minutes", this.strings.pausedFor(15));
    }

}
