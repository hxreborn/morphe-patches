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
package hx.gateway;

import java.time.Duration;
import java.util.Collections;

import hx.util.PlayBudget;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowSystemClock;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class HostCooldownsTest {

    private static final String SILENT_HOST = "silent.example.com";

    private static final String[] HOSTS = { SILENT_HOST, "fast.example.com" };

    private final HostCooldowns cooldowns = new HostCooldowns();

    @After
    public void endBudget() {
        PlayBudget.end();
    }

    @Test
    public void skipsAHostThatGaveNoAnswerDuringAPlayRequest() {
        // given
        PlayBudget.start();
        ShadowSystemClock.advanceBy(Duration.ofMillis(50));
        long waitedMs = PlayBudget.remainingMs(5000, PlayBudget.LIMITS_AND_FILES_RESERVE_MS);

        // when
        this.cooldowns.startForUnanswered(Collections.singleton(SILENT_HOST), waitedMs);

        // then
        Assertions.assertThat(this.cooldowns.hostsReady(HOSTS)).containsExactly("fast.example.com");
    }

    @Test
    public void keepsAHostThatHadLittleTimeToAnswer() {
        // when
        this.cooldowns.startForUnanswered(Collections.singleton(SILENT_HOST), 1000);

        // then
        Assertions.assertThat(this.cooldowns.hostsReady(HOSTS)).containsExactly(HOSTS);
    }

    @Test
    public void asksAHostAgainAfterTenMinutes() {
        // given
        this.cooldowns.start(SILENT_HOST);

        // when
        ShadowSystemClock.advanceBy(Duration.ofMinutes(10));

        // then
        Assertions.assertThat(this.cooldowns.hostsReady(HOSTS)).containsExactly(HOSTS);
    }

}
