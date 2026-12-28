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
import java.net.ConnectException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutorCompletionService;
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
import app.hxreborn.extension.deepseek.localapi.chat.ChatUsage;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.server.RawClient;

public final class LocalApiEndToEndTest {

    private static final String KEY = "sk-hx-0123456789abcdef";

    private static final String WRONG_KEY = "sk-hx-fedcba9876543210";

    private static final String MODELS = "/v1/models";

    private static final String COMPLETIONS = "/v1/chat/completions";

    private static final String LOCAL_HOST = "127.0.0.1";

    private static final int ANY_PORT = 0;

    private static final int WAITING_PLACES = 4;

    private static final int LARGE_BODY_BYTES = 8 * 1024 * 1024;

    private static final int OVERSIZED_BODY_BYTES = LARGE_BODY_BYTES + 1;

    private static final long CLOCK_MS = 1_000_000L;

    private static final long RETRY_AFTER_MS = 6_500L;

    private static final long NO_CALL_WAIT_MS = 300L;

    @Rule
    public final Timeout timeout = new Timeout(30, TimeUnit.SECONDS);

    private final ScriptedBackend backend = new ScriptedBackend();

    private final List<String> warnings = Collections.synchronizedList(new ArrayList<>());

    private final ExecutorService clients = Executors.newCachedThreadPool();

    private final LocalApi api = new LocalApi(this.backend, () -> KEY, () -> CLOCK_MS, this.warnings::add,
            new UnsavedCaptchaHold());

    private int port;

    private ApiClient client;

    @Before
    public void startApi() throws IOException {
        this.port = this.api.start(ANY_PORT);
        this.client = new ApiClient(this.port, KEY);
    }

    @After
    public void stopApi() {
        this.api.stop();
        this.clients.shutdownNow();
    }

    @Test
    public void listsModelsOfBackend() throws Exception {
        ApiAnswer answer = this.client.get(MODELS);

        JSONArray models = answer.json().getJSONArray("data");
        Assert.assertEquals(200, answer.status);
        Assert.assertEquals(2, models.length());
        Assert.assertEquals("fake-chat", models.getJSONObject(0).getString("id"));
        Assert.assertEquals("fake-reasoner", models.getJSONObject(1).getString("id"));
    }

    @Test
    public void answersWholeCompletion() throws Exception {
        // given
        Future<ApiAnswer> pending = postInBackground(completion("Hi", false));
        ScriptedCall call = this.backend.awaitCall();

        // when
        call.sink.reasoning("Let me ");
        call.sink.reasoning("think");
        call.sink.text("Hello ");
        call.sink.text("you \u00e9\ud83d\ude00");
        call.finish(new ChatUsage(3, 4, 7));

        // then
        ApiAnswer answer = pending.get();
        Assert.assertEquals(200, answer.status);
        Assert.assertEquals("Hello you \u00e9\ud83d\ude00", answer.message().getString("content"));
        Assert.assertEquals("Let me think", answer.message().getString("reasoning_content"));
        Assert.assertEquals(7, answer.json().getJSONObject("usage").getInt("total_tokens"));
    }

    @Test
    public void streamsEachDeltaWhenItArrives() throws Exception {
        // given
        Future<BufferedReader> opening = this.clients
            .submit(() -> this.client.stream(COMPLETIONS, completion("Hi", true)));
        ScriptedCall call = this.backend.awaitCall();

        // when
        call.sink.reasoning("think");
        try (BufferedReader stream = opening.get()) {
            // then
            Assert.assertEquals("assistant", nextDelta(stream).getString("role"));
            Assert.assertEquals("think", nextDelta(stream).getString("reasoning_content"));
            call.sink.text("one");
            Assert.assertEquals("one", nextDelta(stream).getString("content"));
            call.sink.text("two");
            Assert.assertEquals("two", nextDelta(stream).getString("content"));
            call.finish(null);
            Assert.assertEquals("stop", nextChoice(stream).getString("finish_reason"));
            Assert.assertEquals("[DONE]", nextData(stream));
            Assert.assertEquals("", stream.readLine());
            Assert.assertNull(stream.readLine());
        }
    }

    @Test
    public void passesConversationInOrder() throws Exception {
        // given
        String body = "{\"model\":\"fake-chat\",\"messages\":[" + message("system", "Be brief") + ","
                + message("user", "First") + "," + message("assistant", "Reply") + "," + message("user", "Second")
                + "]}";

        // when
        Future<ApiAnswer> pending = postInBackground(body);
        ScriptedCall call = this.backend.awaitCall();
        call.answer("Done");
        pending.get();

        // then
        List<String> received = new ArrayList<>();
        for (ChatMessage message : call.request.messages) {
            received.add(message.role + ": " + message.text);
        }
        Assert.assertEquals(List.of("SYSTEM: Be brief", "USER: First", "ASSISTANT: Reply", "USER: Second"), received);
    }

    @Test
    public void rejectsWrongKey() throws Exception {
        ApiAnswer answer = new ApiClient(this.port, WRONG_KEY).post(COMPLETIONS, completion("Hi", false));
        Assert.assertEquals(401, answer.status);
        Assert.assertEquals("invalid_api_key", answer.errorCode());
    }

    @Test
    public void rejectsMissingKey() throws Exception {
        ApiAnswer answer = new ApiClient(this.port, null).get(MODELS);
        Assert.assertEquals(401, answer.status);
        Assert.assertEquals("invalid_api_key", answer.errorCode());
    }

    @Test
    public void keepsRejectedRequestFromBackend() throws Exception {
        new ApiClient(this.port, WRONG_KEY).post(COMPLETIONS, completion("Hi", false));
        Assert.assertNull(this.backend.pollCall(0L));
    }

    @Test
    public void rejectsForeignHost() throws Exception {
        String answer = RawClient.exchange(this.port, getModels("evil.example", ""));
        assertRejected(answer, "foreign_host");
    }

    @Test
    public void acceptsAForwardedPort() throws Exception {
        String answer = RawClient.exchange(this.port, getModels("127.0.0.1:" + (this.port - 1), ""));
        Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 200 "));
    }

    @Test
    public void rejectsWebPageWithoutCorsHeader() throws Exception {
        String answer = RawClient.exchange(this.port, getModels(LOCAL_HOST, "Origin: https://evil.example\r\n"));
        assertRejected(answer, "cross_origin");
        Assert.assertFalse(answer, answer.toLowerCase(Locale.ROOT).contains("access-control"));
    }

    @Test
    public void answersSecondRequestAfterFirst() throws Exception {
        // given
        Future<ApiAnswer> first = postInBackground(completion("First", false));
        ScriptedCall firstCall = this.backend.awaitCall();
        Future<ApiAnswer> second = postInBackground(completion("Second", false));
        Assert.assertNull("The second request did not wait", this.backend.pollCall(NO_CALL_WAIT_MS));

        // when
        firstCall.answer("One");
        ScriptedCall secondCall = this.backend.awaitCall();
        secondCall.answer("Two");

        // then
        Assert.assertEquals("One", first.get().message().getString("content"));
        Assert.assertEquals("Two", second.get().message().getString("content"));
    }

    @Test
    public void refusesRequestBeyondFullQueue() throws Exception {
        // given
        postInBackground(completion("Running", false));
        this.backend.awaitCall();
        CompletionService<ApiAnswer> later = new ExecutorCompletionService<>(this.clients);

        // when
        for (int index = 0; index <= WAITING_PLACES; index++) {
            later.submit(() -> this.client.post(COMPLETIONS, completion("Later", false)));
        }

        // then
        ApiAnswer refused = later.take().get();
        Assert.assertEquals(429, refused.status);
        Assert.assertEquals("queue_full", refused.errorCode());
        Assert.assertEquals("5", refused.retryAfter);
    }

    @Test
    public void reportsRateLimitWithRetryTime() throws Exception {
        assertRateLimited(rateLimit());
    }

    @Test
    public void failsFastDuringRateLimit() throws Exception {
        rateLimit();

        ApiAnswer next = this.client.post(COMPLETIONS, completion("Again", false));

        assertRateLimited(next);
        Assert.assertNull(this.backend.pollCall(0L));
    }

    @Test
    public void cancelsBackendWhenClientLeavesStream() throws Exception {
        // given
        RawClient leaving = new RawClient(this.port);
        leaving.send(postCompletion(completion("Hi", true)));
        ScriptedCall call = this.backend.awaitCall();
        call.sink.text("partial");
        leaving.readUntil("partial");

        // when
        leaving.close();

        // then
        Assert.assertTrue("The backend was not cancelled", call.awaitCancel());
    }

    @Test
    public void cancelsBackendWhenServerStops() throws Exception {
        postInBackground(completion("Hi", false));
        ScriptedCall call = this.backend.awaitCall();

        this.api.stop();

        Assert.assertTrue("The backend was not cancelled", call.awaitCancel());
    }

    @Test
    public void refusesOversizedBody() throws Exception {
        String answer = RawClient.exchange(this.port, postHead(OVERSIZED_BODY_BYTES));
        Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 413 "));
    }

    @Test
    public void rejectsWrongKeyBeforeBody() throws Exception {
        assertWrongKey(RawClient.exchange(this.port, postHead(LOCAL_HOST, WRONG_KEY, contentLength(LARGE_BODY_BYTES))));
    }

    @Test
    public void rejectsWrongKeyBeforeBodyLimit() throws Exception {
        assertWrongKey(
                RawClient.exchange(this.port, postHead(LOCAL_HOST, WRONG_KEY, contentLength(OVERSIZED_BODY_BYTES))));
    }

    @Test
    public void rejectsWrongKeyWithoutAskingForBody() throws Exception {
        String headers = contentLength(LARGE_BODY_BYTES) + "Expect: 100-continue\r\n";
        assertWrongKey(RawClient.exchange(this.port, postHead(LOCAL_HOST, WRONG_KEY, headers)));
    }

    @Test
    public void rejectsForeignHostBeforeBody() throws Exception {
        String head = postHead("evil.example", KEY, contentLength(LARGE_BODY_BYTES));
        assertRejected(RawClient.exchange(this.port, head), "foreign_host");
    }

    @Test
    public void rejectsWebPageBeforeBody() throws Exception {
        String headers = contentLength(LARGE_BODY_BYTES) + "Origin: https://evil.example\r\n";
        assertRejected(RawClient.exchange(this.port, postHead(LOCAL_HOST, KEY, headers)), "cross_origin");
    }

    @Test
    public void acceptsChunkedBody() throws Exception {
        // given
        String body = completion("Hi", false);
        String request = postHead(LOCAL_HOST, KEY, "Transfer-Encoding: chunked\r\n")
                + Integer.toHexString(body.length()) + "\r\n" + body + "\r\n0\r\n\r\n";

        // when
        Future<String> pending = this.clients.submit(() -> RawClient.exchange(this.port, request));
        this.backend.awaitCall().answer("Hello");

        // then
        String answer = pending.get();
        Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 200 ") && answer.contains("Hello"));
    }

    @Test
    public void closesPortOnStop() {
        this.api.stop();

        Assert.assertFalse(this.api.isRunning());
        Assert.assertThrows(ConnectException.class, () -> new RawClient(this.port).close());
    }

    @Test
    public void servesAgainAfterRestart() throws Exception {
        this.api.stop();
        int restartedPort = this.api.start(ANY_PORT);

        Assert.assertEquals(200, new ApiClient(restartedPort, KEY).get(MODELS).status);
    }

    @Test
    public void logsNoPrivateText() throws Exception {
        // given
        String secret = "private words";
        ScriptedCall call;
        try (RawClient leaving = new RawClient(this.port)) {
            leaving.send(postCompletion(completion(secret, true)));
            call = this.backend.awaitCall();
            call.sink.text(secret);
            leaving.readUntil(secret);
        }

        // when
        Assert.assertTrue(call.awaitCancel());
        this.api.stop();

        // then
        String logged = this.warnings.toString();
        Assert.assertFalse(logged, logged.contains(secret) || logged.contains(KEY));
    }

    private ApiAnswer rateLimit() throws Exception {
        Future<ApiAnswer> pending = postInBackground(completion("Hi", false));
        this.backend.awaitCall().fail(FailureKind.RATE_LIMITED, RETRY_AFTER_MS);
        return pending.get();
    }

    private Future<ApiAnswer> postInBackground(String body) {
        return this.clients.submit(() -> this.client.post(COMPLETIONS, body));
    }

    private static void assertRateLimited(ApiAnswer answer) throws Exception {
        Assert.assertEquals(429, answer.status);
        Assert.assertEquals("rate_limit_exceeded", answer.errorCode());
        Assert.assertEquals("7", answer.retryAfter);
    }

    private static void assertWrongKey(String answer) {
        Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 401 "));
        Assert.assertTrue(answer, answer.contains("\"invalid_api_key\""));
    }

    private static void assertRejected(String answer, String code) {
        Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 403 "));
        Assert.assertTrue(answer, answer.contains("\"" + code + "\""));
    }

    private static JSONObject nextDelta(BufferedReader stream) throws Exception {
        return nextChoice(stream).getJSONObject("delta");
    }

    private static JSONObject nextChoice(BufferedReader stream) throws Exception {
        String payload = nextData(stream);
        Assert.assertEquals("", stream.readLine());
        return new JSONObject(payload).getJSONArray("choices").getJSONObject(0);
    }

    private static String nextData(BufferedReader stream) throws IOException {
        String line = stream.readLine();
        Assert.assertTrue(line, line != null && line.startsWith("data: "));
        return line.substring("data: ".length());
    }

    private static String completion(String prompt, boolean stream) {
        return "{\"model\":\"fake-chat\",\"stream\":" + stream + ",\"messages\":[" + message("user", prompt) + "]}";
    }

    private static String message(String role, String text) {
        return "{\"role\":\"" + role + "\",\"content\":" + JSONObject.quote(text) + "}";
    }

    private static String getModels(String host, String extraHeaders) {
        return "GET " + MODELS + " HTTP/1.1\r\nHost: " + host + "\r\nAuthorization: Bearer " + KEY + "\r\n"
                + extraHeaders + "\r\n";
    }

    private static String postCompletion(String body) {
        return postHead(body.length()) + body;
    }

    private static String postHead(int bodyBytes) {
        return postHead(LOCAL_HOST, KEY, contentLength(bodyBytes));
    }

    private static String postHead(String host, String key, String headers) {
        return "POST " + COMPLETIONS + " HTTP/1.1\r\nHost: " + host + "\r\nAuthorization: Bearer " + key + "\r\n"
                + headers + "\r\n";
    }

    private static String contentLength(int bodyBytes) {
        return "Content-Length: " + bodyBytes + "\r\n";
    }

}
