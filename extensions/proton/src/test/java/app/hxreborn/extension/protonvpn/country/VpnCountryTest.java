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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import app.hxreborn.extension.proton.PatchedBuild;

@RunWith(RobolectricTestRunner.class)
public final class VpnCountryTest {

    private static final String SERVER = "JP-FREE#4";

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    public void showsTheCountryByDefault() {
        final Object labels = new Object();

        assertEquals("Japan", VpnCountry.displayedName("Japan"));
        assertEquals("JP", VpnCountry.mapCountry("JP"));
        assertEquals("JP", VpnCountry.quickConnectCountry("JP"));
        assertEquals(SERVER, VpnCountry.tileServerName(RuntimeEnvironment.getApplication(), SERVER));
        assertSame(labels, VpnCountry.connectionLabels(labels));
    }

    @Test
    public void hidesTheCountryWhenTurnedOn() {
        // when
        VpnCountry.setHidden(true);

        // then
        assertEquals(CountryMask.DOTS, VpnCountry.displayedName("Japan"));
        assertEquals("", VpnCountry.mapCountry("JP"));
        assertNull(VpnCountry.quickConnectCountry("JP"));
        assertEquals(CountryMask.DOTS, VpnCountry.tileServerName(RuntimeEnvironment.getApplication(), SERVER));
    }

    @Test
    public void keepsAMissingNameWhenTurnedOn() {
        // when
        VpnCountry.setHidden(true);

        // then
        assertNull(VpnCountry.displayedName(null));
        assertEquals("", VpnCountry.tileServerName(RuntimeEnvironment.getApplication(), ""));
    }

}
