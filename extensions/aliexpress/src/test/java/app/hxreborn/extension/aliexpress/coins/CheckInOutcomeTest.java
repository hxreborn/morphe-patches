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
package app.hxreborn.extension.aliexpress.coins;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.aliexpress.rewards.RequestFailure;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class CheckInOutcomeTest {

    @Test
    public void signSuccessIsCollected() {
        Assert.assertEquals(CheckInOutcome.COLLECTED, CheckInOutcome.of("{\"signSuccess\":true}"));
    }

    @Test
    public void nestedSignSuccessIsCollected() {
        Assert.assertEquals(CheckInOutcome.COLLECTED,
                CheckInOutcome.of("{\"data\":{\"data\":{\"signSuccess\":true}}}"));
    }

    @Test
    public void todayAlreadySignIsAlreadyCollected() {
        Assert.assertEquals(CheckInOutcome.ALREADY_COLLECTED,
                CheckInOutcome.of("{\"data\":{\"signSuccess\":false,\"todayAlreadySign\":true}}"));
    }

    @Test
    public void unknownResponseIsNotConfirmed() {
        Assert.assertEquals(CheckInOutcome.NOT_CONFIRMED, CheckInOutcome.of("{\"data\":{}}"));
        Assert.assertEquals(CheckInOutcome.NOT_CONFIRMED, CheckInOutcome.of("not json"));
    }

    @Test
    public void missingResponseFailed() {
        Assert.assertEquals(CheckInOutcome.FAILED, CheckInOutcome.of(null));
        Assert.assertEquals(CheckInOutcome.FAILED, CheckInOutcome.of(RequestFailure.CONNECTION));
        Assert.assertEquals(CheckInOutcome.NOT_SIGNED_IN, CheckInOutcome.of(RequestFailure.SIGN_IN_NEEDED));
    }

    @Test
    public void requestStoppedInBackgroundIsNotAFailure() {
        Assert.assertEquals(CheckInOutcome.STOPPED_IN_BACKGROUND, CheckInOutcome.of(RequestFailure.IN_BACKGROUND));
    }

    @Test
    public void requestStoppedBySwitchIsAStop() {
        CheckInOutcome outcome = CheckInOutcome.of(RequestFailure.TURNED_OFF);

        Assert.assertEquals(CheckInOutcome.TURNED_OFF, outcome);
        Assert.assertTrue(outcome.stopped());
        Assert.assertFalse(CheckInOutcome.NOT_SIGNED_IN.stopped());
    }

}
