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
import java.util.regex.Pattern;

import app.hxreborn.extension.deepseek.localapi.chat.ChatClock;
import app.hxreborn.extension.deepseek.localapi.chat.ChatEvent;
import app.hxreborn.extension.deepseek.localapi.chat.ChatEventKind;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatReply;
import app.hxreborn.extension.deepseek.localapi.chat.ChatService;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.server.HttpExchange;
import app.hxreborn.extension.deepseek.localapi.server.HttpHandler;
import app.hxreborn.extension.deepseek.localapi.server.HttpRequest;

final class ChatCompletions implements HttpHandler {

    private static final long POLL_TIMEOUT_MS = 1000L;

    private static final long CLIENT_CHECK_INTERVAL_MS = 1000L;

    private static final long SECOND_MS = 1000L;

    private static final Pattern JSON_TYPE = Pattern.compile("application/([^\\s/;,]+\\+)?json\\s*(;.*)?",
            Pattern.CASE_INSENSITIVE);

    private final ChatService chat;

    private final ChatClock wallClock;

    private final ChatClock elapsedClock;

    private final long keepAliveIntervalMs;

    ChatCompletions(ChatService chat, ChatClock wallClock, ChatClock elapsedClock, long keepAliveIntervalMs) {
        this.chat = chat;
        this.wallClock = wallClock;
        this.elapsedClock = elapsedClock;
        this.keepAliveIntervalMs = keepAliveIntervalMs;
    }

    @Override
    public void handle(HttpRequest request, HttpExchange exchange) throws IOException {
        if (!mayBeJson(request.header("content-type"))) {
            exchange.send(OpenAiErrors.unsupportedMediaType());
            return;
        }
        CompletionRequest completion;
        try {
            completion = CompletionRequestParser.parse(request.bodyText());
        } catch (ChatFailure ex) {
            exchange.send(OpenAiErrors.failure(ex));
            return;
        }
        CompletionAnswer answer = answer(completion, exchange);
        try (ChatReply reply = this.chat.open(completion.chat)) {
            forward(reply, answer, exchange);
        }
    }

    private static boolean mayBeJson(String contentType) {
        return contentType == null || JSON_TYPE.matcher(contentType).matches();
    }

    private CompletionAnswer answer(CompletionRequest completion, HttpExchange exchange) {
        CompletionJson json = new CompletionJson(OpenAiId.create("chatcmpl-"), this.wallClock.nowMs() / SECOND_MS,
                completion.chat.model);
        if (completion.stream) {
            return new StreamedAnswer(exchange, json, completion, this.elapsedClock, this.keepAliveIntervalMs);
        }
        return new WholeAnswer(exchange, json, completion);
    }

    private void forward(ChatReply reply, CompletionAnswer answer, HttpExchange exchange) throws IOException {
        long lastCheckMs = this.elapsedClock.nowMs();
        while (true) {
            ChatEvent event = poll(reply);
            long nowMs = this.elapsedClock.nowMs();
            if (event == null || nowMs - lastCheckMs >= CLIENT_CHECK_INTERVAL_MS) {
                if (exchange.clientGone()) {
                    return;
                }
                lastCheckMs = nowMs;
            }
            if (event != null) {
                if (event.kind == ChatEventKind.FAILED && event.failure.kind == FailureKind.CANCELLED) {
                    throw new IOException("The chat was cancelled");
                }
                answer.write(event);
                if (event.isTerminal() || answer.isComplete()) {
                    return;
                }
            }
            answer.keepAlive();
        }
    }

    private ChatEvent poll(ChatReply reply) throws InterruptedIOException {
        try {
            return reply.poll(Math.min(POLL_TIMEOUT_MS, this.keepAliveIntervalMs));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new InterruptedIOException("Interrupted while waiting for the reply");
        }
    }

}
