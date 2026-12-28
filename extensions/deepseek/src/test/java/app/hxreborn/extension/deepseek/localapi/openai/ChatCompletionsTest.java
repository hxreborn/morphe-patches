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
package app.hxreborn.extension.deepseek.localapi.openai;

import java.io.IOException;
import java.io.InterruptedIOException;

import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.ChatEvent;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFinish;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;

public final class ChatCompletionsTest {

    private static final long CHECK_INTERVAL_MS = 1000L;

    private static final ChatEvent FINISHED = ChatEvent.finished(new ChatFinish(FinishReason.STOP, null));

    private static final ChatEvent CANCELLED = ChatEvent.failed(new ChatFailure(FailureKind.CANCELLED, "Cancelled"));

    private final FakeChatService chat = new FakeChatService();

    private final FakeHttpExchange exchange = new FakeHttpExchange();

    @Test
    public void closesReplyWhenClientLeavesWholeRequest() throws IOException {
        this.chat.reply.thenEmptyPolls(1);
        this.exchange.clientGone = true;

        RouteCalls.complete(this.chat, this.exchange, RouteCalls.WHOLE);

        Assert.assertTrue(this.chat.reply.closed);
        Assert.assertNull(this.exchange.response);
    }

    @Test
    public void closesReplyWhenClientLeavesOpenStream() throws IOException {
        this.chat.reply.then(ChatEvent.text("Hi")).thenEmptyPolls(1);
        this.exchange.clientGone = true;

        RouteCalls.complete(this.chat, this.exchange, RouteCalls.STREAMED);

        Assert.assertTrue(this.chat.reply.closed);
        Assert.assertEquals(2, this.exchange.written.size());
    }

    @Test
    public void closesReplyWhenClientLeavesBeforeStreamOpens() throws IOException {
        this.chat.reply.thenEmptyPolls(1);
        this.exchange.clientGone = true;
        RouteCalls.complete(this.chat, this.exchange, RouteCalls.STREAMED);
        Assert.assertTrue(this.chat.reply.closed);
        Assert.assertFalse(this.exchange.streamOpened);
    }

    @Test
    public void closesReplyWhenClientLeavesDuringSteadyText() throws IOException {
        this.chat.reply.thenAfter(CHECK_INTERVAL_MS / 2, ChatEvent.text("a"))
            .thenAfter(CHECK_INTERVAL_MS / 2, ChatEvent.text("b"));
        this.exchange.clientGone = true;
        RouteCalls.complete(this.chat, this.exchange, RouteCalls.WHOLE);
        Assert.assertTrue(this.chat.reply.closed);
    }

    @Test
    public void closesReplyWhenChunkCannotBeWritten() {
        this.chat.reply.then(ChatEvent.text("Hi"));
        this.exchange.failingWrite = 1;

        Assert.assertThrows(IOException.class,
                () -> RouteCalls.complete(this.chat, this.exchange, RouteCalls.STREAMED));

        Assert.assertTrue(this.chat.reply.closed);
    }

    @Test
    public void closesReplyWhenKeepAliveCannotBeWritten() {
        this.chat.reply.then(ChatEvent.text("Hi")).thenEmptyPolls(15);
        this.exchange.failingWrite = 2;

        Assert.assertThrows(IOException.class,
                () -> RouteCalls.complete(this.chat, this.exchange, RouteCalls.STREAMED));

        Assert.assertTrue(this.chat.reply.closed);
    }

    @Test
    public void closesReplyWhenFirstKeepAliveCannotBeWritten() {
        this.chat.reply.thenEmptyPolls(15);
        this.exchange.failingWrite = 0;

        Assert.assertThrows(IOException.class,
                () -> RouteCalls.complete(this.chat, this.exchange, RouteCalls.STREAMED));

        Assert.assertTrue(this.chat.reply.closed);
    }

    @Test
    public void closesReplyWhenWholeAnswerCannotBeWritten() {
        this.chat.reply.then(FINISHED);
        this.exchange.failingWrite = 0;

        Assert.assertThrows(IOException.class, () -> RouteCalls.complete(this.chat, this.exchange, RouteCalls.WHOLE));

        Assert.assertTrue(this.chat.reply.closed);
    }

    @Test
    public void closesReplyAfterFullAnswer() throws IOException {
        this.chat.reply.then(FINISHED);

        RouteCalls.complete(this.chat, this.exchange, RouteCalls.WHOLE);

        Assert.assertTrue(this.chat.reply.closed);
    }

    @Test
    public void endsConnectionWithoutAnswerWhenCancelled() {
        this.chat.reply.then(CANCELLED);

        Assert.assertThrows(IOException.class, () -> RouteCalls.complete(this.chat, this.exchange, RouteCalls.WHOLE));

        Assert.assertNull(this.exchange.response);
    }

    @Test
    public void endsStreamWithoutErrorEventWhenCancelled() {
        this.chat.reply.then(ChatEvent.text("Hi")).then(CANCELLED);

        Assert.assertThrows(IOException.class,
                () -> RouteCalls.complete(this.chat, this.exchange, RouteCalls.STREAMED));

        Assert.assertEquals(2, this.exchange.written.size());
    }

    @Test
    public void closesReplyAndKeepsInterruptWhenInterrupted() {
        this.chat.reply.thenInterrupt();

        Assert.assertThrows(InterruptedIOException.class,
                () -> RouteCalls.complete(this.chat, this.exchange, RouteCalls.WHOLE));

        Assert.assertTrue(Thread.interrupted());
        Assert.assertTrue(this.chat.reply.closed);
    }

}
