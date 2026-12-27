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
import java.util.List;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.ChatEvent;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFinish;
import app.hxreborn.extension.deepseek.localapi.chat.ChatUsage;
import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;

public final class StreamedAnswerTest {

    private static final String DONE = "[DONE]";

    private static final String KEEP_ALIVE = ": keep-alive";

    private static final ChatEvent FINISHED = ChatEvent.finished(new ChatFinish(FinishReason.STOP, null));

    private static final ChatEvent FINISHED_WITH_USAGE = ChatEvent
        .finished(new ChatFinish(FinishReason.LENGTH, new ChatUsage(7, 11, 18)));

    private final FakeChatService chat = new FakeChatService();

    private final FakeHttpExchange exchange = new FakeHttpExchange();

    @Test
    public void writesEveryFieldOfTextChunk() throws IOException, JSONException {
        this.chat.reply.then(ChatEvent.text("Hi")).then(FINISHED);

        stream(RouteCalls.STREAMED);

        JSONObject chunk = this.exchange.chunk(1);
        Object id = chunk.remove("id");
        String expected = "{\"object\":\"chat.completion.chunk\",\"created\":1700000000,"
                + "\"model\":\"deepseek-chat\",\"choices\":[{\"index\":0,\"delta\":{\"content\":\"Hi\"},"
                + "\"logprobs\":null,\"finish_reason\":null}]}";
        Assert.assertTrue(((String) id).matches("chatcmpl-[0-9a-f]{24}"));
        JsonAssert.assertSame(expected, chunk);
    }

    @Test
    public void ordersRoleReasoningContentAndFinish() throws IOException, JSONException {
        this.chat.reply.then(ChatEvent.reasoning("Think")).then(ChatEvent.text("Answer")).then(FINISHED);

        stream(RouteCalls.STREAMED);

        Assert.assertEquals(5, this.exchange.written.size());
        assertDelta("{\"role\":\"assistant\",\"content\":\"\"}", 0);
        assertDelta("{\"reasoning_content\":\"Think\"}", 1);
        assertDelta("{\"content\":\"Answer\"}", 2);
        assertDelta("{}", 3);
        Assert.assertEquals(DONE, this.exchange.written.get(4));
    }

    @Test
    public void setsFinishReasonOnlyOnFinishingChunk() throws IOException, JSONException {
        this.chat.reply.then(ChatEvent.text("Hi")).then(FINISHED);

        stream(RouteCalls.STREAMED);

        Assert.assertTrue(choice(0).isNull("finish_reason"));
        Assert.assertTrue(choice(1).isNull("finish_reason"));
        Assert.assertEquals("stop", choice(2).getString("finish_reason"));
    }

    @Test
    public void repeatsIdInEveryChunk() throws IOException, JSONException {
        this.chat.reply.then(ChatEvent.text("Hi")).then(FINISHED_WITH_USAGE);

        stream(RouteCalls.STREAMED_WITH_USAGE);

        String id = this.exchange.chunk(0).getString("id");
        for (int index = 1; index < this.exchange.written.size() - 1; index++) {
            Assert.assertEquals(id, this.exchange.chunk(index).getString("id"));
        }
    }

    @Test
    public void streamsEmptyAnswer() throws IOException {
        this.chat.reply.then(FINISHED);

        stream(RouteCalls.STREAMED);

        Assert.assertEquals(3, this.exchange.written.size());
    }

    @Test
    public void writesRequestedUsageBeforeDone() throws IOException, JSONException {
        this.chat.reply.then(FINISHED_WITH_USAGE);

        stream(RouteCalls.STREAMED_WITH_USAGE);

        Assert.assertEquals(4, this.exchange.written.size());
        Assert.assertEquals(0, this.exchange.chunk(2).getJSONArray("choices").length());
        Assert.assertEquals(18, this.exchange.chunk(2).getJSONObject("usage").getInt("total_tokens"));
        Assert.assertEquals(DONE, this.exchange.written.get(3));
    }

    @Test
    public void writesNullUsageInEarlierChunksWhenRequested() throws IOException, JSONException {
        this.chat.reply.then(FINISHED_WITH_USAGE);

        stream(RouteCalls.STREAMED_WITH_USAGE);

        Assert.assertTrue(this.exchange.chunk(0).has("usage") && this.exchange.chunk(0).isNull("usage"));
        Assert.assertTrue(this.exchange.chunk(1).has("usage") && this.exchange.chunk(1).isNull("usage"));
    }

    @Test
    public void omitsUsageThatWasNotRequested() throws IOException, JSONException {
        this.chat.reply.then(FINISHED_WITH_USAGE);

        stream(RouteCalls.STREAMED);

        Assert.assertEquals(3, this.exchange.written.size());
        Assert.assertFalse(this.exchange.chunk(1).has("usage"));
    }

    @Test
    public void omitsUsageChunkWhenUnknown() throws IOException {
        this.chat.reply.then(FINISHED);

        stream(RouteCalls.STREAMED_WITH_USAGE);

        Assert.assertEquals(3, this.exchange.written.size());
    }

    @Test
    public void joinsSurrogatePairSplitBetweenDeltas() throws IOException, JSONException {
        this.chat.reply.then(ChatEvent.text("a\uD83D")).then(ChatEvent.text("\uDE00b")).then(FINISHED);

        stream(RouteCalls.STREAMED);

        assertDelta("{\"content\":\"a\"}", 1);
        assertDelta("{\"content\":\"\uD83D\uDE00b\"}", 2);
    }

    @Test
    public void replacesLoneSurrogates() throws IOException, JSONException {
        this.chat.reply.then(ChatEvent.text("a\uDE00")).then(FINISHED);
        stream(RouteCalls.STREAMED);
        assertDelta("{\"content\":\"a\uFFFD\"}", 1);
    }

    @Test
    public void writesTextWithLineBreaksOnOneLine() throws IOException, JSONException {
        this.chat.reply.then(ChatEvent.text("a\r\n\nb\u0000")).then(FINISHED);
        stream(RouteCalls.STREAMED);
        Assert.assertFalse(this.exchange.written.get(1).contains("\n"));
        Assert.assertEquals("a\r\n\nb\u0000", this.exchange.delta(1).getString("content"));
    }

    @Test
    public void sendsKeepAliveAfterFifteenIdleSeconds() throws IOException {
        this.chat.reply.then(ChatEvent.text("Hi")).thenEmptyPolls(15).then(FINISHED);

        stream(RouteCalls.STREAMED);

        Assert.assertEquals(KEEP_ALIVE, this.exchange.written.get(2));
    }

    @Test
    public void repeatsKeepAliveEveryFifteenIdleSeconds() throws IOException {
        this.chat.reply.then(ChatEvent.text("Hi")).thenEmptyPolls(44).then(FINISHED);

        stream(RouteCalls.STREAMED);

        Assert.assertEquals(List.of(KEEP_ALIVE, KEEP_ALIVE), this.exchange.written.subList(2, 4));
        Assert.assertEquals(6, this.exchange.written.size());
    }

    @Test
    public void restartsKeepAliveIntervalAfterEvent() throws IOException {
        this.chat.reply.then(ChatEvent.text("a"))
            .thenEmptyPolls(14)
            .then(ChatEvent.text("b"))
            .thenEmptyPolls(14)
            .then(FINISHED);

        stream(RouteCalls.STREAMED);

        Assert.assertFalse(this.exchange.written.contains(KEEP_ALIVE));
    }

    @Test
    public void opensStreamWithKeepAliveAfterFifteenSilentSeconds() throws IOException, JSONException {
        this.chat.reply.thenEmptyPolls(15).then(ChatEvent.text("Hi")).then(FINISHED);

        stream(RouteCalls.STREAMED);

        Assert.assertEquals(5, this.exchange.written.size());
        Assert.assertEquals(KEEP_ALIVE, this.exchange.written.get(0));
        assertDelta("{\"role\":\"assistant\",\"content\":\"\"}", 1);
        assertDelta("{\"content\":\"Hi\"}", 2);
        Assert.assertEquals(DONE, this.exchange.written.get(4));
    }

    @Test
    public void repeatsKeepAliveBeforeFirstEvent() throws IOException {
        this.chat.reply.thenEmptyPolls(59).then(FINISHED);

        stream(RouteCalls.STREAMED);

        Assert.assertEquals(List.of(KEEP_ALIVE, KEEP_ALIVE, KEEP_ALIVE), this.exchange.written.subList(0, 3));
        Assert.assertEquals(6, this.exchange.written.size());
    }

    private void stream(String body) throws IOException {
        RouteCalls.complete(this.chat, this.exchange, body);
    }

    private JSONObject choice(int index) throws JSONException {
        return this.exchange.chunk(index).getJSONArray("choices").getJSONObject(0);
    }

    private void assertDelta(String expected, int index) throws JSONException {
        JsonAssert.assertSame(expected, this.exchange.delta(index));
    }

}
