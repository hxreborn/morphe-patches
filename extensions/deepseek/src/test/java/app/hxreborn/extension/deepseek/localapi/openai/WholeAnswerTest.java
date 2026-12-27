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
import app.hxreborn.extension.deepseek.localapi.chat.ChatUsage;
import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;

public final class WholeAnswerTest {

    private static final ChatFinish STOP = new ChatFinish(FinishReason.STOP, null);

    private final FakeChatService chat = new FakeChatService();

    private final FakeHttpExchange exchange = new FakeHttpExchange();

    @Test
    public void writesEveryFieldOfPlainAnswer() throws IOException, JSONException {
        this.chat.reply.then(ChatEvent.text("Hel")).thenEmptyPolls(1).then(ChatEvent.text("lo"));

        JSONObject answer = complete(STOP);

        Object id = answer.remove("id");
        String expected = "{\"object\":\"chat.completion\",\"created\":1700000000,"
                + "\"model\":\"deepseek-chat\",\"choices\":[{\"index\":0,\"message\":{\"role\":\"assistant\","
                + "\"content\":\"Hello\"},\"logprobs\":null,\"finish_reason\":\"stop\"}]}";
        Assert.assertEquals(200, this.exchange.response.status);
        Assert.assertTrue(((String) id).matches("chatcmpl-[0-9a-f]{24}"));
        JsonAssert.assertSame(expected, answer);
    }

    @Test
    public void separatesReasoningFromContent() throws IOException, JSONException {
        this.chat.reply.then(ChatEvent.reasoning("Think")).then(ChatEvent.text("Answer"));

        JSONObject message = message(complete(STOP));

        Assert.assertEquals("Think", message.getString("reasoning_content"));
        Assert.assertEquals("Answer", message.getString("content"));
    }

    @Test
    public void waitsSilentlyForWholeAnswer() throws IOException, JSONException {
        this.chat.reply.thenEmptyPolls(60).then(ChatEvent.text("Answer"));

        Assert.assertEquals("Answer", message(complete(STOP)).getString("content"));
        Assert.assertFalse(this.exchange.streamOpened);
    }

    @Test
    public void writesLengthFinishReason() throws IOException, JSONException {
        Assert.assertEquals("length", finishReason(FinishReason.LENGTH));
    }

    @Test
    public void writesContentFilterFinishReason() throws IOException, JSONException {
        Assert.assertEquals("content_filter", finishReason(FinishReason.CONTENT_FILTER));
    }

    @Test
    public void writesKnownUsage() throws IOException, JSONException {
        JSONObject usage = complete(new ChatFinish(FinishReason.STOP, new ChatUsage(7, 11, 18))).getJSONObject("usage");

        JsonAssert.assertSame("{\"prompt_tokens\":7,\"completion_tokens\":11,\"total_tokens\":18}", usage);
    }

    @Test
    public void omitsPartlyKnownUsage() throws IOException, JSONException {
        ChatUsage usage = new ChatUsage(ChatUsage.UNKNOWN, ChatUsage.UNKNOWN, 18);

        Assert.assertFalse(complete(new ChatFinish(FinishReason.STOP, usage)).has("usage"));
    }

    @Test
    public void keepsControlCharactersAndEmoji() throws IOException, JSONException {
        String text = "\"\\/\u0000\u0008\n\r\t\u001F\u007F\u2028\uD83D\uDE00</script>";
        this.chat.reply.then(ChatEvent.text(text));

        Assert.assertEquals(text, message(complete(STOP)).getString("content"));
    }

    @Test
    public void joinsSurrogatePairSplitBetweenDeltas() throws IOException, JSONException {
        this.chat.reply.then(ChatEvent.text("\uD83D")).then(ChatEvent.text("\uDE00"));

        Assert.assertEquals("\uD83D\uDE00", message(complete(STOP)).getString("content"));
    }

    @Test
    public void replacesLoneSurrogates() throws IOException, JSONException {
        this.chat.reply.then(ChatEvent.text("a\uD83Db\uDE00c\uD83D"));

        Assert.assertEquals("a\uFFFDb\uFFFDc\uFFFD", message(complete(STOP)).getString("content"));
    }

    private String finishReason(FinishReason reason) throws IOException, JSONException {
        return complete(new ChatFinish(reason, null)).getJSONArray("choices")
            .getJSONObject(0)
            .getString("finish_reason");
    }

    private JSONObject complete(ChatFinish finish) throws IOException, JSONException {
        this.chat.reply.then(ChatEvent.finished(finish));
        RouteCalls.complete(this.chat, this.exchange, RouteCalls.WHOLE);
        return this.exchange.responseJson();
    }

    private static JSONObject message(JSONObject answer) throws JSONException {
        return answer.getJSONArray("choices").getJSONObject(0).getJSONObject("message");
    }

}
