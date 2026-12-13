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
package app.hxreborn.extension.outlook.summarize.chat;

import java.util.ArrayList;
import java.util.List;

import android.os.Handler;
import android.os.SystemClock;

public final class ChatRequest implements ChatProgressListener {

    static final long MIN_FLUSH_INTERVAL_MS = 50;

    static final int CHARS_PER_EXTRA_MS = 160;

    private final Handler mainThread;

    private final Runnable flush;

    private final Runnable deliver = this::deliver;

    private final StringBuilder thinking = new StringBuilder();

    private final StringBuilder answer = new StringBuilder();

    private String thinkingText = "";

    private String answerText = "";

    private final RequestLog log;

    private final RequestKind kind;

    private volatile Exchange lastExchange;

    private final List<ChatCall> calls = new ArrayList<>();

    private boolean scheduled;

    private boolean closed;

    private boolean stopped;

    private long lastFlushAt;

    public ChatRequest(Handler mainThread, Runnable flush, RequestLog log, RequestKind kind) {
        this.mainThread = mainThread;
        this.flush = flush;
        this.log = log;
        this.kind = kind;
    }

    @Override
    public void onThinking(String delta) {
        append(this.thinking, delta);
    }

    @Override
    public void onAnswer(String delta) {
        append(this.answer, delta);
    }

    public synchronized String thinking() {
        if (this.thinkingText.length() != this.thinking.length()) {
            this.thinkingText = this.thinking.toString();
        }
        return this.thinkingText;
    }

    public synchronized String answer() {
        if (this.answerText.length() != this.answer.length()) {
            this.answerText = this.answer.toString();
        }
        return this.answerText;
    }

    public synchronized boolean isClosed() {
        return this.closed;
    }

    public ChatReply stream(ChatCall call, List<ChatMessage> messages) {
        return send(call, messages, true);
    }

    public ChatReply complete(ChatCall call, List<ChatMessage> messages) {
        return send(call, messages, false);
    }

    public ModelList listModels(ChatCall call) {
        if (!attach(call)) {
            return ModelList.failure(ChatReply.failure(ChatFailure.CANCELLED));
        }
        Exchange exchange = recordExchange(call);
        ModelList found = null;
        try {
            found = call.listModels();
            return found;
        } finally {
            detach(call);
            ChatReply failure = (found != null) ? found.failure() : null;
            this.log.record(this.kind, call.config(), exchange, failure,
                    (found != null && failure == null) ? "" : endedBy(failure));
        }
    }

    public Exchange lastExchange() {
        return this.lastExchange;
    }

    private ChatReply send(ChatCall call, List<ChatMessage> messages, boolean streamed) {
        if (!attach(call)) {
            return ChatReply.failure(ChatFailure.CANCELLED);
        }
        Exchange exchange = recordExchange(call);
        ChatReply reply = null;
        try {
            reply = streamed ? call.stream(messages, this) : call.complete(messages);
            return reply;
        } finally {
            detach(call);
            this.log.record(this.kind, call.config(), exchange, reply, endedBy(reply));
        }
    }

    private Exchange recordExchange(ChatCall call) {
        Exchange exchange = new Exchange();
        call.recordExchange(exchange);
        this.lastExchange = exchange;
        return exchange;
    }

    private synchronized boolean attach(ChatCall attached) {
        if (this.closed) {
            return false;
        }
        this.calls.add(attached);
        return true;
    }

    private synchronized void detach(ChatCall detached) {
        this.calls.remove(detached);
    }

    public void stop() {
        synchronized (this) {
            this.stopped = true;
        }
        close();
    }

    private synchronized String endedBy(ChatReply reply) {
        if (!this.closed || (reply != null && reply.failure() != ChatFailure.CANCELLED)) {
            return "";
        }
        return this.stopped ? LoggedRequest.STOPPED : LoggedRequest.CLOSED;
    }

    public void close() {
        List<ChatCall> attached;
        synchronized (this) {
            this.closed = true;
            attached = new ArrayList<>(this.calls);
            this.calls.clear();
            this.mainThread.removeCallbacks(this.deliver);
        }
        for (ChatCall call : attached) {
            call.cancel();
        }
    }

    static long flushInterval(int shownChars) {
        return Math.max(MIN_FLUSH_INTERVAL_MS, shownChars / CHARS_PER_EXTRA_MS);
    }

    private synchronized void append(StringBuilder target, String delta) {
        if (this.closed || delta.isEmpty()) {
            return;
        }
        target.append(delta);
        if (this.scheduled || this.flush == null) {
            return;
        }
        this.scheduled = true;
        long due = this.lastFlushAt + flushInterval(this.thinking.length() + this.answer.length());
        this.mainThread.postAtTime(this.deliver, Math.max(due, SystemClock.uptimeMillis()));
    }

    private void deliver() {
        synchronized (this) {
            this.scheduled = false;
            this.lastFlushAt = SystemClock.uptimeMillis();
            if (this.closed) {
                return;
            }
        }
        this.flush.run();
    }

}
