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
package app.hxreborn.extension.tradingview.upselling;

import static org.junit.Assert.assertEquals;

import java.time.Duration;

import android.content.Context;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowSystemClock;
import org.robolectric.shadows.ShadowToast;

@RunWith(RobolectricTestRunner.class)
public class PlanLimitNoticeTest {

    private final Context context = RuntimeEnvironment.getApplication();

    @Test
    public void sameNoticeIsShownOnceWithinTheRepeatInterval() {
        PlanLimitNotice.showUnlessRepeated(this.context, "Repeated notice");
        PlanLimitNotice.showUnlessRepeated(this.context, "Repeated notice");

        assertEquals(1, ShadowToast.shownToastCount());
        assertEquals("Repeated notice", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void sameNoticeIsShownAgainAfterTheRepeatInterval() {
        PlanLimitNotice.showUnlessRepeated(this.context, "Later notice");
        ShadowSystemClock.advanceBy(Duration.ofMillis(PlanLimitNotice.REPEAT_AFTER_MS));
        PlanLimitNotice.showUnlessRepeated(this.context, "Later notice");

        assertEquals(2, ShadowToast.shownToastCount());
    }

    @Test
    public void differentNoticeIsShownAtOnce() {
        PlanLimitNotice.showUnlessRepeated(this.context, "First notice");
        PlanLimitNotice.showUnlessRepeated(this.context, "Second notice");

        assertEquals("Second notice", ShadowToast.getTextOfLatestToast());
    }

}
