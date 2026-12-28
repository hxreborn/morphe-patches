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

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

final class AnsweringBackend implements ChatBackend {

    private final ExecutorService executor;

    private final AtomicInteger active = new AtomicInteger();

    private final AtomicInteger overlaps = new AtomicInteger();

    AnsweringBackend(ExecutorService executor) {
        this.executor = executor;
    }

    @Override
    public List<ChatModel> models() {
        return FakeBackend.MODELS;
    }

    @Override
    public ChatCall send(ChatRequest request, ChatSink sink) {
        if (this.active.incrementAndGet() > 1) {
            this.overlaps.incrementAndGet();
        }
        AtomicBoolean cancelled = new AtomicBoolean();
        this.executor.execute(() -> answer(sink, cancelled));
        return () -> cancelled.set(true);
    }

    int activeCount() {
        return this.active.get();
    }

    int overlapCount() {
        return this.overlaps.get();
    }

    private void answer(ChatSink sink, AtomicBoolean cancelled) {
        sink.reasoning("thought");
        sink.text("answer");
        this.active.decrementAndGet();
        if (cancelled.get()) {
            sink.failed(new ChatFailure(FailureKind.CANCELLED, "cancelled"));
        } else {
            sink.finished(new ChatFinish(FinishReason.STOP, null));
        }
    }

}
