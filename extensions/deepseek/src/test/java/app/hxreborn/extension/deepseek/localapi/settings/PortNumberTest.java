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
package app.hxreborn.extension.deepseek.localapi.settings;

import org.junit.Assert;
import org.junit.Test;

public final class PortNumberTest {

    @Test
    public void acceptsTheLowestPort() {
        Assert.assertEquals(PortNumber.LOWEST, PortNumber.parse("1024"));
    }

    @Test
    public void acceptsTheHighestPort() {
        Assert.assertEquals(PortNumber.HIGHEST, PortNumber.parse("65535"));
    }

    @Test
    public void rejectsAPortBelowTheRange() {
        Assert.assertEquals(PortNumber.INVALID, PortNumber.parse("1023"));
    }

    @Test
    public void rejectsAPortAboveTheRange() {
        Assert.assertEquals(PortNumber.INVALID, PortNumber.parse("65536"));
    }

    @Test
    public void rejectsAnEmptyField() {
        Assert.assertEquals(PortNumber.INVALID, PortNumber.parse(""));
    }

    @Test
    public void rejectsANumberTooLongForAnInteger() {
        Assert.assertEquals(PortNumber.INVALID, PortNumber.parse("99999999999"));
    }

}
