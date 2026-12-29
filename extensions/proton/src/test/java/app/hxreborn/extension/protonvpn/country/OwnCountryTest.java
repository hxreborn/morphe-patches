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

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import app.hxreborn.extension.proton.PatchedBuild;

@RunWith(RobolectricTestRunner.class)
public final class OwnCountryTest {

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    public void hidesTheCountryByDefault() {
        assertEquals(CountryMask.DOTS, OwnCountry.displayedName("Norway"));
        assertEquals("", OwnCountry.mapCountry("NO"));
    }

    @Test
    public void keepsAMissingCountry() {
        assertEquals("", OwnCountry.displayedName(""));
        assertNull(OwnCountry.displayedName(null));
    }

    @Test
    public void showsTheCountryWhenTurnedOff() {
        // when
        OwnCountry.setHidden(false);

        // then
        assertEquals("Norway", OwnCountry.displayedName("Norway"));
        assertEquals("NO", OwnCountry.mapCountry("NO"));
    }

}
