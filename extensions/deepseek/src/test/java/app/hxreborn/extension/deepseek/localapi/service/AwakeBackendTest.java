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
package app.hxreborn.extension.deepseek.localapi.service;

import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.ChatCall;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFinish;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRequest;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;
import app.hxreborn.extension.deepseek.localapi.chat.ReasoningChoice;

public final class AwakeBackendTest {

    private static final ChatRequest REQUEST = new ChatRequest("fake-chat", List.of(), ReasoningChoice.MODEL_DEFAULT,
            false);

    private static final ChatFinish FINISH = new ChatFinish(FinishReason.STOP, null);

    private final HeldBackend host = new HeldBackend();

    private final CountingLocks locks = new CountingLocks();

    private final RecordedSink sink = new RecordedSink();

    private final AwakeBackend backend = new AwakeBackend(this.host, this.locks);

    @Test
    public void holdsNoLockForTheModelList() throws ChatFailure {
        Assert.assertEquals(1, this.backend.models().size());

        Assert.assertEquals(0, this.locks.acquired);
    }

    @Test
    public void holdsTheLockWhileTheReplyArrives() {
        this.backend.send(REQUEST, this.sink);
        this.host.sink.reasoning("a");
        this.host.sink.text("b");

        Assert.assertEquals(1, this.locks.held);
        Assert.assertEquals(List.of("reasoning a", "text b"), this.sink.events);
    }

    @Test
    public void releasesTheLockWhenTheReplyFinishes() {
        this.backend.send(REQUEST, this.sink);

        this.host.sink.finished(FINISH);

        Assert.assertEquals(0, this.locks.held);
        Assert.assertEquals(List.of("finished STOP"), this.sink.events);
    }

    @Test
    public void releasesTheLockWhenTheReplyFails() {
        this.backend.send(REQUEST, this.sink);

        this.host.sink.failed(new ChatFailure(FailureKind.NO_NETWORK, "No network"));

        Assert.assertEquals(0, this.locks.held);
        Assert.assertEquals(List.of("failed NO_NETWORK"), this.sink.events);
    }

    @Test
    public void holdsTheLockOfACancelledRequestUntilItsTerminalCall() {
        ChatCall call = this.backend.send(REQUEST, this.sink);

        call.cancel();

        Assert.assertTrue(this.host.cancelled);
        Assert.assertEquals(1, this.locks.held);

        this.host.sink.failed(new ChatFailure(FailureKind.CANCELLED, "Cancelled"));

        Assert.assertEquals(0, this.locks.held);
    }

    @Test
    public void releasesTheLockOnceWhenTheBackendThrowsAfterItsTerminalCall() {
        this.host.onSend = () -> {
            this.host.sink.finished(FINISH);
            throw new IllegalStateException("Failed late");
        };

        Assert.assertThrows(IllegalStateException.class, () -> this.backend.send(REQUEST, this.sink));

        Assert.assertEquals(1, this.locks.releases);
        Assert.assertEquals(0, this.locks.held);
    }

    @Test
    public void countsACancelledRequestUntilItsTerminalCall() {
        this.backend.send(REQUEST, this.sink).cancel();

        Assert.assertTrue(this.backend.hasUnfinishedRequests());

        this.host.sink.failed(new ChatFailure(FailureKind.CANCELLED, "Cancelled"));

        Assert.assertFalse(this.backend.hasUnfinishedRequests());
    }

    @Test
    public void releasesTheLockWhenTheBackendThrows() {
        this.host.onSend = () -> {
            throw new IllegalStateException("Not ready");
        };

        Assert.assertThrows(IllegalStateException.class, () -> this.backend.send(REQUEST, this.sink));

        Assert.assertEquals(0, this.locks.held);
        Assert.assertFalse(this.backend.hasUnfinishedRequests());
    }

    @Test
    public void releasesTheLockWhenTheSinkThrows() {
        this.sink.onTerminal = () -> {
            throw new IllegalStateException("Sink failed");
        };
        this.backend.send(REQUEST, this.sink);

        Assert.assertThrows(IllegalStateException.class, () -> this.host.sink.finished(FINISH));

        Assert.assertEquals(0, this.locks.held);
    }

    @Test
    public void keepsTheLockOfARequestSentByTheTerminalCall() {
        this.sink.onTerminal = () -> this.backend.send(REQUEST, new RecordedSink());
        this.backend.send(REQUEST, this.sink);

        this.host.sink.finished(FINISH);

        Assert.assertEquals(2, this.locks.acquired);
        Assert.assertEquals(1, this.locks.held);
    }

}
