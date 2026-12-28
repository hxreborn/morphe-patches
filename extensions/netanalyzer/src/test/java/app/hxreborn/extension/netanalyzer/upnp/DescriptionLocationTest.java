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
package app.hxreborn.extension.netanalyzer.upnp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public final class DescriptionLocationTest {

    @Test
    public void readsHostPortAndFile() {
        // when
        final DescriptionLocation location = DescriptionLocation.parse("http://192.168.1.1:49152/rootDesc.xml?a=1");

        // then
        assertEquals("192.168.1.1", location.host);
        assertEquals(49152, location.port);
        assertEquals("/rootDesc.xml?a=1", location.file);
    }

    @Test
    public void usesPort80AndTheRootPathWhenBothAreMissing() {
        // when
        final DescriptionLocation location = DescriptionLocation.parse("http://192.168.1.1");

        // then
        assertEquals(80, location.port);
        assertEquals("/", location.file);
    }

    @Test
    public void rejectsAPortNoSocketCanConnectTo() {
        assertNull(DescriptionLocation.parse("http://192.168.1.1:99999/rootDesc.xml"));
    }

    @Test
    public void rejectsAnAddressThatIsNotHttp() {
        assertNull(DescriptionLocation.parse("https://192.168.1.1/rootDesc.xml"));
    }

    @Test
    public void rejectsTextThatIsNoAddress() {
        assertNull(DescriptionLocation.parse("not an address"));
    }

}
