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

import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.chat.ChatClock;
import app.hxreborn.extension.deepseek.localapi.chat.ChatEvent;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFinish;
import app.hxreborn.extension.deepseek.localapi.server.EventStream;
import app.hxreborn.extension.deepseek.localapi.server.HttpExchange;

final class StreamedAnswer implements CompletionAnswer {

    private static final long KEEP_ALIVE_INTERVAL_MS = 15_000L;

    private final HttpExchange exchange;

    private final CompletionJson json;

    private final boolean includeUsage;

    private final ChatClock elapsedClock;

    private final SurrogatePairJoiner reasoning = new SurrogatePairJoiner();

    private final SurrogatePairJoiner content = new SurrogatePairJoiner();

    private EventStream stream;

    private long lastWriteMs;

    StreamedAnswer(HttpExchange exchange, CompletionJson json, boolean includeUsage, ChatClock elapsedClock) {
        this.exchange = exchange;
        this.json = json;
        this.includeUsage = includeUsage;
        this.elapsedClock = elapsedClock;
    }

    @Override
    public void write(ChatEvent event) throws IOException {
        switch (event.kind) {
            case REASONING:
                open();
                sendDelta("reasoning_content", this.reasoning.append(event.text));
                break;
            case TEXT:
                open();
                sendDelta("content", this.content.append(event.text));
                break;
            case FINISHED:
                open();
                finish(event.finish);
                break;
            case FAILED:
            default:
                fail(event.failure);
                break;
        }
        this.lastWriteMs = this.elapsedClock.nowMs();
    }

    @Override
    public void keepAlive() throws IOException {
        long nowMs = this.elapsedClock.nowMs();
        if (this.stream != null && nowMs - this.lastWriteMs >= KEEP_ALIVE_INTERVAL_MS) {
            this.stream.comment("keep-alive");
            this.lastWriteMs = nowMs;
        }
    }

    private void open() throws IOException {
        if (this.stream != null) {
            return;
        }
        this.stream = this.exchange.openEventStream();
        sendChunk(new JsonFields().with("role", "assistant").with("content", "").json(), JSONObject.NULL);
    }

    private void sendDelta(String field, String text) throws IOException {
        if (!text.isEmpty()) {
            sendChunk(new JsonFields().with(field, text).json(), JSONObject.NULL);
        }
    }

    private void sendChunk(JSONObject delta, Object finishReason) throws IOException {
        JsonFields chunk = this.json.chunk(delta, finishReason);
        if (this.includeUsage) {
            chunk.with("usage", JSONObject.NULL);
        }
        this.stream.data(chunk.json().toString());
    }

    private void finish(ChatFinish finish) throws IOException {
        sendChunk(new JSONObject(), CompletionJson.finishReason(finish.reason));
        if (this.includeUsage && CompletionJson.isKnown(finish.usage)) {
            this.stream.data(this.json.usageChunk(finish.usage).json().toString());
        }
        this.stream.data("[DONE]");
    }

    private void fail(ChatFailure failure) throws IOException {
        if (this.stream == null) {
            this.exchange.send(OpenAiErrors.failure(failure));
        } else {
            this.stream.data(OpenAiErrors.failureJson(failure));
        }
    }

}
