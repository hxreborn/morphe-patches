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
package app.hxreborn.extension.shared.patchesmenu;

import org.junit.Assert;
import org.junit.Test;

public class RowSummaryTest {

    @Test
    public void keepsTheFirstSentenceWithoutItsPeriod() {
        Assert.assertEquals("Hides ads", RowSummary.of("Hides ads. Needs a restart."));
    }

    @Test
    public void periodInsideAVersionDoesNotEndTheSentence() {
        Assert.assertEquals("Needs Android 12.1 or later", RowSummary.of("Needs Android 12.1 or later."));
    }

    @Test
    public void abbreviationBeforeALowercaseWordDoesNotEndTheSentence() {
        Assert.assertEquals("Blocks trackers, e.g. analytics", RowSummary.of("Blocks trackers, e.g. analytics."));
    }

    @Test
    public void ideographicPeriodEndsTheSentence() {
        Assert.assertEquals("\u9690\u85cf\u5e7f\u544a",
                RowSummary.of("\u9690\u85cf\u5e7f\u544a\u3002\u9700\u91cd\u542f\u3002"));
    }

    @Test
    public void statusOnItsOwnLineStaysWhole() {
        Assert.assertEquals("Collects coins\nChecked 1:38 AM: Failed. Not signed in",
                RowSummary.of("Collects coins. Needs a switch.\nChecked 1:38 AM: Failed. Not signed in"));
    }

    @Test
    public void ellipsisAtTheEndStays() {
        Assert.assertEquals("Loading...", RowSummary.withoutPeriod("Loading..."));
    }

}
