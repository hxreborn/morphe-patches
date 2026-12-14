/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.deepseek.training;

import org.junit.Assert;
import org.junit.Test;

public final class OptOutThrottleTest {

    private static final long INTERVAL_MS = 30_000L;

    @Test
    public void grantTheFirstRequestAtTheStartOfTheClock() {
        OptOutThrottle throttle = new OptOutThrottle(INTERVAL_MS);

        Assert.assertTrue(throttle.tryAcquire(0L));
    }

    @Test
    public void refuseARequestInsideTheInterval() {
        OptOutThrottle throttle = new OptOutThrottle(INTERVAL_MS);
        throttle.tryAcquire(1_000L);

        Assert.assertFalse(throttle.tryAcquire(1_000L + INTERVAL_MS - 1));
    }

    @Test
    public void grantARequestOnceTheIntervalHasPassed() {
        OptOutThrottle throttle = new OptOutThrottle(INTERVAL_MS);
        throttle.tryAcquire(1_000L);

        Assert.assertTrue(throttle.tryAcquire(1_000L + INTERVAL_MS));
    }

    @Test
    public void measureTheIntervalFromTheLastGrantedRequest() {
        OptOutThrottle throttle = new OptOutThrottle(INTERVAL_MS);
        Assert.assertTrue(throttle.tryAcquire(0L));
        Assert.assertFalse(throttle.tryAcquire(INTERVAL_MS - 1));
        Assert.assertTrue(throttle.tryAcquire(INTERVAL_MS));

        Assert.assertFalse(throttle.tryAcquire(INTERVAL_MS + 1));
    }

}
