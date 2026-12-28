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

import org.json.JSONArray;
import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.chat.ChatClock;
import app.hxreborn.extension.deepseek.localapi.chat.ChatEvent;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatUsage;
import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;
import app.hxreborn.extension.deepseek.localapi.server.EventStream;
import app.hxreborn.extension.deepseek.localapi.server.HttpExchange;

final class StreamedAnswer implements CompletionAnswer {

    private final HttpExchange exchange;

    private final CompletionJson json;

    private final boolean includeUsage;

    private final ChatClock elapsedClock;

    private final long keepAliveIntervalMs;

    private final AnswerText text;

    private final SurrogatePairJoiner reasoning = new SurrogatePairJoiner();

    private final SurrogatePairJoiner content = new SurrogatePairJoiner();

    private EventStream stream;

    private boolean answerBegun;

    private long lastWriteMs;

    StreamedAnswer(HttpExchange exchange, CompletionJson json, CompletionRequest request, ChatClock elapsedClock,
            long keepAliveIntervalMs) {
        this.exchange = exchange;
        this.json = json;
        this.includeUsage = request.includeUsage;
        this.text = new AnswerText(request);
        this.elapsedClock = elapsedClock;
        this.keepAliveIntervalMs = keepAliveIntervalMs;
        this.lastWriteMs = elapsedClock.nowMs();
    }

    @Override
    public void write(ChatEvent event) throws IOException {
        switch (event.kind) {
            case REASONING:
                beginAnswer();
                sendDelta("reasoning_content", this.reasoning.append(event.text));
                break;
            case TEXT:
                beginAnswer();
                sendDelta("content", this.content.append(this.text.append(event.text)));
                if (this.text.isStopped()) {
                    finish(FinishReason.STOP, null);
                }
                break;
            case FINISHED:
                beginAnswer();
                finish(event.finish.reason, event.finish.usage);
                break;
            case FAILED:
            default:
                fail(event.failure);
                break;
        }
    }

    @Override
    public boolean isComplete() {
        return this.text.isStopped();
    }

    @Override
    public void keepAlive() throws IOException {
        long nowMs = this.elapsedClock.nowMs();
        if (nowMs - this.lastWriteMs >= this.keepAliveIntervalMs) {
            openStream();
            this.stream.comment("keep-alive");
            this.lastWriteMs = nowMs;
        }
    }

    private void openStream() throws IOException {
        if (this.stream == null) {
            this.stream = this.exchange.openEventStream();
        }
    }

    private void beginAnswer() throws IOException {
        if (this.answerBegun) {
            return;
        }
        this.answerBegun = true;
        openStream();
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
        send(chunk.json().toString());
    }

    private void sendToolCall(int index, ToolCall call) throws IOException {
        JSONObject item = CompletionJson.toolCall(call).with("index", index).json();
        sendChunk(new JsonFields().with("tool_calls", new JSONArray().put(item)).json(), JSONObject.NULL);
    }

    private void send(String payload) throws IOException {
        this.stream.data(payload);
        this.lastWriteMs = this.elapsedClock.nowMs();
    }

    private void finish(FinishReason reason, ChatUsage usage) throws IOException {
        AnswerEnd end = this.text.finish(reason);
        sendDelta("content", this.content.append(end.text));
        for (int index = 0; index < end.calls.size(); index++) {
            sendToolCall(index, end.calls.get(index));
        }
        sendChunk(new JSONObject(), CompletionJson.finishReason(end));
        if (this.includeUsage && CompletionJson.isKnown(usage)) {
            send(this.json.usageChunk(usage).json().toString());
        }
        send("[DONE]");
    }

    private void fail(ChatFailure failure) throws IOException {
        if (this.stream == null) {
            this.exchange.send(OpenAiErrors.failure(failure));
        } else {
            send(OpenAiErrors.failureJson(failure));
        }
    }

}
