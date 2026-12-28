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
package app.hxreborn.extension.deepseek.localapi.host;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

public final class AppSessionTest {

    @Test
    public void unpatchedCallsFailLoudly() {
        Assert.assertThrows(UnsupportedOperationException.class, () -> new AppSession(new Object()));
        Assert.assertThrows(UnsupportedOperationException.class, HostCalls::settings);
        Assert.assertThrows(UnsupportedOperationException.class, () -> new AppResponse(new Object()).body());
    }

    @Test
    public void hostFunctionPassesBothValuesOn() throws Exception {
        Object first = new Object();
        Object continuation = new Object();
        AtomicBoolean passed = new AtomicBoolean();

        Object result = new HostFunction((received, receivedContinuation) -> {
            passed.set(received == first && receivedContinuation == continuation);
            return first;
        }).run(first, continuation);

        Assert.assertTrue(passed.get());
        Assert.assertSame(first, result);
    }

    @Test
    public void unpatchedCallIsReportedAsUnavailable() {
        ChatFailure failure = new CheckedHost(new FakeHost()).failureOf(new UnsupportedOperationException("x"));

        Assert.assertEquals(FailureKind.UNAVAILABLE, failure.kind);
    }

}
