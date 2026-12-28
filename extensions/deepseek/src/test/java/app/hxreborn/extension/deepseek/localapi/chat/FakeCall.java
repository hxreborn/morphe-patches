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
package app.hxreborn.extension.deepseek.localapi.chat;

import java.util.concurrent.atomic.AtomicInteger;

final class FakeCall implements ChatCall {

    final ChatRequest request;

    final ChatSink sink;

    private final AtomicInteger cancels = new AtomicInteger();

    private Exception cancelFailure;

    FakeCall(ChatRequest request, ChatSink sink) {
        this.request = request;
        this.sink = sink;
    }

    @Override
    public void cancel() {
        this.cancels.incrementAndGet();
        if (this.cancelFailure != null) {
            FakeCall.<RuntimeException>throwUndeclared(this.cancelFailure);
        }
    }

    void failCancel(Exception failure) {
        this.cancelFailure = failure;
    }

    int cancelCount() {
        return this.cancels.get();
    }

    void finish() {
        this.sink.finished(new ChatFinish(FinishReason.STOP, null));
    }

    void fail(FailureKind kind, long retryAfterMs) {
        this.sink.failed(new ChatFailure(kind, "scripted failure", retryAfterMs));
    }

    @SuppressWarnings("unchecked")
    static <T extends Throwable> void throwUndeclared(Throwable failure) throws T {
        throw (T) failure;
    }

}
