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
package hx.util;

import java.time.Duration;

import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowSystemClock;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class PlayBudgetTest {

    @After
    public void endBudget() {
        PlayBudget.end();
    }

    @Test
    public void limitsARouteToTheTimeLeftAfterTheReserve() {
        // given
        PlayBudget.start();
        ShadowSystemClock.advanceBy(Duration.ofMillis(8000));

        // when
        long remainingMs = PlayBudget.remainingMs(10000, 2500);

        // then
        Assertions.assertThat(remainingMs).isEqualTo(1500);
    }

    @Test
    public void givesNoTimeOnceTheBudgetIsSpent() {
        // given
        PlayBudget.start();
        ShadowSystemClock.advanceBy(Duration.ofMillis(PlayBudget.TOTAL_MS + 1));

        // when
        long remainingMs = PlayBudget.remainingMs(5000, 0);

        // then
        Assertions.assertThat(remainingMs).isZero();
    }

    @Test
    public void keepsTheRouteLimitOutsideAPlayRequest() {
        // when
        long remainingMs = PlayBudget.remainingMs(5000, 2500);

        // then
        Assertions.assertThat(remainingMs).isEqualTo(5000);
    }

    @Test
    public void keepsTheDeadlineOfAStartedBudget() {
        // given
        PlayBudget.start();
        ShadowSystemClock.advanceBy(Duration.ofMillis(4000));

        // when
        PlayBudget.startIfAbsent();

        // then
        Assertions.assertThat(PlayBudget.remainingMs(Long.MAX_VALUE, 0)).isEqualTo(PlayBudget.TOTAL_MS - 4000);
    }

}
