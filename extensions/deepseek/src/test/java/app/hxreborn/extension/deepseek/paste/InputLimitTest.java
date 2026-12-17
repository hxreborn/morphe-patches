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
package app.hxreborn.extension.deepseek.paste;

import org.junit.Assert;
import org.junit.Test;

public final class InputLimitTest {

    @Test
    public void refuseEveryLengthBeforeAnyLimitIsRecorded() {
        InputLimit limit = new InputLimit();

        Assert.assertFalse(limit.allows(10000));
    }

    @Test
    public void allowLengthsUpToTheRecordedLimit() {
        InputLimit limit = new InputLimit();

        limit.record(2621440);

        Assert.assertTrue(limit.allows(2621440));
        Assert.assertFalse(limit.allows(2621441));
    }

    @Test
    public void keepTheLowestRecordedLimit() {
        InputLimit limit = new InputLimit();

        limit.record(50000);
        limit.record(2621440);

        Assert.assertTrue(limit.allows(50000));
        Assert.assertFalse(limit.allows(50001));
    }

    @Test
    public void treatAMissingLimitAsUnlimited() {
        InputLimit limit = new InputLimit();

        limit.record(null);

        Assert.assertTrue(limit.allows(Integer.MAX_VALUE));
    }

    @Test
    public void ignoreAMissingLimitNextToARealOne() {
        InputLimit limit = new InputLimit();

        limit.record(null);
        limit.record(20000);

        Assert.assertFalse(limit.allows(20001));
    }

}
