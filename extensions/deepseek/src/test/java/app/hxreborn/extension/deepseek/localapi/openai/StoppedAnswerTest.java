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

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.ChatEvent;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFinish;
import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;

public final class StoppedAnswerTest {

    private static final String STOP = "\"stop\":\"END\"";

    private static final String WHOLE = RouteCalls.with(STOP);

    private static final String STREAMED = RouteCalls.with(STOP + ",\"stream\":true");

    private static final String WHOLE_WITH_TOOLS = RouteCalls.with(ToolFixtures.TOOLS + "," + STOP);

    private static final String STREAMED_WITH_TOOLS = RouteCalls
        .with(ToolFixtures.TOOLS + "," + STOP + ",\"stream\":true");

    private static final String CALL_WITH_STOP_TEXT = ToolFixtures
        .block("{\"name\":\"get_time\",\"arguments\":{\"zone\":\"END\"}}");

    private final FakeChatService chat = new FakeChatService();

    private final FakeHttpExchange exchange = new FakeHttpExchange();

    @Test
    public void endsWholeAnswerAtStopText() throws IOException, JSONException {
        send(WHOLE, "one E", "ND two");

        assertWhole("one ", "stop");
        Assert.assertTrue(this.chat.reply.closed);
    }

    @Test
    public void endsStreamAtStopText() throws IOException, JSONException {
        send(STREAMED, "one E", "ND two");

        Assert.assertEquals(4, this.exchange.written.size());
        Assert.assertEquals("one ", this.exchange.delta(1).getString("content"));
        Assert.assertEquals("stop", streamedFinishReason(2));
        Assert.assertEquals("[DONE]", this.exchange.written.get(3));
        Assert.assertTrue(this.chat.reply.closed);
    }

    @Test
    public void releasesHeldTextWhenAnswerEnds() throws IOException, JSONException {
        finish(FinishReason.LENGTH, STREAMED, "one E");

        Assert.assertEquals("one ", this.exchange.delta(1).getString("content"));
        Assert.assertEquals("E", this.exchange.delta(2).getString("content"));
        Assert.assertEquals("length", streamedFinishReason(3));
    }

    @Test
    public void ignoresStopTextInReasoning() throws IOException, JSONException {
        this.chat.reply.then(ChatEvent.reasoning("The END"));

        finish(FinishReason.STOP, WHOLE, "one");

        assertWhole("one", "stop");
        Assert.assertEquals("The END", message().getString("reasoning_content"));
    }

    @Test
    public void ignoresStopTextInToolBlock() throws IOException, JSONException {
        finish(FinishReason.STOP, STREAMED_WITH_TOOLS, "Look E", CALL_WITH_STOP_TEXT);

        Assert.assertEquals("Look ", this.exchange.delta(1).getString("content"));
        Assert.assertEquals("E", this.exchange.delta(2).getString("content"));
        Assert.assertTrue(this.exchange.delta(3).has("tool_calls"));
        Assert.assertEquals("tool_calls", streamedFinishReason(4));
    }

    @Test
    public void dropsToolBlockAfterStopText() throws IOException, JSONException {
        send(WHOLE_WITH_TOOLS, "one END " + ToolFixtures.block(ToolFixtures.CLOCK_CALL));

        assertWhole("one ", "stop");
        Assert.assertFalse(message().has("tool_calls"));
    }

    @Test
    public void cutsBrokenToolBlockLikeText() throws IOException, JSONException {
        finish(FinishReason.LENGTH, WHOLE_WITH_TOOLS, "<<<TOOL_CALLS>>> END");

        assertWhole("<<<TOOL_CALLS>>> ", "stop");
    }

    private void finish(FinishReason reason, String body, String... deltas) throws IOException {
        for (String delta : deltas) {
            this.chat.reply.then(ChatEvent.text(delta));
        }
        this.chat.reply.then(ChatEvent.finished(new ChatFinish(reason, null)));
        RouteCalls.complete(this.chat, this.exchange, body);
    }

    private void send(String body, String... deltas) throws IOException {
        for (String delta : deltas) {
            this.chat.reply.then(ChatEvent.text(delta));
        }
        RouteCalls.complete(this.chat, this.exchange, body);
    }

    private void assertWhole(String content, String finishReason) throws JSONException {
        Assert.assertEquals(content, message().getString("content"));
        Assert.assertEquals(finishReason, choice(this.exchange.responseJson()).getString("finish_reason"));
    }

    private JSONObject message() throws JSONException {
        return choice(this.exchange.responseJson()).getJSONObject("message");
    }

    private String streamedFinishReason(int index) throws JSONException {
        return choice(this.exchange.chunk(index)).getString("finish_reason");
    }

    private static JSONObject choice(JSONObject answer) throws JSONException {
        return answer.getJSONArray("choices").getJSONObject(0);
    }

}
