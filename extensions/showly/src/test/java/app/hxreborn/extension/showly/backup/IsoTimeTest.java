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
package app.hxreborn.extension.showly.backup;

import org.junit.Assert;
import org.junit.Test;

public final class IsoTimeTest {

    @Test
    public void instantsWithAnyFractionAreParsed() {
        Assert.assertEquals(Long.valueOf(1735787045000L), IsoTime.parse("2025-01-02T03:04:05Z"));
        Assert.assertEquals(Long.valueOf(1735787045100L), IsoTime.parse("2025-01-02T03:04:05.1Z"));
        Assert.assertEquals(Long.valueOf(1735787045123L), IsoTime.parse("2025-01-02T03:04:05.123456789Z"));
        Assert.assertEquals(Long.valueOf(1735787045000L), IsoTime.parse("2025-01-02T05:04:05+02:00"));
    }

    @Test
    public void formattedInstantParsesToTheSameTime() {
        Assert.assertEquals(Long.valueOf(1735787045123L), IsoTime.parse(IsoTime.format(1735787045123L)));
    }

    @Test
    public void otherTextIsNotAnInstant() {
        Assert.assertNull(IsoTime.parse(""));
        Assert.assertNull(IsoTime.parse("2025-01-02"));
        Assert.assertNull(IsoTime.parse("2025-13-45T03:04:05Z"));
    }

}
