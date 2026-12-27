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
import java.util.Collections;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.ChatEvent;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFinish;
import app.hxreborn.extension.deepseek.localapi.chat.ChatUsage;
import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;

public final class ToolCallAnswerTest {

    private static final String WHOLE = RouteCalls.with(ToolFixtures.TOOLS);

    private static final String STREAMED = RouteCalls.with(ToolFixtures.TOOLS + ",\"stream\":true");

    private static final String ONE_CALL = ToolFixtures.block(ToolFixtures.WEATHER_CALL);

    private static final String TWO_CALLS = ToolFixtures.block(ToolFixtures.WEATHER_CALL, ToolFixtures.CLOCK_CALL);

    private static final String BROKEN = "<<<TOOL_CALLS>>>\n{\"calls\":[\n<<<END_TOOL_CALLS>>>";

    private final FakeChatService chat = new FakeChatService();

    private final FakeHttpExchange exchange = new FakeHttpExchange();

    @Test
    public void writesWholeCall() throws IOException, JSONException {
        JSONObject choice = whole(WHOLE, FinishReason.STOP, ONE_CALL);

        JSONObject message = choice.getJSONObject("message");
        String id = (String) message.getJSONArray("tool_calls").getJSONObject(0).remove("id");
        Assert.assertTrue(id, id.matches("call_[0-9a-f]{24}"));
        JsonAssert.assertSame(
                "{\"role\":\"assistant\",\"content\":null,\"tool_calls\":[{\"type\":\"function\","
                        + "\"function\":{\"name\":\"get_weather\",\"arguments\":\"{\\\"city\\\":\\\"Oslo\\\"}\"}}]}",
                message);
        Assert.assertEquals("tool_calls", choice.getString("finish_reason"));
    }

    @Test
    public void writesSeveralWholeCallsAfterText() throws IOException, JSONException {
        this.chat.reply.then(ChatEvent.reasoning("<<<TOOL_CALLS>>>"));

        JSONObject message = whole(WHOLE, FinishReason.STOP, "Let me look. ", TWO_CALLS).getJSONObject("message");

        Assert.assertEquals("<<<TOOL_CALLS>>>", message.getString("reasoning_content"));
        Assert.assertEquals("Let me look. ", message.getString("content"));
        Assert.assertEquals(2, message.getJSONArray("tool_calls").length());
    }

    @Test
    public void writesNullContentForBlankText() throws IOException, JSONException {
        Assert
            .assertTrue(whole(WHOLE, FinishReason.STOP, "\n\n" + ONE_CALL).getJSONObject("message").isNull("content"));
    }

    @Test
    public void writesBrokenWholeBlockAsContent() throws IOException, JSONException {
        assertPlainWhole(whole(WHOLE, FinishReason.STOP, "a", BROKEN), "a" + BROKEN, "stop");
    }

    @Test
    public void writesCutWholeBlockAsContent() throws IOException, JSONException {
        String cut = ONE_CALL.substring(0, ONE_CALL.length() - 1);

        assertPlainWhole(whole(WHOLE, FinishReason.LENGTH, cut), cut, "length");
    }

    @Test
    public void writesMarkersAsContentForChoiceNone() throws IOException, JSONException {
        String body = RouteCalls.with(ToolFixtures.TOOLS + ",\"tool_choice\":\"none\"");

        assertPlainWhole(whole(body, FinishReason.STOP, ONE_CALL), ONE_CALL, "stop");
    }

    @Test
    public void writesFirstWholeCallWithoutParallelCalls() throws IOException, JSONException {
        String body = RouteCalls.with(ToolFixtures.TOOLS + ",\"parallel_tool_calls\":false");

        JSONArray calls = whole(body, FinishReason.STOP, TWO_CALLS).getJSONObject("message").getJSONArray("tool_calls");

        Assert.assertEquals(1, calls.length());
        Assert.assertEquals("get_weather", calls.getJSONObject(0).getJSONObject("function").getString("name"));
    }

    @Test
    public void streamsCallsAfterText() throws IOException, JSONException {
        answer(STREAMED, FinishReason.STOP, "Look: <<<TOOL", TWO_CALLS.substring("<<<TOOL".length()));

        Assert.assertEquals(6, this.exchange.written.size());
        JsonAssert.assertSame("{\"content\":\"Look: \"}", this.exchange.delta(1));
        assertCallDelta(2, 0, "\"get_weather\",\"arguments\":\"{\\\"city\\\":\\\"Oslo\\\"}\"");
        assertCallDelta(3, 1, "\"get_time\",\"arguments\":\"{}\"");
        JsonAssert.assertSame("{}", this.exchange.delta(4));
        Assert.assertEquals("tool_calls", finishReason(4));
        Assert.assertEquals("[DONE]", this.exchange.written.get(5));
    }

    @Test
    public void streamsUsageAfterCalls() throws IOException, JSONException {
        this.chat.reply.then(ChatEvent.text(ONE_CALL))
            .then(ChatEvent.finished(new ChatFinish(FinishReason.STOP, new ChatUsage(7, 11, 18))));

        RouteCalls.complete(this.chat, this.exchange,
                RouteCalls.with(ToolFixtures.TOOLS + ",\"stream\":true,\"stream_options\":{\"include_usage\":true}"));

        Assert.assertEquals(5, this.exchange.written.size());
        Assert.assertTrue(this.exchange.chunk(1).has("usage") && this.exchange.chunk(1).isNull("usage"));
        Assert.assertEquals("tool_calls", finishReason(2));
        Assert.assertEquals(18, this.exchange.chunk(3).getJSONObject("usage").getInt("total_tokens"));
    }

    @Test
    public void streamsBrokenBlockAsContent() throws IOException, JSONException {
        answer(STREAMED, FinishReason.STOP, BROKEN);

        Assert.assertEquals(BROKEN, this.exchange.delta(1).getString("content"));
        Assert.assertEquals("stop", finishReason(2));
    }

    @Test
    public void streamsCutBlockAsContent() throws IOException, JSONException {
        answer(STREAMED, FinishReason.LENGTH, "<<<TOOL_CALLS>>>{\"calls\":[");

        Assert.assertEquals("<<<TOOL_CALLS>>>{\"calls\":[", this.exchange.delta(1).getString("content"));
        Assert.assertEquals("length", finishReason(2));
    }

    @Test
    public void joinsSurrogatePairAcrossHeldText() throws IOException, JSONException {
        answer(STREAMED, FinishReason.STOP, "\uD83D", "\uDE00<", "b");

        Assert.assertEquals("\uD83D\uDE00", this.exchange.delta(1).getString("content"));
        Assert.assertEquals("<b", this.exchange.delta(2).getString("content"));
    }

    @Test
    public void keepsStreamAliveWhileBlockArrives() throws IOException {
        this.chat.reply.then(ChatEvent.text("<<<TOOL_CALLS>>>"));
        for (int count = 0; count < 16; count++) {
            this.chat.reply.thenAfter(1000L, ChatEvent.text(" "));
        }

        answer(STREAMED, FinishReason.STOP, "{");

        Assert.assertEquals(": keep-alive", this.exchange.written.get(1));
        Assert.assertEquals(1, Collections.frequency(this.exchange.written, ": keep-alive"));
    }

    @Test
    public void answersBadToolsWithOpenAiError() throws IOException, JSONException {
        for (String fields : List.of("\"tools\":[{\"type\":\"custom\"}]", "\"tool_choice\":\"required\"")) {
            FakeHttpExchange refused = new FakeHttpExchange();
            RouteCalls.complete(this.chat, refused, RouteCalls.with(fields));

            Assert.assertEquals(400, refused.response.status);
            Assert.assertEquals("invalid_request_error", refused.error().getString("type"));
            Assert.assertEquals("invalid_request", refused.error().getString("code"));
        }
        Assert.assertNull(this.chat.opened);
    }

    private JSONObject whole(String body, FinishReason reason, String... deltas) throws IOException, JSONException {
        answer(body, reason, deltas);
        return this.exchange.responseJson().getJSONArray("choices").getJSONObject(0);
    }

    private void answer(String body, FinishReason reason, String... deltas) throws IOException {
        for (String delta : deltas) {
            this.chat.reply.then(ChatEvent.text(delta));
        }
        this.chat.reply.then(ChatEvent.finished(new ChatFinish(reason, null)));
        RouteCalls.complete(this.chat, this.exchange, body);
    }

    private String finishReason(int index) throws JSONException {
        return this.exchange.chunk(index).getJSONArray("choices").getJSONObject(0).getString("finish_reason");
    }

    private void assertCallDelta(int chunk, int index, String nameAndArguments) throws JSONException {
        JSONObject delta = this.exchange.delta(chunk);
        String id = (String) delta.getJSONArray("tool_calls").getJSONObject(0).remove("id");
        Assert.assertTrue(id, id.matches("call_[0-9a-f]{24}"));
        JsonAssert.assertSame("{\"tool_calls\":[{\"index\":" + index + ",\"type\":\"function\",\"function\":{\"name\":"
                + nameAndArguments + "}}]}", delta);
    }

    private static void assertPlainWhole(JSONObject choice, String content, String finishReason) throws JSONException {
        Assert.assertEquals(content, choice.getJSONObject("message").getString("content"));
        Assert.assertFalse(choice.getJSONObject("message").has("tool_calls"));
        Assert.assertEquals(finishReason, choice.getString("finish_reason"));
    }

}
