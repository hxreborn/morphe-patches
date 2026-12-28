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

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

final class QueuedReply implements ChatReply, ChatSink {

    final ChatRequest request;

    final long openedAtMs;

    private final ChatQueue queue;

    private final BlockingQueue<ChatEvent> events = new LinkedBlockingQueue<>();

    private ChatCall call;

    private boolean ended;

    private volatile boolean terminalRead;

    QueuedReply(ChatQueue queue, ChatRequest request, long openedAtMs) {
        this.queue = queue;
        this.request = request;
        this.openedAtMs = openedAtMs;
    }

    @Override
    public ChatEvent poll(long timeoutMs) throws InterruptedException {
        long timeoutNanos = TimeUnit.MILLISECONDS.toNanos(Math.max(0L, timeoutMs));
        long startNanos = System.nanoTime();
        long leftNanos = timeoutNanos;
        ChatEvent event = null;
        while (event == null && !this.terminalRead) {
            long queueWaitNanos = TimeUnit.MILLISECONDS.toNanos(this.queue.remainingWaitMs(this));
            event = this.events.poll(Math.min(leftNanos, queueWaitNanos), TimeUnit.NANOSECONDS);
            if (leftNanos == 0L) {
                break;
            }
            leftNanos = Math.max(0L, timeoutNanos - (System.nanoTime() - startNanos));
        }
        if (event != null && event.isTerminal()) {
            this.terminalRead = true;
        }
        return event;
    }

    @Override
    public void close() {
        this.queue.close(this);
    }

    @Override
    public void reasoning(String delta) {
        if (delta != null && !delta.isEmpty()) {
            this.queue.deliver(this, ChatEvent.reasoning(delta));
        }
    }

    @Override
    public void text(String delta) {
        if (delta != null && !delta.isEmpty()) {
            this.queue.deliver(this, ChatEvent.text(delta));
        }
    }

    @Override
    public void finished(ChatFinish finish) {
        this.queue.complete(this, finish);
    }

    @Override
    public void failed(ChatFailure failure) {
        this.queue.fail(this, failure);
    }

    void add(ChatEvent event) {
        if (!this.ended) {
            this.ended = event.isTerminal();
            this.events.add(event);
        }
    }

    void discardUnread() {
        this.events.clear();
    }

    boolean isEnded() {
        return this.ended;
    }

    ChatCall call() {
        return this.call;
    }

    void attach(ChatCall startedCall) {
        this.call = startedCall;
    }

}
