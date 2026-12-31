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
package app.hxreborn.extension.protonvpn.serversorting;

import static org.junit.Assert.assertEquals;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Queue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowSystemClock;

@RunWith(RobolectricTestRunner.class)
public final class LatencyMeasurementsTest {

    private static final String ADDRESS = "192.0.2.1";

    private final int[] answers = { 30, 20, 50, 40 };

    private int attempts;

    private final LatencyMeasurements measurements = new LatencyMeasurements((address) -> this.answers[this.attempts++],
            Runnable::run, () -> {
            });

    @Before
    public void setUp() {
        DirectConnection.start(RuntimeEnvironment.getApplication());
        this.measurements.useCurrentNetwork(RuntimeEnvironment.getApplication());
    }

    @Test
    public void unmeasuredAddressIsUnknown() {
        assertEquals(LatencyProbe.UNKNOWN, this.measurements.latencyMs(ADDRESS));
    }

    @Test
    public void freshResultIsKept() {
        this.measurements.request(ADDRESS);
        this.measurements.request(ADDRESS);

        assertEquals(2, this.attempts);
    }

    @Test
    public void resultOlderThanFiveMinutesIsMeasuredAgain() {
        this.measurements.request(ADDRESS);
        ShadowSystemClock.advanceBy(Duration.ofMinutes(5));
        this.measurements.request(ADDRESS);

        assertEquals(40, this.measurements.latencyMs(ADDRESS));
    }

    @Test
    public void fasterOfTwoAttemptsCounts() {
        this.measurements.request(ADDRESS);

        assertEquals(20, this.measurements.latencyMs(ADDRESS));
    }

    @Test
    public void silentServerIsTriedOnce() {
        this.answers[0] = LatencyProbe.NO_ANSWER;

        this.measurements.request(ADDRESS);

        assertEquals(1, this.attempts);
        assertEquals(LatencyProbe.NO_ANSWER, this.measurements.latencyMs(ADDRESS));
    }

    @Test
    public void stoppedMeasurementsNeverConnect() {
        final Queue<Runnable> queued = new ArrayDeque<>();
        final LatencyMeasurements stopped = new LatencyMeasurements((address) -> this.answers[this.attempts++],
                queued::add, () -> {
                });
        stopped.useCurrentNetwork(RuntimeEnvironment.getApplication());
        stopped.request(ADDRESS);

        stopped.stop();
        queued.remove().run();

        assertEquals(0, this.attempts);
        assertEquals(LatencyProbe.UNKNOWN, stopped.latencyMs(ADDRESS));
    }

}
