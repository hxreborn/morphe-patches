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
package app.hxreborn.extension.deepseek.localapi;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

import app.hxreborn.extension.deepseek.localapi.chat.ChatMessage;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRole;

public final class LocalApiToolCallsTest {

    private static final String KEY = "sk-hx-0123456789abcdef";

    private static final String COMPLETIONS = "/v1/chat/completions";

    private static final String USER = "{\"role\":\"user\",\"content\":\"Weather in Oslo?\"}";

    private static final String BLOCK = "<<<TOOL_CALLS>>>\n{\"calls\":[{\"name\":\"get_weather\","
            + "\"arguments\":{\"city\":\"Oslo\"}}]}\n<<<END_TOOL_CALLS>>>";

    @Rule
    public final Timeout timeout = new Timeout(30, TimeUnit.SECONDS);

    private final ScriptedBackend backend = new ScriptedBackend();

    private final ExecutorService clients = Executors.newCachedThreadPool();

    private final LocalApi api = new LocalApi(this.backend, () -> KEY, () -> 1_000_000L, (warning) -> {
    }, new UnsavedCaptchaHold());

    private ApiClient client;

    @Before
    public void startApi() throws IOException {
        this.client = new ApiClient(this.api.start(0), KEY);
    }

    @After
    public void stopApi() {
        this.api.stop();
        this.clients.shutdownNow();
    }

    @Test
    public void completesToolRoundTrip() throws Exception {
        // given
        ApiAnswer first = answer(body(USER, false), BLOCK);
        JSONObject message = first.message();
        JSONObject call = message.getJSONArray("tool_calls").getJSONObject(0);
        Assert.assertTrue(message.isNull("content"));
        Assert.assertEquals("tool_calls",
                first.json().getJSONArray("choices").getJSONObject(0).getString("finish_reason"));

        // when
        String result = "{\"role\":\"tool\",\"tool_call_id\":\"" + call.getString("id") + "\",\"content\":\"Sunny\"}";
        Future<ApiAnswer> pending = post(body(USER + "," + message + "," + result, false));
        ScriptedCall second = this.backend.awaitCall();
        second.answer("It is sunny.");

        // then
        List<ChatMessage> sent = second.request.messages;
        Assert.assertTrue(sent.get(1).text, sent.get(1).text.contains("\"" + call.getString("id") + "\""));
        Assert.assertEquals("Result of the call \"" + call.getString("id")
                + "\" to the tool get_weather as a JSON string:\n\"Sunny\"", sent.get(2).text);
        Assert.assertEquals(ChatRole.SYSTEM, sent.get(3).role);
        Assert.assertEquals("It is sunny.", pending.get().message().getString("content"));
    }

    @Test
    public void streamsCallInOpenAiWireFormat() throws Exception {
        // given
        Future<BufferedReader> opening = this.clients.submit(() -> this.client.stream(COMPLETIONS, body(USER, true)));
        ScriptedCall call = this.backend.awaitCall();

        // when
        call.sink.text("Let me look. <<<TOOL_");
        call.sink.text(BLOCK.substring("<<<TOOL_".length()));
        call.finish(null);

        // then
        List<String> payloads = payloads(opening);
        Assert.assertEquals(5, payloads.size());
        Assert.assertEquals("Let me look. ", choice(payloads.get(1)).getJSONObject("delta").getString("content"));
        JSONArray calls = choice(payloads.get(2)).getJSONObject("delta").getJSONArray("tool_calls");
        JSONObject sent = calls.getJSONObject(0);
        Assert.assertEquals(1, calls.length());
        Assert.assertEquals(0, sent.getInt("index"));
        Assert.assertTrue(sent.getString("id").startsWith("call_"));
        Assert.assertEquals("function", sent.getString("type"));
        Assert.assertEquals("get_weather", sent.getJSONObject("function").getString("name"));
        Assert.assertEquals("{\"city\":\"Oslo\"}", sent.getJSONObject("function").get("arguments"));
        Assert.assertEquals("tool_calls", choice(payloads.get(3)).getString("finish_reason"));
        Assert.assertEquals("[DONE]", payloads.get(4));
    }

    @Test
    public void answersBrokenBlockAsText() throws Exception {
        String broken = "<<<TOOL_CALLS>>>{\"calls\":[]}<<<END_TOOL_CALLS>>>";

        Assert.assertEquals(broken, answer(body(USER, false), broken).message().getString("content"));
    }

    @Test
    public void refusesUnknownToolResult() throws Exception {
        String result = "{\"role\":\"tool\",\"tool_call_id\":\"call_9\",\"content\":\"Sunny\"}";

        ApiAnswer answer = this.client.post(COMPLETIONS, body(USER + "," + result, false));

        Assert.assertEquals(400, answer.status);
        Assert.assertEquals("invalid_request", answer.errorCode());
        Assert.assertNull(this.backend.pollCall(0L));
    }

    private ApiAnswer answer(String body, String text) throws Exception {
        Future<ApiAnswer> pending = post(body);
        this.backend.awaitCall().answer(text);
        return pending.get();
    }

    private Future<ApiAnswer> post(String body) {
        return this.clients.submit(() -> this.client.post(COMPLETIONS, body));
    }

    private static List<String> payloads(Future<BufferedReader> opening) throws Exception {
        List<String> payloads = new ArrayList<>();
        try (BufferedReader stream = opening.get()) {
            String line = stream.readLine();
            while (line != null) {
                if (line.startsWith("data: ")) {
                    payloads.add(line.substring("data: ".length()));
                }
                line = stream.readLine();
            }
        }
        return payloads;
    }

    private static JSONObject choice(String payload) throws Exception {
        return new JSONObject(payload).getJSONArray("choices").getJSONObject(0);
    }

    private static String body(String messages, boolean stream) {
        return "{\"model\":\"fake-chat\",\"stream\":" + stream + ",\"messages\":[" + messages
                + "],\"tools\":[{\"type\":\"function\",\"function\":{\"name\":\"get_weather\"}}]}";
    }

}
