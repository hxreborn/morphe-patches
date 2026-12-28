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
package app.hxreborn.extension.protonvpn.ipaddress;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import app.hxreborn.extension.proton.PatchedBuild;

@RunWith(RobolectricTestRunner.class)
public final class RealIpAddressTest {

    private static final String IPV4 = "192.0.2.1";

    private static final String IPV6 = "2001:db8::1";

    @Before
    public void useApplicationContext() {
        PatchedBuild.useApplicationContext();
    }

    @Test
    public void showsTheSameDotsForEveryAddressByDefault() {
        assertEquals(RealIpAddress.HIDDEN_ADDRESS, RealIpAddress.displayedAddress(IPV4));
        assertEquals(RealIpAddress.HIDDEN_ADDRESS, RealIpAddress.displayedAddress(IPV6));
    }

    @Test
    public void keepsAnUnknownAddressEmpty() {
        assertEquals("", RealIpAddress.displayedAddress(""));
    }

    @Test
    public void showsTheAddressWhenTurnedOff() {
        // when
        RealIpAddress.setHidden(false);

        // then
        assertEquals(IPV4, RealIpAddress.displayedAddress(IPV4));
    }

}
