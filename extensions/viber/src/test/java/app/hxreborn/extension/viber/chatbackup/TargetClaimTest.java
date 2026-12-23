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
package app.hxreborn.extension.viber.chatbackup;

import org.junit.Assert;
import org.junit.Test;

public final class TargetClaimTest {

    private static final long STALE_AFTER_MS = 1000L;

    private static final long NOW = 5000L;

    @Test
    public void grantsFirstClaim() {
        TargetClaim<String> claim = new TargetClaim<>(STALE_AFTER_MS);

        Assert.assertTrue(claim.claim("manual", NOW));
    }

    @Test
    public void refusesSecondClaimWhileFirstIsPending() {
        TargetClaim<String> claim = new TargetClaim<>(STALE_AFTER_MS);
        claim.claim("manual", NOW);

        Assert.assertFalse(claim.claim("scheduled", NOW + 1));
        Assert.assertEquals("manual", claim.take());
    }

    @Test
    public void keepsTheFirstClaimWhenAnotherOwnerReleases() {
        TargetClaim<String> claim = new TargetClaim<>(STALE_AFTER_MS);
        claim.claim("manual", NOW);

        claim.release("scheduled");

        Assert.assertEquals("manual", claim.take());
    }

    @Test
    public void grantsClaimAfterOwnerReleases() {
        TargetClaim<String> claim = new TargetClaim<>(STALE_AFTER_MS);
        String manual = "manual";
        claim.claim(manual, NOW);

        claim.release(manual);

        Assert.assertTrue(claim.claim("scheduled", NOW + 1));
    }

    @Test
    public void grantsClaimOverAStaleOne() {
        TargetClaim<String> claim = new TargetClaim<>(STALE_AFTER_MS);
        claim.claim("manual", NOW);

        Assert.assertTrue(claim.claim("scheduled", NOW + STALE_AFTER_MS));
        Assert.assertEquals("scheduled", claim.take());
    }

    @Test
    public void takeEmptiesTheClaim() {
        TargetClaim<String> claim = new TargetClaim<>(STALE_AFTER_MS);
        claim.claim("manual", NOW);
        claim.take();

        Assert.assertNull(claim.take());
        Assert.assertTrue(claim.claim("scheduled", NOW + 1));
    }

}
