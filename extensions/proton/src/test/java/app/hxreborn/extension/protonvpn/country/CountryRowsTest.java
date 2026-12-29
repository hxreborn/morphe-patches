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
package app.hxreborn.extension.protonvpn.country;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.proton.settings.RecordingSettingsScreen;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = { PatchedBuild.Vpn.class })
public final class CountryRowsTest {

    private final RecordingSettingsScreen screen = new RecordingSettingsScreen();

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    public void addsASwitchForEachCountryAndTheMapStyle() {
        // when
        CountryRows.add(this.screen, new ArrayList<>());

        // then
        assertEquals(Arrays.asList("Hide own country", "Hide VPN country", "Map while disconnected"),
                this.screen.titles());
        assertEquals(Collections.singletonMap("Hide country", true), this.screen.patchStates());
    }

    @Test
    public void reportsThePatchOffWhenBothSwitchesAreOff() {
        // given
        OwnCountry.setHidden(false);

        // when
        CountryRows.add(this.screen, new ArrayList<>());

        // then
        assertEquals(Collections.singletonMap("Hide country", false), this.screen.patchStates());
    }

}
