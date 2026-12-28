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

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.json.JSONArray;
import org.json.JSONException;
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
import app.hxreborn.extension.deepseek.localapi.chat.ReasoningChoice;
import app.hxreborn.extension.deepseek.localapi.server.RawClient;

public final class OutlookClientRequestsTest {

    private static final String KEY = "sk-hx-" + "0123456789abcdef".repeat(4);

    private static final String WRONG_KEY = "sk-hx-" + "fedcba9876543210".repeat(4);

    private static final String MODELS = "/v1/models";

    private static final String DONE = "[DONE]";

    private static final int ANY_PORT = 0;

    private static final long CLOCK_MS = 1_000_000L;

    private static final long RETRY_AFTER_MS = 6_500L;

    @Rule
    public final Timeout timeout = new Timeout(30, TimeUnit.SECONDS);

    private final ScriptedBackend backend = new ScriptedBackend();

    private final ExecutorService clients = Executors.newCachedThreadPool();

    private final LocalApi api = new LocalApi(this.backend, () -> KEY, () -> CLOCK_MS, (message) -> {
    }, new UnsavedCaptchaHold());

    private int port;

    private OutlookRequests outlook;

    @Before
    public void startApi() throws IOException {
        this.port = this.api.start(ANY_PORT);
        this.outlook = new OutlookRequests("127.0.0.1:" + this.port, KEY);
    }

    @After
    public void stopApi() {
        this.api.stop();
        this.clients.shutdownNow();
    }

    @Test
    public void listsModelsForPicker() throws Exception {
        assertListsModels(exchange(this.outlook.modelList(MODELS)));
    }

    @Test
    public void listsModelsForLocalhostAddress() throws Exception {
        assertListsModels(exchange(new OutlookRequests("localhost:" + this.port, KEY).modelList(MODELS)));
    }

    @Test
    public void acceptsAddressWithoutVersion() throws Exception {
        RawAnswer answer = exchange(this.outlook.modelList("/models"));

        Assert.assertEquals(200, answer.status);
        Assert.assertEquals(exchange(this.outlook.modelList("/v1/models")).body, answer.body);
    }

    @Test
    public void reportsWrongAddressAsNotFound() throws Exception {
        RawAnswer answer = exchange(this.outlook.modelList("/api/models"));

        Assert.assertEquals(404, answer.status);
        assertReadableError(answer);
    }

    @Test
    public void streamsSummaryWithReasoning() throws Exception {
        // given
        Future<RawAnswer> pending = exchangeInBackground(this.outlook.summary());
        ScriptedCall call = this.backend.awaitCall();

        // when
        call.sink.reasoning("The mail ");
        call.sink.reasoning("is short.");
        call.sink.text("Zo\u00eb moves ");
        call.sink.text("the kick-off \ud83d\ude00");
        call.finish(null);

        // then
        RawAnswer answer = pending.get();
        List<String> events = answer.events();
        Assert.assertEquals(200, answer.status);
        Assert.assertTrue(answer.header("Content-Type").startsWith("text/event-stream"));
        Assert.assertEquals(DONE, events.get(events.size() - 1));
        Assert.assertEquals("The mail is short.", joinDeltas(events, "reasoning_content"));
        Assert.assertEquals("Zo\u00eb moves the kick-off \ud83d\ude00", joinDeltas(events, "content"));
        Assert.assertEquals("stop", choice(events.get(events.size() - 2)).getString("finish_reason"));
    }

    @Test
    public void passesMailTextUnchanged() throws Exception {
        // when
        Future<RawAnswer> pending = exchangeInBackground(this.outlook.summary());
        ScriptedCall call = this.backend.awaitCall();
        call.answer("Done");
        pending.get();

        // then
        Assert.assertEquals("deepseek-default", call.request.model);
        Assert.assertEquals(ReasoningChoice.MODEL_DEFAULT, call.request.reasoning);
        Assert.assertEquals(List.of("SYSTEM", "USER"), roles(call));
        Assert.assertEquals("Summarize this email.\n\n<<<EMAIL\nFrom: Zo\u00eb <zoe@example.com>\n"
                + "Subject: Move to 10/12\n\nHi,\nthe \"kick-off\" moves to 10/12 at 9:00. \ud83d\ude00\n\n"
                + "Zo\u00eb\nEMAIL>>>", call.request.messages.get(1).text);
    }

    @Test
    public void passesFollowUpTurnsInOrder() throws Exception {
        // when
        Future<RawAnswer> pending = exchangeInBackground(this.outlook.followUp());
        ScriptedCall call = this.backend.awaitCall();
        call.answer("At 9:00");

        // then
        Assert.assertEquals("At 9:00", joinDeltas(pending.get().events(), "content"));
        Assert.assertEquals(List.of("SYSTEM", "USER", "ASSISTANT", "USER"), roles(call));
        Assert.assertEquals("When is it?", call.request.messages.get(3).text);
    }

    @Test
    public void answersTestMessageWhole() throws Exception {
        // given
        Future<RawAnswer> pending = exchangeInBackground(this.outlook.testMessage());
        ScriptedCall call = this.backend.awaitCall();

        // when
        call.sink.reasoning("Easy");
        call.sink.text("OK");
        call.finish(new ChatUsage(3, 4, 7));

        // then
        RawAnswer answer = pending.get();
        JSONObject message = choice(answer.body).getJSONObject("message");
        Assert.assertEquals(200, answer.status);
        Assert.assertTrue(answer.header("Content-Type").startsWith("application/json"));
        Assert.assertEquals("OK", message.getString("content"));
        Assert.assertEquals("Easy", message.getString("reasoning_content"));
        Assert.assertEquals(7, new JSONObject(answer.body).getJSONObject("usage").getInt("total_tokens"));
    }

    @Test
    public void reportsRateLimitWithWholeSeconds() throws Exception {
        RawAnswer answer = failSummary(FailureKind.RATE_LIMITED);

        Assert.assertEquals(429, answer.status);
        Assert.assertEquals("7", answer.header("Retry-After"));
        assertReadableError(answer);
    }

    @Test
    public void reportsBusyServerWithMessage() throws Exception {
        RawAnswer answer = failSummary(FailureKind.UPSTREAM_BUSY);

        Assert.assertEquals(503, answer.status);
        assertReadableError(answer);
    }

    @Test
    public void reportsSignedOutPhoneAsUnavailable() throws Exception {
        RawAnswer answer = failSummary(FailureKind.SIGNED_OUT);

        Assert.assertEquals(503, answer.status);
        Assert.assertNull(answer.header("Retry-After"));
        Assert.assertEquals("DeepSeek is signed out on this phone. Open DeepSeek and sign in.",
                answer.error().getString("message"));
    }

    @Test
    public void keepsRetriesFromDeepSeekWhileItAsksForVerification() throws Exception {
        failSummary(FailureKind.VERIFICATION_NEEDED);

        RawAnswer retry = exchange(this.outlook.summary());

        Assert.assertEquals(503, retry.status);
        Assert.assertNull(retry.header("Retry-After"));
        Assert.assertEquals(
                "DeepSeek asks for a captcha, so Local API is paused. Open DeepSeek on the phone, "
                        + "send a message, solve the captcha, then switch Local API off and on.",
                retry.error().getString("message"));
        Assert.assertNull(this.backend.pollCall(0L));
    }

    @Test
    public void endsBrokenStreamWithErrorObject() throws Exception {
        // given
        Future<RawAnswer> pending = exchangeInBackground(this.outlook.summary());
        ScriptedCall call = this.backend.awaitCall();

        // when
        call.sink.text("Half");
        call.fail(FailureKind.UPSTREAM_ERROR, 0L);

        // then
        List<String> events = pending.get().events();
        JSONObject last = new JSONObject(events.get(events.size() - 1));
        Assert.assertEquals("Half", joinDeltas(events.subList(0, events.size() - 1), "content"));
        Assert.assertEquals("Scripted failure", last.getJSONObject("error").getString("message"));
    }

    @Test
    public void rejectsWrongKeyForModelList() throws Exception {
        assertWrongKey(exchange(new OutlookRequests("127.0.0.1:" + this.port, WRONG_KEY).modelList(MODELS)));
    }

    @Test
    public void rejectsWrongKeyForSummary() throws Exception {
        assertWrongKey(exchange(new OutlookRequests("127.0.0.1:" + this.port, WRONG_KEY).summary()));
        Assert.assertNull(this.backend.pollCall(0L));
    }

    private RawAnswer failSummary(FailureKind kind) throws Exception {
        Future<RawAnswer> pending = exchangeInBackground(this.outlook.summary());
        this.backend.awaitCall().fail(kind, RETRY_AFTER_MS);
        return pending.get();
    }

    private Future<RawAnswer> exchangeInBackground(String request) {
        return this.clients.submit(() -> exchange(request));
    }

    private RawAnswer exchange(String request) throws IOException {
        return RawAnswer.parse(RawClient.exchange(this.port, request));
    }

    private static void assertListsModels(RawAnswer answer) throws JSONException {
        JSONArray models = new JSONObject(answer.body).getJSONArray("data");
        Assert.assertEquals(200, answer.status);
        Assert.assertEquals(2, models.length());
        Assert.assertEquals("fake-chat", models.getJSONObject(0).getString("id"));
        Assert.assertEquals("fake-reasoner", models.getJSONObject(1).getString("id"));
    }

    private static void assertWrongKey(RawAnswer answer) throws JSONException {
        Assert.assertEquals(401, answer.status);
        assertReadableError(answer);
    }

    private static void assertReadableError(RawAnswer answer) throws JSONException {
        Assert.assertTrue(answer.header("Content-Type").startsWith("application/json"));
        Assert.assertFalse(answer.error().getString("message").isEmpty());
        Assert.assertNotEquals("insufficient_quota", answer.error().getString("code"));
        Assert.assertNotEquals("insufficient_quota", answer.error().getString("type"));
    }

    private static List<String> roles(ScriptedCall call) {
        List<String> roles = new ArrayList<>();
        for (ChatMessage message : call.request.messages) {
            roles.add(message.role.name());
        }
        return roles;
    }

    private static String joinDeltas(List<String> events, String field) throws JSONException {
        StringBuilder joined = new StringBuilder();
        for (String event : events) {
            if (!DONE.equals(event)) {
                joined.append(choice(event).getJSONObject("delta").optString(field));
            }
        }
        return joined.toString();
    }

    private static JSONObject choice(String json) throws JSONException {
        return new JSONObject(json).getJSONArray("choices").getJSONObject(0);
    }

}
