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
package app.hxreborn.extension.deepseek.localapi;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import app.hxreborn.extension.deepseek.localapi.chat.ChatCall;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFinish;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRequest;
import app.hxreborn.extension.deepseek.localapi.chat.ChatSink;
import app.hxreborn.extension.deepseek.localapi.chat.ChatUsage;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;

final class ScriptedCall implements ChatCall {

    private static final long CANCEL_DEADLINE_MS = 10_000L;

    final ChatRequest request;

    final ChatSink sink;

    private final CountDownLatch cancelled = new CountDownLatch(1);

    ScriptedCall(ChatRequest request, ChatSink sink) {
        this.request = request;
        this.sink = sink;
    }

    @Override
    public void cancel() {
        this.cancelled.countDown();
        fail(FailureKind.CANCELLED, 0L);
    }

    void answer(String text) {
        this.sink.text(text);
        finish(null);
    }

    void finish(ChatUsage usage) {
        this.sink.finished(new ChatFinish(FinishReason.STOP, usage));
    }

    void fail(FailureKind kind, long retryAfterMs) {
        this.sink.failed(new ChatFailure(kind, "Scripted failure", retryAfterMs));
    }

    boolean awaitCancel() throws InterruptedException {
        return this.cancelled.await(CANCEL_DEADLINE_MS, TimeUnit.MILLISECONDS);
    }

}
