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

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public final class ChatQueue implements ChatService {

    private static final int DEFAULT_MAX_WAITING = 4;

    private static final long DEFAULT_MAX_WAIT_MS = 60_000L;

    private static final long DEFAULT_COOLDOWN_MS = 30_000L;

    private static final long VERIFICATION_COOLDOWN_MS = 60_000L;

    private static final long MAX_COOLDOWN_MS = 600_000L;

    private static final long QUEUE_FULL_RETRY_MS = 5_000L;

    private final Object lock = new Object();

    private final Deque<QueuedReply> waiting = new ArrayDeque<>();

    private final ChatBackend backend;

    private final ChatClock clock;

    private final int maxWaiting;

    private final long maxWaitMs;

    private final long cooldownMs;

    private QueuedReply running;

    private FailureKind cooldownKind;

    private long cooldownEndMs;

    public ChatQueue(ChatBackend backend, ChatClock clock) {
        this(backend, clock, DEFAULT_MAX_WAITING, DEFAULT_MAX_WAIT_MS, DEFAULT_COOLDOWN_MS);
    }

    ChatQueue(ChatBackend backend, ChatClock clock, int maxWaiting, long maxWaitMs, long cooldownMs) {
        this.backend = backend;
        this.clock = clock;
        this.maxWaiting = maxWaiting;
        this.maxWaitMs = maxWaitMs;
        this.cooldownMs = cooldownMs;
    }

    @Override
    public List<ChatModel> models() throws ChatFailure {
        return this.backend.models();
    }

    @Override
    public ChatReply open(ChatRequest request) {
        QueuedReply reply;
        synchronized (this.lock) {
            long nowMs = this.clock.nowMs();
            reply = new QueuedReply(this, request, nowMs);
            failExpired(nowMs);
            if (isCoolingDown(nowMs)) {
                reply.add(ChatEvent.failed(cooldownFailure(nowMs)));
                return reply;
            }
            if (this.running != null) {
                enqueue(reply);
                return reply;
            }
            this.running = reply;
        }
        start(reply);
        return reply;
    }

    long remainingWaitMs(QueuedReply reply) {
        synchronized (this.lock) {
            long nowMs = this.clock.nowMs();
            failExpired(nowMs);
            if (!this.waiting.contains(reply)) {
                return Long.MAX_VALUE;
            }
            return this.maxWaitMs - (nowMs - reply.openedAtMs);
        }
    }

    void deliver(QueuedReply reply, ChatEvent delta) {
        synchronized (this.lock) {
            if (this.running == reply) {
                reply.add(delta);
            }
        }
    }

    void complete(QueuedReply reply, ChatFinish finish) {
        if (finish == null) {
            fail(reply, null);
            return;
        }
        start(release(reply, ChatEvent.finished(finish)));
    }

    void fail(QueuedReply reply, ChatFailure failure) {
        ChatFailure reported = (failure != null) ? failure : backendFailure();
        start(release(reply, ChatEvent.failed(reported)));
    }

    void close(QueuedReply reply) {
        ChatCall call;
        synchronized (this.lock) {
            if (reply.isEnded()) {
                return;
            }
            this.waiting.remove(reply);
            reply.discardUnread();
            reply.add(ChatEvent.failed(cancelledFailure()));
            call = reply.call();
        }
        cancel(reply, call);
    }

    private void enqueue(QueuedReply reply) {
        if (this.waiting.size() < this.maxWaiting) {
            this.waiting.addLast(reply);
        } else {
            reply.add(ChatEvent.failed(new ChatFailure(FailureKind.QUEUE_FULL,
                    "Too many requests are waiting. Try again later.", QUEUE_FULL_RETRY_MS)));
        }
    }

    private void start(QueuedReply first) {
        QueuedReply next = first;
        while (next != null) {
            next = send(next);
        }
    }

    private QueuedReply send(QueuedReply reply) {
        if (isClosed(reply)) {
            return release(reply, ChatEvent.failed(cancelledFailure()));
        }
        ChatCall call;
        try {
            call = this.backend.send(reply.request, reply);
        } catch (Throwable ex) {
            return release(reply, ChatEvent.failed(backendFailure()));
        }
        boolean closedDuringSend;
        synchronized (this.lock) {
            reply.attach(call);
            closedDuringSend = this.running == reply && reply.isEnded();
        }
        if (closedDuringSend) {
            cancel(reply, call);
        }
        return null;
    }

    private boolean isClosed(QueuedReply reply) {
        synchronized (this.lock) {
            return reply.isEnded();
        }
    }

    private void cancel(QueuedReply reply, ChatCall call) {
        if (call == null) {
            return;
        }
        try {
            call.cancel();
        } catch (Throwable ex) {
            fail(reply, backendFailure());
        }
    }

    private QueuedReply release(QueuedReply reply, ChatEvent terminal) {
        synchronized (this.lock) {
            if (this.running != reply) {
                return null;
            }
            long nowMs = this.clock.nowMs();
            reply.add(terminal);
            failExpired(nowMs);
            if (needsCooldown(terminal.failure)) {
                beginCooldown(terminal.failure, nowMs);
            }
            this.running = this.waiting.pollFirst();
            return this.running;
        }
    }

    private void failExpired(long nowMs) {
        while (!this.waiting.isEmpty() && nowMs - this.waiting.peekFirst().openedAtMs >= this.maxWaitMs) {
            this.waiting.removeFirst()
                .add(ChatEvent
                    .failed(new ChatFailure(FailureKind.TIMEOUT, "The request waited too long for earlier requests.")));
        }
    }

    private void beginCooldown(ChatFailure failure, long nowMs) {
        long defaultMs = (failure.kind == FailureKind.VERIFICATION_NEEDED) ? VERIFICATION_COOLDOWN_MS : this.cooldownMs;
        long requestedMs = (failure.retryAfterMs > 0L) ? failure.retryAfterMs : defaultMs;
        this.cooldownKind = failure.kind;
        this.cooldownEndMs = nowMs + Math.min(requestedMs, MAX_COOLDOWN_MS);
        while (!this.waiting.isEmpty()) {
            this.waiting.removeFirst().add(ChatEvent.failed(cooldownFailure(nowMs)));
        }
    }

    private boolean isCoolingDown(long nowMs) {
        return this.cooldownKind != null && nowMs < this.cooldownEndMs;
    }

    private ChatFailure cooldownFailure(long nowMs) {
        return new ChatFailure(this.cooldownKind, cooldownMessage(this.cooldownKind), this.cooldownEndMs - nowMs);
    }

    private static String cooldownMessage(FailureKind kind) {
        switch (kind) {
            case RATE_LIMITED:
                return "DeepSeek is limiting this account. Try again later.";
            case VERIFICATION_NEEDED:
                return "DeepSeek asks for a verification.";
            default:
                return "DeepSeek is busy. Try again later.";
        }
    }

    private static boolean needsCooldown(ChatFailure failure) {
        return failure != null && (failure.kind == FailureKind.RATE_LIMITED || failure.kind == FailureKind.UPSTREAM_BUSY
                || failure.kind == FailureKind.VERIFICATION_NEEDED);
    }

    private static ChatFailure cancelledFailure() {
        return new ChatFailure(FailureKind.CANCELLED, "The request was cancelled.");
    }

    private static ChatFailure backendFailure() {
        return new ChatFailure(FailureKind.UPSTREAM_ERROR, "The request to DeepSeek failed.");
    }

}
