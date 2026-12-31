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
package app.hxreborn.extension.outlook.summarize.chat;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;

import app.hxreborn.extension.outlook.summarize.provider.KeyState;
import app.hxreborn.extension.outlook.summarize.provider.ProviderConfig;
import app.hxreborn.extension.outlook.summarize.provider.ProviderFixtures;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class ChatClientTest {

    private static final String MODEL = "gpt-test";

    private static final String API_KEY = "sk-test-key";

    private static final String REPLY_TEXT = "The summary.";

    private static final String SUCCESS_BODY = completion(REPLY_TEXT);

    private static final String UNAUTHORIZED_BODY = "{\"error\":{\"message\":\"Incorrect API key provided\","
            + "\"type\":\"invalid_request_error\"}}";

    private static final String STRING_ERROR_BODY = "{\"error\":\"model is loading\"}";

    private static final String EMPTY_CHOICES_BODY = "{\"choices\":[]}";

    private static final String NULL_CONTENT_BODY = "{\"choices\":[{\"message\":{\"content\":null}}]}";

    private static final String BLANK_CONTENT_BODY = completion("   ");

    private static final String CHAT_PATH_LINE = "POST /v1/chat/completions HTTP/1.1";

    private static final String PUBLIC_HTTP_URL = "http://93.184.216.34/v1";

    private static final String CONTENT = "content";

    private static final String DONE = "data: [DONE]\n\n";

    private static final int SHORT_TIMEOUT_MS = 300;

    private static final int CANCEL_TIMEOUT_MS = 2_000;

    private static final long JOIN_TIMEOUT_MS = 10_000;

    private static final int LONGER_THAN_JOIN_TIMEOUT_MS = 60_000;

    private static final int OVER_DEEP_NESTING = 100;

    private static final int STREAM_BUDGET_LEFT_AFTER_FILLER = 20;

    private static final int FILLER_LINE_BYTES = 512 * 1024;

    private static final long FINAL_CHUNK_PAUSE_MS = 300;

    private static final String QUERY_SECRET = "query-secret-0123";

    private static final String REFUSING_LOOPBACK = "127.0.0.2";

    private static final Pattern CONTENT_LENGTH = Pattern.compile("(?i)content-length: *(\\d+)");

    private static final String ANDROID_HTTP_HANDLER = "com.android.okhttp.HttpHandler";

    private static final String UNRESOLVABLE_HOST = "llm.example.invalid";

    private static final String SESSION_ID = "ses_0123456789abcdef0123456789abcdef";

    private static final long POLL_INTERVAL_MS = 10;

    private static final long SPLIT_DELAY_MS = 50;

    private static final List<ChatMessage> MESSAGES = Arrays.asList(new ChatMessage(ChatMessage.SYSTEM, "Be brief."),
            new ChatMessage(ChatMessage.USER, "Summarize \"this\"."));

    private LocalChatServer server;

    @Before
    public void startServer() throws IOException {
        this.server = new LocalChatServer();
        this.server.respondWith(200, SUCCESS_BODY);
    }

    @After
    public void stopServer() {
        this.server.close();
    }

    @Test
    public void successReturnsContentAndSendsExpectedRequest() throws JSONException {
        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertTrue(reply.isSuccess());
        assertEquals(REPLY_TEXT, reply.text);
        assertNull(reply.failure);
        assertEquals(CHAT_PATH_LINE, this.server.requestLine());
        assertEquals("Bearer " + API_KEY, this.server.header("Authorization"));
        assertEquals("application/json", this.server.header("Content-Type"));
        JSONObject sent = new JSONObject(this.server.requestBody());
        assertEquals(MODEL, sent.getString("model"));
        assertFalse(sent.getBoolean("stream"));
        JSONArray messages = sent.getJSONArray("messages");
        assertEquals(2, messages.length());
        assertEquals(ChatMessage.USER, messages.getJSONObject(1).getString("role"));
        assertEquals("Summarize \"this\".", messages.getJSONObject(1).getString("content"));
    }

    @Test
    public void emptyKeySendsNoAuthorizationHeader() {
        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, "").complete(MESSAGES);

        // then
        assertTrue(reply.isSuccess());
        assertNull(this.server.header("Authorization"));
    }

    @Test
    public void unauthorizedCarriesProviderMessage() {
        // given
        this.server.respondWith(401, UNAUTHORIZED_BODY);

        // when
        ChatReply reply = androidClient(this.server.baseUrl()).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.UNAUTHORIZED, reply.failure);
        assertEquals(401, reply.httpStatus);
        assertEquals("Incorrect API key provided", reply.providerMessage);
        assertNull(reply.text);
    }

    @Test
    public void forbiddenIsDistinctFromUnauthorized() {
        // given
        this.server.respondWith(403, "");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.FORBIDDEN, reply.failure);
        assertEquals("", reply.providerMessage);
    }

    @Test
    public void notFoundMapsToNotFound() {
        // given
        this.server.respondWith(404, "{\"error\":{\"message\":\"model not found\"}}");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.NOT_FOUND, reply.failure);
        assertEquals(404, reply.httpStatus);
        assertEquals("model not found", reply.providerMessage);
    }

    @Test
    public void serverErrorMapsToProviderErrorWithStringForm() {
        // given
        this.server.respondWith(500, STRING_ERROR_BODY);

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.PROVIDER_ERROR, reply.failure);
        assertEquals(500, reply.httpStatus);
        assertEquals("model is loading", reply.providerMessage);
    }

    @Test
    public void providerMessageIsCappedAndSingleLine() {
        // given
        String longMessage = "line one\n" + new String(new char[500]).replace('\0', 'x');
        this.server.respondWith(500, "{\"error\":{\"message\":\"" + longMessage.replace("\n", "\\n") + "\"}}");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(300, reply.providerMessage.length());
        assertTrue(reply.providerMessage.startsWith("line one x"));
    }

    @Test
    public void unparseableErrorBodyGivesEmptyProviderMessage() {
        // given
        this.server.respondWith(502, "<html>Bad gateway</html>");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.PROVIDER_ERROR, reply.failure);
        assertEquals("", reply.providerMessage);
    }

    @Test
    public void closedPortIsUnreachable() throws IOException {
        // given
        int closedPort;
        try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            closedPort = socket.getLocalPort();
        }

        // when
        ChatReply reply = client("http://127.0.0.1:" + closedPort + "/v1", MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.UNREACHABLE, reply.failure);
        assertEquals(0, reply.httpStatus);
    }

    @Test
    public void malformedUrlIsInvalid() {
        // when
        ChatReply reply = client("not a url", MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.INVALID_URL, reply.failure);
    }

    @Test
    public void ftpSchemeIsInvalid() {
        // when
        ChatReply reply = client("ftp://example.com/v1", MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.INVALID_URL, reply.failure);
    }

    @Test
    public void missingHostIsInvalid() {
        // when
        ChatReply reply = client("http:///v1", MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.INVALID_URL, reply.failure);
    }

    @Test
    public void emptyModelIsNotConfigured() {
        // when
        ChatReply reply = client(this.server.baseUrl(), "", API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.NOT_CONFIGURED, reply.failure);
        assertEquals(0, this.server.requestCount());
    }

    @Test
    public void emptyBaseUrlIsNotConfigured() {
        // when
        ChatReply reply = client("  ", MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.NOT_CONFIGURED, reply.failure);
    }

    @Test
    public void emptyChoicesIsEmptyReply() {
        // given
        this.server.respondWith(200, EMPTY_CHOICES_BODY);

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.EMPTY_REPLY, reply.failure);
    }

    @Test
    public void nullAndBlankContentAreEmptyReply() {
        // given
        ChatClient client = client(this.server.baseUrl(), MODEL, API_KEY);

        // when
        this.server.respondWith(200, NULL_CONTENT_BODY);
        ChatReply nullContent = client.complete(MESSAGES);
        this.server.respondWith(200, BLANK_CONTENT_BODY);
        ChatReply blankContent = client.complete(MESSAGES);

        // then
        assertEquals(ChatFailure.EMPTY_REPLY, nullContent.failure);
        assertEquals(ChatFailure.EMPTY_REPLY, blankContent.failure);
    }

    @Test
    public void unparseableSuccessBodyIsMalformedReply() {
        // given
        this.server.respondWith(200, "<html>Sign in</html>");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.MALFORMED_REPLY, reply.failure);
    }

    @Test
    public void leadingThinkBlockIsStripped() {
        // given
        this.server.respondWith(200, completion("<think>\nreasoning here\n</think>\n\n" + REPLY_TEXT));

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(REPLY_TEXT, reply.text);
    }

    @Test
    public void replyThatIsOnlyAThinkBlockIsEmptyReply() {
        // given
        this.server.respondWith(200, completion("<think>only thoughts</think>"));

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.EMPTY_REPLY, reply.failure);
    }

    @Test
    public void trailingSlashBaseUrlHitsChatCompletions() {
        // when
        ChatReply reply = client(this.server.baseUrl() + "//", MODEL, API_KEY).complete(MESSAGES);

        // then
        assertTrue(reply.isSuccess());
        assertEquals(CHAT_PATH_LINE, this.server.requestLine());
    }

    @Test
    public void baseUrlAlreadyEndingInChatCompletionsIsKept() {
        // when
        ChatReply reply = client(this.server.baseUrl() + "/chat/completions", MODEL, API_KEY).complete(MESSAGES);

        // then
        assertTrue(reply.isSuccess());
        assertEquals(CHAT_PATH_LINE, this.server.requestLine());
    }

    @Test
    public void requestBodyHasOnlyModelMessagesAndStream() throws JSONException {
        // when
        client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        JSONObject sent = new JSONObject(this.server.requestBody());
        assertEquals(3, sent.length());
        assertTrue(sent.has("model"));
        assertTrue(sent.has("messages"));
        assertTrue(sent.has("stream"));
    }

    @Test
    public void queryStringIsKeptAfterTheCompletionsPath() {
        // when
        ChatReply reply = client(this.server.baseUrl() + "?tenant=a", MODEL, API_KEY).complete(MESSAGES);

        // then
        assertTrue(reply.isSuccess());
        assertEquals("POST /v1/chat/completions?tenant=a HTTP/1.1", this.server.requestLine());
    }

    @Test
    public void uppercaseSchemeReachesTheServer() {
        // when
        ChatReply reply = client("HTTP://127.0.0.1:" + this.server.port() + "/v1", MODEL, API_KEY).complete(MESSAGES);

        // then
        assertTrue(reply.isSuccess());
        assertEquals(CHAT_PATH_LINE, this.server.requestLine());
    }

    @Test
    public void unresolvableHostIsReportedByName() {
        // when
        ChatReply reply = client("https://llm.example.invalid/v1", MODEL, API_KEY).complete(MESSAGES);
        ModelList models = client("https://llm.example.invalid/v1", MODEL, API_KEY).listModels();

        // then
        assertEquals(ChatFailure.HOST_NOT_FOUND, reply.failure);
        assertEquals("llm.example.invalid", reply.unresolvedHost());
        assertEquals(ChatFailure.HOST_NOT_FOUND, models.failure.failure);
        assertEquals("llm.example.invalid", models.failure.unresolvedHost());
    }

    @Test
    public void unresolvablePlainHttpHostIsReportedByNameBeforeTheCleartextCheck() {
        // when
        ChatReply reply = client("http://llm.example.invalid/v1", MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.HOST_NOT_FOUND, reply.failure);
        assertEquals("llm.example.invalid", reply.unresolvedHost());
    }

    @Test
    public void cleartextToAPublicAddressSendsNothing() {
        // when
        ChatReply reply = client(PUBLIC_HTTP_URL, MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.CLEARTEXT_NOT_ALLOWED, reply.failure);
        assertEquals(0, this.server.requestCount());
    }

    @Test
    public void redirectIsReportedAndNotFollowed() {
        // given
        this.server.respondWith(302, "");
        this.server.addResponseHeader("Location", this.server.baseUrl() + "/elsewhere");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.REDIRECT, reply.failure);
        assertEquals(302, reply.httpStatus);
        assertEquals(1, this.server.requestCount());
        assertEquals(Arrays.asList(CHAT_PATH_LINE), this.server.requestLines());
    }

    @Test
    public void oversizedSuccessBodyWithLengthIsTooLarge() {
        // given
        this.server.respondWith(200, completion(repeat('a', ChatClient.MAX_SUCCESS_BODY_BYTES)));

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.TOO_LARGE, reply.failure);
    }

    @Test
    public void oversizedSuccessBodyOfUnknownLengthIsTooLarge() {
        // given
        this.server.useUnknownLength();
        this.server.respondWith(200, completion(repeat('a', ChatClient.MAX_SUCCESS_BODY_BYTES)));

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.TOO_LARGE, reply.failure);
    }

    @Test
    public void successBodyOfUnknownLengthIsRead() {
        // given
        this.server.useUnknownLength();

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(REPLY_TEXT, reply.text);
    }

    @Test
    public void oversizedErrorBodyIsCutBeforeParsing() {
        // given
        this.server.useUnknownLength();
        this.server.respondWith(500,
                "{\"error\":{\"message\":\"" + repeat('x', ChatClient.MAX_ERROR_BODY_BYTES * 4) + "\"}}");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.PROVIDER_ERROR, reply.failure);
        assertEquals(500, reply.httpStatus);
        assertEquals("", reply.providerMessage);
    }

    @Test
    public void longAnswerIsCappedAtTheAnswerLimit() {
        // given
        this.server.respondWith(200, completion(repeat('b', ChatClient.MAX_ANSWER_CHARS + 100)));

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatClient.MAX_ANSWER_CHARS, reply.text.length());
    }

    @Test
    public void contentPartsAreJoinedFromTextParts() {
        // given
        this.server
            .respondWith(200, "{\"choices\":[{\"message\":{\"content\":[{\"type\":\"text\",\"text\":\"Part one. \"},"
                    + "{\"type\":\"image_url\",\"image_url\":{\"url\":\"x\"}},{\"type\":\"text\",\"text\":\"Part two.\"}]}}]}");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals("Part one. Part two.", reply.text);
    }

    @Test
    public void refusalIsReturnedWhenContentIsNull() {
        // given
        this.server.respondWith(200, "{\"choices\":[{\"message\":{\"content\":null,\"refusal\":\"I cannot help.\"}}]}");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals("I cannot help.", reply.text);
    }

    @Test
    public void errorObjectInsideSuccessIsProviderError() {
        // given
        this.server.respondWith(200, "{\"error\":{\"message\":\"Upstream failed\"}}");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.PROVIDER_ERROR, reply.failure);
        assertEquals(200, reply.httpStatus);
        assertEquals("Upstream failed", reply.providerMessage);
    }

    @Test
    public void choiceErrorInsideSuccessIsProviderError() {
        // given
        this.server.respondWith(200, "{\"choices\":[{\"error\":{\"message\":\"Model crashed\"}}]}");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.PROVIDER_ERROR, reply.failure);
        assertEquals("Model crashed", reply.providerMessage);
    }

    @Test
    public void unclosedThinkBlockIsNoAnswer() {
        // given
        this.server.respondWith(200, completion("<think>private reasoning that never ends"));

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.EMPTY_REPLY, reply.failure);
        assertNull(reply.text);
    }

    @Test
    public void reasoningOnlyReplyCutByLengthIsOutOfTokens() {
        // given
        this.server.respondWith(200, "{\"choices\":[{\"finish_reason\":\"length\",\"message\":{\"content\":null,"
                + "\"reasoning_content\":\"secret thoughts\",\"reasoning\":\"more\"}}]}");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.OUT_OF_TOKENS, reply.failure);
        assertNull(reply.text);
    }

    @Test
    public void paymentRequiredIsNoCredit() {
        // given
        this.server.respondWith(402, "{\"error\":{\"message\":\"Insufficient Balance\"}}");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.NO_CREDIT, reply.failure);
        assertEquals("Insufficient Balance", reply.providerMessage);
    }

    @Test
    public void insufficientQuotaCodeIsNoCreditEvenAsRateLimit() {
        // given
        this.server.respondWith(429,
                "{\"error\":{\"message\":\"You exceeded your quota\",\"type\":\"insufficient_quota\","
                        + "\"code\":\"insufficient_quota\"}}");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.NO_CREDIT, reply.failure);
    }

    @Test
    public void rateLimitCarriesRetryAfterSeconds() {
        // given
        this.server.respondWith(429, "{\"error\":{\"message\":\"Slow down\"}}");
        this.server.addResponseHeader("Retry-After", "17");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.RATE_LIMITED, reply.failure);
        assertEquals(17, reply.retryAfterSeconds);
        assertEquals("Slow down", reply.providerMessage);
    }

    @Test
    public void rateLimitWithoutRetryAfterHasZeroSeconds() {
        // given
        this.server.respondWith(429, "");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.RATE_LIMITED, reply.failure);
        assertEquals(0, reply.retryAfterSeconds);
    }

    @Test
    public void silentServerTimesOut() {
        // given
        this.server.holdResponses();
        ChatClient client = new ChatClient(
                ProviderFixtures.config(this.server.baseUrl(), MODEL, API_KEY, KeyState.SAVED), SHORT_TIMEOUT_MS,
                SHORT_TIMEOUT_MS);

        // when
        ChatReply reply = client.complete(MESSAGES);

        // then
        assertEquals(ChatFailure.TIMEOUT, reply.failure);
    }

    @Test
    public void apiKeyIsRedactedFromTheProviderMessage() {
        // given
        this.server.respondWith(400,
                "{\"error\":{\"message\":\"Bad header Bearer " + API_KEY + " for " + API_KEY + "\"}}");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertFalse(reply.providerMessage.contains(API_KEY));
        assertEquals("Bad header Bearer " + ChatClient.REDACTED_KEY + " for " + ChatClient.REDACTED_KEY,
                reply.providerMessage);
    }

    @Test
    public void keyWithLineBreakIsInvalidAndSendsNothing() {
        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, "sk-a\r\nX-Injected: 1").complete(MESSAGES);

        // then
        assertEquals(ChatFailure.INVALID_KEY, reply.failure);
        assertEquals(0, this.server.requestCount());
    }

    @Test
    public void unreadableKeySendsNothing() {
        // given
        ChatClient client = new ChatClient(
                ProviderFixtures.config(this.server.baseUrl(), MODEL, "", KeyState.UNREADABLE));

        // when
        ChatReply reply = client.complete(MESSAGES);

        // then
        assertEquals(ChatFailure.KEY_UNREADABLE, reply.failure);
        assertEquals(0, this.server.requestCount());
    }

    @Test
    public void cancelledClientSendsNothing() {
        // given
        ChatClient client = client(this.server.baseUrl(), MODEL, API_KEY);
        client.cancel();

        // when
        ChatReply reply = client.complete(MESSAGES);

        // then
        assertEquals(ChatFailure.CANCELLED, reply.failure);
        assertEquals(0, this.server.requestCount());
    }

    @Test
    public void cancelDuringRequestEndsItAsCancelled() throws InterruptedException {
        // given
        this.server.holdResponses();
        ChatClient client = client(this.server.baseUrl(), MODEL, API_KEY);
        AtomicReference<ChatReply> result = new AtomicReference<>();
        Thread worker = new Thread(() -> result.set(client.complete(MESSAGES)));
        worker.start();
        assertTrue(this.server.awaitFirstRequest());

        // when
        client.cancel();
        worker.join(JOIN_TIMEOUT_MS);

        // then
        assertFalse(worker.isAlive());
        assertEquals(ChatFailure.CANCELLED, result.get().failure);
        assertEquals(1, this.server.requestCount());
    }

    @Test
    public void streamAssemblesTheAnswerInOrderAndReportsDeltas() throws JSONException {
        // given
        this.server.respondWithEvents(event(delta("role", "assistant")), event(delta(CONTENT, "The ")),
                event(delta(CONTENT, "sum")), event(delta(CONTENT, "mary."), "stop"), DONE);
        RecordingProgress progress = new RecordingProgress();

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, progress);

        // then
        assertTrue(reply.isSuccess());
        assertEquals(REPLY_TEXT, reply.text);
        assertEquals("", reply.thinking);
        assertEquals(Arrays.asList("The ", "sum", "mary."), progress.answerDeltas());
        assertEquals("", progress.thinking());
        JSONObject sent = new JSONObject(this.server.requestBody());
        assertTrue(sent.getBoolean("stream"));
        assertTrue(this.server.header("Accept").contains("text/event-stream"));
    }

    @Test
    public void streamReadsThinkingFromReasoningContent() {
        // given
        this.server.respondWithEvents(event(delta("reasoning_content", "Look at ")),
                event(delta("reasoning_content", "the sender.")), event(delta(CONTENT, REPLY_TEXT)), DONE);
        RecordingProgress progress = new RecordingProgress();

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, progress);

        // then
        assertEquals(REPLY_TEXT, reply.text);
        assertEquals("Look at the sender.", reply.thinking);
        assertEquals("Look at the sender.", progress.thinking());
        assertEquals(REPLY_TEXT, progress.answer());
    }

    @Test
    public void streamReadsThinkingFromReasoning() {
        // given
        this.server.respondWithEvents(event(delta("reasoning", "Short thought.")), event(delta(CONTENT, REPLY_TEXT)),
                DONE);
        RecordingProgress progress = new RecordingProgress();

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, progress);

        // then
        assertEquals(REPLY_TEXT, reply.text);
        assertEquals("Short thought.", reply.thinking);
        assertFalse(reply.text.contains("thought"));
    }

    @Test
    public void streamSplitsInlineThinkTagsAcrossChunks() {
        // given
        this.server.respondWithEvents(event(delta(CONTENT, "\n<th")), event(delta(CONTENT, "ink>reason")),
                event(delta(CONTENT, "ing</th")), event(delta(CONTENT, "ink>\n\nThe sum")),
                event(delta(CONTENT, "mary.")), DONE);
        RecordingProgress progress = new RecordingProgress();

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, progress);

        // then
        assertEquals(REPLY_TEXT, reply.text);
        assertEquals("reasoning", reply.thinking);
        assertEquals("reasoning", progress.thinking());
        assertEquals(REPLY_TEXT, progress.answer());
    }

    @Test
    public void streamWithoutDoneCompletesAtTheEnd() {
        // given
        this.server.respondWithEvents(event(delta(CONTENT, REPLY_TEXT), "stop"), event("{\"choices\":[]}"));

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertTrue(reply.isSuccess());
        assertEquals(REPLY_TEXT, reply.text);
    }

    @Test
    public void streamIgnoresCommentsBlankLinesAndOtherFields() {
        // given
        this.server.respondWithEvents(": OPENROUTER PROCESSING\r\n\r\n", "\n\n",
                "event: message\r\nid: 1\r\ndata: " + delta(CONTENT, "The ") + "\r\n\r\n",
                ": keep-alive\n\n" + event(delta(CONTENT, "summary.")), DONE);

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertEquals(REPLY_TEXT, reply.text);
    }

    @Test
    public void streamRequestAnsweredWithPlainJsonIsParsed() {
        // given
        this.server.respondWith(200, "{\"choices\":[{\"message\":{\"content\":\"" + REPLY_TEXT
                + "\",\"reasoning_content\":\"Thoughts.\"}}]}");
        RecordingProgress progress = new RecordingProgress();

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, progress);

        // then
        assertEquals(REPLY_TEXT, reply.text);
        assertEquals("Thoughts.", reply.thinking);
        assertEquals(REPLY_TEXT, progress.answer());
    }

    @Test
    public void plainReplyFillsThinkingFromReasoningFields() {
        // given
        ChatClient client = client(this.server.baseUrl(), MODEL, API_KEY);

        // when
        this.server.respondWith(200,
                "{\"choices\":[{\"message\":{\"content\":\"" + REPLY_TEXT + "\",\"reasoning_content\":\"First.\"}}]}");
        ChatReply reasoningContent = client.complete(MESSAGES);
        this.server.respondWith(200,
                "{\"choices\":[{\"message\":{\"content\":\"" + REPLY_TEXT + "\",\"reasoning\":\"Second.\"}}]}");
        ChatReply reasoning = client.complete(MESSAGES);
        this.server.respondWith(200, completion("<think>Third.</think>" + REPLY_TEXT));
        ChatReply inline = client.complete(MESSAGES);

        // then
        assertEquals("First.", reasoningContent.thinking);
        assertEquals("Second.", reasoning.thinking);
        assertEquals("Third.", inline.thinking);
        assertEquals(REPLY_TEXT, inline.text);
    }

    @Test
    public void streamErrorObjectKeepsThePartialAnswer() {
        // given
        this.server.respondWithEvents(event(delta(CONTENT, "Half an answer")),
                event("{\"error\":{\"message\":\"Overloaded for " + API_KEY + "\",\"code\":502},"
                        + "\"choices\":[{\"delta\":{\"content\":\"\"},\"finish_reason\":\"error\"}]}"),
                DONE);

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertEquals(ChatFailure.PROVIDER_ERROR, reply.failure);
        assertEquals(200, reply.httpStatus);
        assertEquals("Overloaded for " + ChatClient.REDACTED_KEY, reply.providerMessage);
        assertEquals("Half an answer", reply.partialText);
        assertNull(reply.text);
    }

    @Test
    public void streamErrorFinishReasonWithoutAnErrorObjectKeepsThePartialAnswer() {
        // given
        this.server.respondWithEvents(event(delta(CONTENT, "Half an answer")), event(delta(CONTENT, "", "error")),
                DONE);

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertEquals(ChatFailure.PROVIDER_ERROR, reply.failure);
        assertEquals(200, reply.httpStatus);
        assertEquals("Half an answer", reply.partialText);
        assertNull(reply.text);
    }

    @Test
    public void completionWithAnErrorFinishReasonKeepsThePartialAnswer() {
        // given
        this.server.respondWith(200,
                "{\"choices\":[{\"finish_reason\":\"error\",\"message\":{\"content\":\"Half an answer\"}}]}");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.PROVIDER_ERROR, reply.failure);
        assertEquals(200, reply.httpStatus);
        assertEquals("Half an answer", reply.partialText);
        assertNull(reply.text);
    }

    @Test
    public void cleartextRequestConnectsToTheAddressTheCheckAccepted() {
        // given
        this.server.respondWith(200, completion(REPLY_TEXT));
        List<String> lookups = new CopyOnWriteArrayList<>();
        AddressResolver resolver = (host) -> {
            lookups.add(host);
            return new InetAddress[] { InetAddress.getLoopbackAddress() };
        };
        String baseUrl = "http://" + UNRESOLVABLE_HOST + ":" + this.server.port() + "/v1";
        ChatClient client = new ChatClient(ProviderFixtures.config(baseUrl, MODEL, API_KEY, KeyState.SAVED),
                CANCEL_TIMEOUT_MS, CANCEL_TIMEOUT_MS, new QueuedBackgroundExecutor(), resolver);

        // when
        ChatReply reply = client.complete(MESSAGES);

        // then
        assertEquals(REPLY_TEXT, reply.text);
        assertEquals(Collections.singletonList(UNRESOLVABLE_HOST), lookups);
        assertEquals(1, this.server.requestCount());
    }

    @Test
    public void cleartextHostWithAPublicAddressAmongItsAddressesSendsNothing() throws UnknownHostException {
        // given
        InetAddress[] addresses = { InetAddress.getLoopbackAddress(), InetAddress.getByName("8.8.8.8") };
        String baseUrl = "http://" + UNRESOLVABLE_HOST + ":" + this.server.port() + "/v1";
        ChatClient client = new ChatClient(ProviderFixtures.config(baseUrl, MODEL, API_KEY, KeyState.SAVED),
                CANCEL_TIMEOUT_MS, CANCEL_TIMEOUT_MS, new QueuedBackgroundExecutor(), (host) -> addresses);

        Exchange exchange = new Exchange();
        client.recordExchange(exchange);

        // when
        ChatReply reply = client.complete(MESSAGES);

        // then
        assertEquals(ChatFailure.CLEARTEXT_NOT_ALLOWED, reply.failure);
        assertEquals(0, this.server.requestCount());
        assertFalse(exchange.wasSent());
    }

    @Test
    public void opencodeChatCarriesTheSessionAndItsOwnUserAgent() {
        // given
        this.server.respondWith(200, completion(REPLY_TEXT));
        ChatClient client = clientFor("opencode.ai", SESSION_ID);
        Exchange exchange = new Exchange();
        client.recordExchange(exchange);

        // when
        ChatReply reply = client.complete(MESSAGES);

        // then
        assertEquals(REPLY_TEXT, reply.text);
        assertEquals(SESSION_ID, this.server.header("x-opencode-session"));
        assertTrue(this.server.header("user-agent").startsWith("hxreborn-outlook-summary/"));
        assertTrue(exchange.requestText().contains("x-opencode-session: " + SESSION_ID));
    }

    @Test
    public void otherProvidersGetNoSessionHeader() {
        // given
        this.server.respondWith(200, completion(REPLY_TEXT));

        // when
        clientFor("openrouter.ai", SESSION_ID).complete(MESSAGES);

        // then
        assertNull(this.server.header("x-opencode-session"));
        assertFalse(this.server.header("user-agent").startsWith("hxreborn-outlook-summary/"));
    }

    @Test
    public void streamStartingWithAByteOrderMarkIsRead() {
        // given
        this.server.respondWithEvents("\uFEFF" + event(delta(CONTENT, REPLY_TEXT)), DONE);

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertEquals(REPLY_TEXT, reply.text);
    }

    @Test
    public void loggedUrlHidesQueryValuesButTheRequestKeepsThem() {
        // given
        this.server.respondWith(200, completion(REPLY_TEXT));
        String baseUrl = this.server.baseUrl() + "?token=query-secret&api-version=1";
        ChatClient client = client(baseUrl, MODEL, API_KEY);
        Exchange exchange = new Exchange();
        client.recordExchange(exchange);

        // when
        client.complete(MESSAGES);

        // then
        assertTrue(this.server.requestLine().contains("token=query-secret&api-version=1"));
        assertTrue(exchange.url.endsWith("/chat/completions?token=<redacted>&api-version=<redacted>"));
        assertFalse(exchange.url.contains("query-secret"));
    }

    @Test
    public void unauthorizedStatusSurvivesAStalledErrorBody() {
        // given
        this.server.respondWithHeldBody(401, "{\"error\":");
        ChatClient client = new ChatClient(
                ProviderFixtures.config(this.server.baseUrl(), MODEL, API_KEY, KeyState.SAVED), SHORT_TIMEOUT_MS,
                SHORT_TIMEOUT_MS);

        // when
        ChatReply reply = client.complete(MESSAGES);

        // then
        assertEquals(ChatFailure.UNAUTHORIZED, reply.failure);
        assertEquals(401, reply.httpStatus);
    }

    @Test
    public void cancelBeforeTheStreamEndsIsNeverASuccess() {
        // given
        this.server.respondWithEvents("data: " + delta(CONTENT, REPLY_TEXT, "stop"));
        AtomicReference<ChatClient> client = new AtomicReference<>();
        client.set(new ChatClient(ProviderFixtures.config(this.server.baseUrl(), MODEL, API_KEY, KeyState.SAVED),
                CANCEL_TIMEOUT_MS, CANCEL_TIMEOUT_MS, new QueuedBackgroundExecutor()));
        ChatProgressListener cancelOnAnswer = new ChatProgressListener() {
            @Override
            public void onThinking(String delta) {
            }

            @Override
            public void onAnswer(String delta) {
                client.get().cancel();
            }
        };

        // when
        ChatReply reply = client.get().stream(MESSAGES, cancelOnAnswer);

        // then
        assertEquals(ChatFailure.CANCELLED, reply.failure);
        assertEquals(REPLY_TEXT, reply.partialText);
    }

    @Test
    public void cancelDuringAJsonReplyToAStreamIsNeverASuccess() {
        // given
        this.server.respondWith(200, SUCCESS_BODY);
        AtomicReference<ChatClient> client = new AtomicReference<>();
        client.set(new ChatClient(ProviderFixtures.config(this.server.baseUrl(), MODEL, API_KEY, KeyState.SAVED),
                CANCEL_TIMEOUT_MS, CANCEL_TIMEOUT_MS, new QueuedBackgroundExecutor()));
        ChatProgressListener cancelOnAnswer = new ChatProgressListener() {
            @Override
            public void onThinking(String delta) {
            }

            @Override
            public void onAnswer(String delta) {
                client.get().cancel();
            }
        };

        // when
        ChatReply reply = client.get().stream(MESSAGES, cancelOnAnswer);

        // then
        assertEquals(ChatFailure.CANCELLED, reply.failure);
        assertEquals(REPLY_TEXT, reply.partialText);
    }

    @Test
    public void providerMessageHidesAnEchoedQueryValue() {
        // given
        this.server.respondWith(400, "{\"error\":{\"message\":\"Bad token " + QUERY_SECRET + "\"}}");
        String baseUrl = this.server.baseUrl() + "?token=" + QUERY_SECRET;
        ChatClient client = client(baseUrl, MODEL, API_KEY);
        client.recordExchange(new Exchange());

        // when
        ChatReply reply = client.complete(MESSAGES);

        // then
        assertEquals("Bad token <redacted>", reply.providerMessage);
    }

    @Test
    public void streamChoiceErrorIsProviderError() {
        // given
        this.server.respondWithEvents(event("{\"choices\":[{\"error\":{\"message\":\"Model crashed\"}}]}"));

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertEquals(ChatFailure.PROVIDER_ERROR, reply.failure);
        assertEquals("Model crashed", reply.providerMessage);
    }

    @Test
    public void brokenStreamKeepsThePartialAnswer() {
        // given
        this.server.respondWithEvents(event(delta("reasoning_content", "Thinking.")),
                event(delta(CONTENT, "Partial answer")));
        this.server.breakAfterEvents();

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertEquals(ChatFailure.UNREACHABLE, reply.failure);
        assertEquals("Partial answer", reply.partialText);
        assertEquals("Thinking.", reply.thinking);
        assertNull(reply.text);
    }

    @Test
    public void cancelMidStreamReturnsCancelledWithThePartialAnswer() throws InterruptedException {
        // given
        this.server.respondWithEvents(event(delta(CONTENT, "Partial")));
        this.server.holdAfterEvents();
        ChatClient client = new ChatClient(
                ProviderFixtures.config(this.server.baseUrl(), MODEL, API_KEY, KeyState.SAVED), CANCEL_TIMEOUT_MS,
                LONGER_THAN_JOIN_TIMEOUT_MS, (task) -> new Thread(task).start(), InetAddress::getAllByName,
                ChatClientTest::openWithAndroidHttp);
        RecordingProgress progress = new RecordingProgress();
        AtomicReference<ChatReply> result = new AtomicReference<>();
        Thread worker = new Thread(() -> result.set(client.stream(MESSAGES, progress)));
        worker.start();
        assertTrue(progress.awaitAnswer());

        // when
        new Thread(client::cancel).start();
        worker.join(JOIN_TIMEOUT_MS);

        // then
        assertFalse(worker.isAlive());
        assertEquals(ChatFailure.CANCELLED, result.get().failure);
        assertEquals("Partial", result.get().partialText);
    }

    @Test
    public void stoppedStreamIsLoggedAsStoppedWithoutAFailureLine() throws InterruptedException {
        // given
        this.server.respondWithEvents(event(delta(CONTENT, "Partial")));
        this.server.holdAfterEvents();
        ChatClient client = new ChatClient(
                ProviderFixtures.config(this.server.baseUrl(), MODEL, API_KEY, KeyState.SAVED), CANCEL_TIMEOUT_MS,
                CANCEL_TIMEOUT_MS);
        RequestLog log = ChatFixtures.requestLog();
        log.clear();
        ChatRequest request = new ChatRequest(new Handler(Looper.getMainLooper()), null, log, RequestKind.SUMMARY);
        Thread worker = new Thread(() -> request.stream(client, MESSAGES));
        worker.start();
        long deadline = System.currentTimeMillis() + JOIN_TIMEOUT_MS;
        while (request.answer().isEmpty() && System.currentTimeMillis() < deadline) {
            Thread.sleep(POLL_INTERVAL_MS);
        }

        // when
        request.stop();
        worker.join(JOIN_TIMEOUT_MS);

        // then
        assertFalse(worker.isAlive());
        assertEquals("Partial", request.answer());
        LoggedRequest entry = log.entries().get(0);
        assertTrue(entry.wasStopped());
        assertNull(entry.failure());
        for (ShadowLog.LogItem item : ShadowLog.getLogs()) {
            assertFalse(item.msg.contains("failed to reach"));
        }
        log.clear();
    }

    @Test
    public void closeCancelsEveryOverlappingModelFetch() {
        // given
        RecordingChatCalls calls = new RecordingChatCalls();
        ProviderConfig config = ProviderFixtures.config(this.server.baseUrl(), MODEL, API_KEY, KeyState.SAVED);
        RequestLog log = ChatFixtures.requestLog();
        log.clear();
        ChatRequest request = new ChatRequest(new Handler(Looper.getMainLooper()), null, log, RequestKind.MODEL_LIST);
        ChatCall first = calls.create(config);
        ChatCall second = calls.create(config);
        calls.duringNextRequest(() -> {
            calls.duringNextRequest(request::close);
            request.listModels(second);
        });

        // when
        request.listModels(first);

        // then
        assertEquals(2, calls.cancellations());
        log.clear();
    }

    @Test
    public void streamOverTheByteCapIsTooLarge() {
        // given
        String comment = ": " + repeat('x', ChatClient.MAX_EVENT_LINE_BYTES / 2) + "\n";
        List<String> events = new ArrayList<>();
        events.add(event(delta(CONTENT, "Start")));
        for (int written = 0; written <= ChatClient.MAX_STREAM_BODY_BYTES; written += comment.length()) {
            events.add(comment);
        }
        events.add(event(delta(CONTENT, " more")));
        this.server.respondWithEvents(events.toArray(new String[0]));

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertEquals(ChatFailure.TOO_LARGE, reply.failure);
        assertEquals("Start", reply.partialText);
    }

    @Test
    public void streamLongerThanTheSuccessCapCompletes() {
        // given
        String thought = repeat('t', 4_000);
        List<String> events = new ArrayList<>();
        int sent = 0;
        while (sent <= ChatClient.MAX_SUCCESS_BODY_BYTES) {
            String chunk = event(delta("reasoning_content", thought));
            events.add(chunk);
            sent += chunk.length();
        }
        events.add(event(delta(CONTENT, "The ")));
        events.add(event(delta(CONTENT, "summary."), "stop"));
        events.add(DONE);
        this.server.respondWithEvents(events.toArray(new String[0]));
        RecordingProgress progress = new RecordingProgress();

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, progress);

        // then
        assertTrue(reply.isSuccess());
        assertEquals(REPLY_TEXT, reply.text);
        assertEquals(ReplyAssembler.MAX_THINKING_CHARS, reply.thinking.length());
        assertEquals(ReplyAssembler.MAX_THINKING_CHARS, progress.thinking().length());
        assertEquals(REPLY_TEXT, progress.answer());
    }

    @Test
    public void oversizedEventLineIsTooLarge() {
        // given
        this.server.respondWithEvents(event(delta(CONTENT, "Start")),
                "data: " + repeat('x', ChatClient.MAX_EVENT_LINE_BYTES) + "\n\n", event(delta(CONTENT, " more")));

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertEquals(ChatFailure.TOO_LARGE, reply.failure);
        assertEquals("Start", reply.partialText);
    }

    @Test
    public void cancelReturnsBeforeClosingTheSocketAndStopsCallbacks() throws InterruptedException {
        // given
        this.server.respondWithEvents(event(delta(CONTENT, "First")), event(delta(CONTENT, " second")),
                event(delta(CONTENT, " third")), DONE);
        this.server.holdAfterFirstEvent();
        QueuedBackgroundExecutor closer = new QueuedBackgroundExecutor();
        ChatClient client = new ChatClient(
                ProviderFixtures.config(this.server.baseUrl(), MODEL, API_KEY, KeyState.SAVED), CANCEL_TIMEOUT_MS,
                CANCEL_TIMEOUT_MS, closer);
        RecordingProgress progress = new RecordingProgress();
        AtomicReference<ChatReply> result = new AtomicReference<>();
        Thread worker = new Thread(() -> result.set(client.stream(MESSAGES, progress)));
        worker.start();
        assertTrue(progress.awaitAnswer());

        // when
        client.cancel();
        int pendingCloses = closer.pending();
        List<String> deltasAtCancel = progress.answerDeltas();
        this.server.releaseHeldEvents();
        worker.join(JOIN_TIMEOUT_MS);
        closer.runAll();

        // then
        assertEquals(1, pendingCloses);
        assertFalse(worker.isAlive());
        assertEquals(ChatFailure.CANCELLED, result.get().failure);
        assertEquals(Arrays.asList("First"), deltasAtCancel);
        assertEquals(deltasAtCancel, progress.answerDeltas());
        assertEquals("First", result.get().partialText);
    }

    @Test
    public void streamedAnswerIsCappedAtTheAnswerLimit() {
        // given
        String half = repeat('b', ChatClient.MAX_ANSWER_CHARS / 2 + 100);
        this.server.respondWithEvents(event(delta(CONTENT, half)), event(delta(CONTENT, half)),
                event(delta(CONTENT, half)));
        RecordingProgress progress = new RecordingProgress();

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, progress);

        // then
        assertTrue(reply.isSuccess());
        assertEquals(ChatClient.MAX_ANSWER_CHARS, reply.text.length());
        assertEquals(ChatClient.MAX_ANSWER_CHARS, progress.answer().length());
    }

    @Test
    public void silenceBetweenChunksTimesOut() {
        // given
        this.server.respondWithEvents(event(delta(CONTENT, "Early")), event(delta(CONTENT, " late")));
        this.server.delayEventsBy(SHORT_TIMEOUT_MS * 5L);
        ChatClient client = new ChatClient(
                ProviderFixtures.config(this.server.baseUrl(), MODEL, API_KEY, KeyState.SAVED), SHORT_TIMEOUT_MS,
                SHORT_TIMEOUT_MS);

        // when
        ChatReply reply = client.stream(MESSAGES, new RecordingProgress());

        // then
        assertEquals(ChatFailure.TIMEOUT, reply.failure);
        assertEquals("Early", reply.partialText);
    }

    @Test
    public void chunksArrivingWithinTheIdleTimeoutComplete() {
        // given
        this.server.respondWithEvents(event(delta(CONTENT, "The ")), event(delta(CONTENT, "summary.")), DONE);
        this.server.delayEventsBy(SHORT_TIMEOUT_MS / 3);
        ChatClient client = new ChatClient(
                ProviderFixtures.config(this.server.baseUrl(), MODEL, API_KEY, KeyState.SAVED), SHORT_TIMEOUT_MS * 3,
                SHORT_TIMEOUT_MS * 3);

        // when
        ChatReply reply = client.stream(MESSAGES, new RecordingProgress());

        // then
        assertEquals(REPLY_TEXT, reply.text);
    }

    @Test
    public void streamCutByLengthWithoutAnswerIsOutOfTokens() {
        // given
        this.server.respondWithEvents(event(delta("reasoning_content", "Long thoughts")),
                event(delta(CONTENT, ""), "length"), DONE);

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertEquals(ChatFailure.OUT_OF_TOKENS, reply.failure);
        assertEquals("Long thoughts", reply.thinking);
    }

    @Test
    public void streamCutByLengthWithAnAnswerKeepsIt() {
        // given
        this.server.respondWithEvents(event(delta(CONTENT, REPLY_TEXT), "length"), DONE);

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertTrue(reply.isSuccess());
        assertEquals(REPLY_TEXT, reply.text);
    }

    @Test
    public void streamWithOnlyThinkingIsEmptyReply() {
        // given
        this.server.respondWithEvents(event(delta("reasoning", "Just thinking")), DONE);

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertEquals(ChatFailure.EMPTY_REPLY, reply.failure);
        assertEquals("Just thinking", reply.thinking);
        assertNull(reply.text);
    }

    @Test
    public void invalidStreamChunkIsMalformedReply() {
        // given
        this.server.respondWithEvents(event(delta(CONTENT, "Some")), "data: {not json\n\n");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertEquals(ChatFailure.MALFORMED_REPLY, reply.failure);
        assertEquals("Some", reply.partialText);
    }

    @Test
    public void completeSendsNoStreamFlagAndReportsNoDeltas() throws JSONException {
        // given
        this.server.respondWithEvents(event(delta(CONTENT, REPLY_TEXT)), DONE);

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(REPLY_TEXT, reply.text);
        assertFalse(new JSONObject(this.server.requestBody()).getBoolean("stream"));
        assertEquals("application/json", this.server.header("Accept"));
    }

    @Test
    public void modelListKeepsTheProviderOrderWithoutDuplicates() {
        // given
        this.server.respondWith(200, "{\"object\":\"list\",\"data\":[{\"id\":\"zeta\"},{\"id\":\"Alpha\"},"
                + "{\"id\":\"beta\"},{\"id\":\"alpha\"},{\"id\":\"beta\"},{\"id\":\" \"},{\"object\":\"model\"}]}");

        // when
        ModelList models = client(this.server.baseUrl(), "", API_KEY).listModels();

        // then
        assertTrue(models.isSuccess());
        assertEquals(Arrays.asList("zeta", "Alpha", "beta", "alpha"), models.ids);
        assertEquals("GET /v1/models HTTP/1.1", this.server.requestLine());
        assertEquals("Bearer " + API_KEY, this.server.header("Authorization"));
    }

    @Test
    public void modelListAcceptsATopLevelArray() {
        // given
        this.server.respondWith(200, "[{\"id\":\"model-b\"},\"model-a\"]");

        // when
        ModelList models = client(this.server.baseUrl(), MODEL, API_KEY).listModels();

        // then
        assertEquals(Arrays.asList("model-b", "model-a"), models.ids);
    }

    @Test
    public void modelListAcceptsOllamaModelNames() {
        // given
        this.server.respondWith(200, "{\"models\":[{\"name\":\"qwen3:8b\"},{\"id\":\"llama3.2\"}]}");

        // when
        ModelList models = client(this.server.baseUrl(), MODEL, "").listModels();

        // then
        assertEquals(Arrays.asList("qwen3:8b", "llama3.2"), models.ids);
        assertEquals("", models.displayName("qwen3:8b"));
        assertNull(this.server.header("Authorization"));
    }

    @Test
    public void openRouterModelListCarriesNamesAndTags() {
        // given
        this.server.respondWith(200,
                "{\"data\":[{\"id\":\"vendor/model:free\",\"name\":\"Vendor Model (free)\","
                        + "\"pricing\":{\"prompt\":\"0\",\"completion\":\"0\"},"
                        + "\"supported_parameters\":[\"tools\",\"reasoning\"]},"
                        + "{\"id\":\"vendor/paid\",\"name\":\"vendor/paid\",\"pricing\":{\"prompt\":\"0.000001\","
                        + "\"completion\":\"0\"}},{\"id\":\"plain\"}]}");

        // when
        ModelList models = client(this.server.baseUrl(), MODEL, API_KEY).listModels();

        // then
        assertEquals(Arrays.asList("vendor/model:free", "vendor/paid", "plain"), models.ids);
        assertEquals("Vendor Model (free)", models.displayName("vendor/model:free"));
        assertEquals("", models.displayName("vendor/paid"));
        assertTrue(models.isFree("vendor/model:free"));
        assertFalse(models.isFree("vendor/paid"));
        assertTrue(models.supportsThinking("vendor/model:free"));
        assertFalse(models.supportsThinking("plain"));
    }

    @Test
    public void modelListKeepsOnlyModelsThatAnswerInText() throws JSONException {
        // given
        String json = "{\"data\":[" + "{\"id\":\"vendor/chat\",\"architecture\":{\"output_modalities\":[\"text\"]}},"
                + "{\"id\":\"vendor/image\",\"architecture\":{\"output_modalities\":[\"image\",\"text\"]},"
                + "\"supported_parameters\":[\"reasoning\"]},"
                + "{\"id\":\"vendor/old-image\",\"architecture\":{\"modality\":\"text->image\"}},"
                + "{\"id\":\"vendor/old-chat\",\"architecture\":{\"modality\":\"text+image->text\"}},"
                + "{\"id\":\"vendor/unknown\"}]}";

        // when
        ModelList models = ChatFixtures.parsedModels(json);

        // then
        assertEquals(Arrays.asList("vendor/chat", "vendor/old-chat", "vendor/unknown"), models.ids);
        assertFalse(models.supportsThinking("vendor/image"));
    }

    @Test
    public void modelListKeepsOnlyChatCompletionsWhenEntriesNameTheirEndpoint() throws JSONException {
        // given
        String json = "{\"data\":[" + "{\"id\":\"vendor/chat\",\"type\":\"openai/chat-completions\"},"
                + "{\"id\":\"vendor/image\",\"type\":\"openai/image-generations\"},"
                + "{\"id\":\"vendor/video\",\"type\":\"internal/video-generations/submit\"},"
                + "{\"id\":\"vendor/messages\",\"type\":\"anthropic/messages\"},"
                + "{\"id\":\"vendor/plain\",\"type\":\"chat\"}," + "{\"id\":\"vendor/untyped\"}]}";

        // when
        ModelList models = ChatFixtures.parsedModels(json);

        // then
        assertEquals(Arrays.asList("vendor/chat", "vendor/plain", "vendor/untyped"), models.ids);
    }

    @Test
    public void modelListDropsEntriesTypedAsAnotherKindOfModel() throws JSONException {
        // given
        String json = "{\"data\":[" + "{\"id\":\"glm-5.3-flash\",\"type\":\"text\"},"
                + "{\"id\":\"an-image-model\",\"type\":\"image\"}," + "{\"id\":\"a-video-model\",\"type\":\"video\"},"
                + "{\"id\":\"an-audio-model\",\"type\":\"audio\"},"
                + "{\"id\":\"an-embedding-model\",\"type\":\"embeddings\"}]}";

        // when
        ModelList models = ChatFixtures.parsedModels(json);

        // then
        assertEquals(Arrays.asList("glm-5.3-flash"), models.ids);
    }

    @Test
    public void emptyModelListIsASuccess() {
        // given
        this.server.respondWith(200, "{\"data\":[]}");

        // when
        ModelList models = client(this.server.baseUrl(), MODEL, API_KEY).listModels();

        // then
        assertTrue(models.isSuccess());
        assertTrue(models.ids.isEmpty());
    }

    @Test
    public void modelListIsCapped() throws JSONException {
        // given
        JSONArray data = new JSONArray();
        for (int index = 0; index < ModelList.MAX_MODELS + 20; index++) {
            data.put(new JSONObject().put("id", String.format(Locale.ROOT, "model-%04d", index)));
        }
        this.server.respondWith(200, new JSONObject().put("data", data).toString());

        // when
        ModelList models = client(this.server.baseUrl(), MODEL, API_KEY).listModels();

        // then
        assertEquals(ModelList.MAX_MODELS, models.ids.size());
        assertEquals("model-0000", models.ids.get(0));
    }

    @Test
    public void modelListOfExactlyTheCapIsComplete() throws JSONException {
        // given
        JSONArray data = new JSONArray();
        for (int index = 0; index < ModelList.MAX_MODELS; index++) {
            data.put(new JSONObject().put("id", String.format(Locale.ROOT, "model-%04d", index)));
        }
        this.server.respondWith(200, new JSONObject().put("data", data).toString());

        // when
        ModelList models = client(this.server.baseUrl(), MODEL, API_KEY).listModels();

        // then
        assertEquals(ModelList.MAX_MODELS, models.ids.size());
        assertTrue(models.isComplete());
    }

    @Test
    public void modelListOverTheCapIsIncomplete() throws JSONException {
        // given
        JSONArray data = new JSONArray();
        for (int index = 0; index <= ModelList.MAX_MODELS; index++) {
            data.put(new JSONObject().put("id", String.format(Locale.ROOT, "model-%04d", index)));
        }
        this.server.respondWith(200, new JSONObject().put("data", data).toString());

        // when
        ModelList models = client(this.server.baseUrl(), MODEL, API_KEY).listModels();

        // then
        assertFalse(models.isComplete());
    }

    @Test
    public void streamedAnswerIsKeptInTheRequestLog() {
        // given
        this.server.respondWithEvents(event(delta(CONTENT, "The ")), event(delta(CONTENT, "summary."), "stop"), DONE);
        RequestLog log = ChatFixtures.requestLog();
        log.clear();
        ChatRequest request = new ChatRequest(new Handler(Looper.getMainLooper()), null, log, RequestKind.SUMMARY);

        // when
        request.stream(client(this.server.baseUrl(), MODEL, API_KEY), MESSAGES);

        // then
        String details = log.entries().get(0).details();
        assertTrue(details, details.contains("HTTP 200"));
        assertTrue(details, details.contains("The summary."));
        log.clear();
    }

    @Test
    public void modelListUsesTheBaseOfACompletionsUrl() {
        // given
        this.server.respondWith(200, "{\"data\":[]}");

        // when
        client(this.server.baseUrl() + "/chat/completions?tenant=a", MODEL, API_KEY).listModels();

        // then
        assertEquals("GET /v1/models?tenant=a HTTP/1.1", this.server.requestLine());
    }

    @Test
    public void unauthorizedModelListIsMappedLikeChat() {
        // given
        this.server.respondWith(401, "{\"error\":{\"message\":\"Bad key " + API_KEY + "\"}}");

        // when
        ModelList models = client(this.server.baseUrl(), MODEL, API_KEY).listModels();

        // then
        assertFalse(models.isSuccess());
        assertEquals(ChatFailure.UNAUTHORIZED, models.failure.failure);
        assertEquals("Bad key " + ChatClient.REDACTED_KEY, models.failure.providerMessage);
        assertTrue(models.ids.isEmpty());
    }

    @Test
    public void malformedModelListIsMalformedReply() {
        // given
        this.server.respondWith(200, "{\"object\":\"list\"}");

        // when
        ModelList models = client(this.server.baseUrl(), MODEL, API_KEY).listModels();

        // then
        assertEquals(ChatFailure.MALFORMED_REPLY, models.failure.failure);
    }

    @Test
    public void modelListOnAClosedPortIsUnreachable() throws IOException {
        // given
        int closedPort;
        try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            closedPort = socket.getLocalPort();
        }

        // when
        ModelList models = client("http://127.0.0.1:" + closedPort + "/v1", MODEL, API_KEY).listModels();

        // then
        assertEquals(ChatFailure.UNREACHABLE, models.failure.failure);
    }

    @Test
    public void modelListOverCleartextToAPublicAddressSendsNothing() {
        // when
        ModelList models = client(PUBLIC_HTTP_URL, MODEL, API_KEY).listModels();

        // then
        assertEquals(ChatFailure.CLEARTEXT_NOT_ALLOWED, models.failure.failure);
        assertEquals(0, this.server.requestCount());
    }

    @Test
    public void modelListWithoutBaseUrlIsNotConfigured() {
        // when
        ModelList models = client(" ", MODEL, API_KEY).listModels();

        // then
        assertEquals(ChatFailure.NOT_CONFIGURED, models.failure.failure);
    }

    @Test
    public void cancelDuringModelListEndsItAsCancelled() throws InterruptedException {
        // given
        this.server.holdResponses();
        ChatClient client = client(this.server.baseUrl(), MODEL, API_KEY);
        AtomicReference<ModelList> result = new AtomicReference<>();
        Thread worker = new Thread(() -> result.set(client.listModels()));
        worker.start();
        assertTrue(this.server.awaitFirstRequest());

        // when
        client.cancel();
        worker.join(JOIN_TIMEOUT_MS);

        // then
        assertFalse(worker.isAlive());
        assertEquals(ChatFailure.CANCELLED, result.get().failure.failure);
    }

    @Test
    public void streamEndingWithoutDoneOrFinishReasonIsABrokenStream() {
        // given
        this.server.respondWithEvents(event(delta("reasoning_content", "Thinking.")),
                event(delta(CONTENT, "Partial answer")));

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertEquals(ChatFailure.UNREACHABLE, reply.failure);
        assertEquals("Partial answer", reply.partialText);
        assertEquals("Thinking.", reply.thinking);
        assertNull(reply.text);
    }

    @Test
    public void multiLineEventDataIsJoinedWithLineFeeds() {
        // given
        this.server.respondWithEvents(
                "data: {\"choices\":\ndata: [{\"delta\":{\"content\":\"" + REPLY_TEXT + "\"}}]}\n\n", DONE);

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertTrue(reply.isSuccess());
        assertEquals(REPLY_TEXT, reply.text);
    }

    @Test
    public void carriageReturnAloneEndsEventLines() {
        // given
        this.server.respondWithEvents("data: " + delta(CONTENT, "The ") + "\r\r",
                ": comment\rdata: {\"choices\":\rdata: [{\"delta\":{\"content\":\"summary.\"}}]}\r\r",
                "data: [DONE]\r\r");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertTrue(reply.isSuccess());
        assertEquals(REPLY_TEXT, reply.text);
    }

    @Test
    public void lineEndingSplitAcrossReadsIsOneLineBreak() {
        // given
        this.server.respondWithEvents("data: {\"choices\":\r",
                "\ndata: [{\"delta\":{\"content\":\"" + REPLY_TEXT + "\"}}]}\r", "\n\r", "\n", DONE);
        this.server.delayEventsBy(SPLIT_DELAY_MS);

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertTrue(reply.isSuccess());
        assertEquals(REPLY_TEXT, reply.text);
    }

    @Test
    public void oneJsonPerDataLineWithoutBlankLinesIsStreamed() {
        // given
        this.server.respondWithEvents("data: " + delta(CONTENT, "The ") + "\n", "data: " + delta(CONTENT, "sum") + "\n",
                "data: " + delta(CONTENT, "mary.", "stop") + "\n");
        RecordingProgress progress = new RecordingProgress();

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, progress);

        // then
        assertTrue(reply.isSuccess());
        assertEquals(REPLY_TEXT, reply.text);
        assertEquals(Arrays.asList("The ", "sum", "mary."), progress.answerDeltas());
    }

    @Test
    public void oversizedMultiLineEventIsTooLarge() {
        // given
        String half = repeat('x', ChatClient.MAX_EVENT_DATA_CHARS / 2);
        this.server.respondWithEvents(event(delta(CONTENT, "Start")),
                "data: {\"" + half + "\ndata: " + half + "\ndata: \"}\n\n", DONE);

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertEquals(ChatFailure.TOO_LARGE, reply.failure);
        assertEquals("Start", reply.partialText);
    }

    @Test
    public void rejectionWithoutAKeyAsksForOne() {
        // when
        this.server.respondWith(401, UNAUTHORIZED_BODY);
        ChatReply unauthorized = client(this.server.baseUrl(), MODEL, "").complete(MESSAGES);
        this.server.respondWith(403, UNAUTHORIZED_BODY);
        ChatReply forbidden = client(this.server.baseUrl(), MODEL, "").complete(MESSAGES);
        ModelList models = client(this.server.baseUrl(), MODEL, "").listModels();

        // then
        assertEquals(ChatFailure.KEY_REQUIRED, unauthorized.failure);
        assertEquals(401, unauthorized.httpStatus);
        assertEquals(ChatFailure.KEY_REQUIRED, forbidden.failure);
        assertEquals(ChatFailure.KEY_REQUIRED, models.failure.failure);
    }

    @Test
    public void reasonPhraseIsRecordedWithoutTheKey() {
        // given
        this.server.respondWithReason(401, "Bad key " + API_KEY, UNAUTHORIZED_BODY);
        ChatClient client = client(this.server.baseUrl(), MODEL, API_KEY);
        Exchange exchange = new Exchange();
        client.recordExchange(exchange);

        // when
        client.complete(MESSAGES);

        // then
        assertEquals("Bad key " + ChatClient.REDACTED_KEY, exchange.statusMessage);
    }

    @Test
    public void providerMessageCutKeepsSurrogatePairsWhole() {
        // given
        String message = repeat('a', 299) + "\uD83D\uDE00 tail";
        this.server.respondWith(500, "{\"error\":{\"message\":\"" + message + "\"}}");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(repeat('a', 299), reply.providerMessage);
    }

    @Test
    public void plainHttpBypassesTheSystemProxy() throws IOException {
        // given
        ProxySelector original = ProxySelector.getDefault();
        try (LocalChatServer proxy = new LocalChatServer()) {
            proxy.respondWith(200, completion("Proxied."));
            InetSocketAddress proxyAddress = new InetSocketAddress(InetAddress.getLoopbackAddress(), proxy.port());
            ProxySelector.setDefault(new ProxySelector() {
                @Override
                public List<Proxy> select(URI uri) {
                    return Collections.singletonList(new Proxy(Proxy.Type.HTTP, proxyAddress));
                }

                @Override
                public void connectFailed(URI uri, SocketAddress address, IOException ex) {
                }
            });

            // when
            ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);
            client(this.server.baseUrl(), MODEL, API_KEY).listModels();

            // then
            assertEquals(REPLY_TEXT, reply.text);
            assertEquals(2, this.server.requestCount());
            assertEquals(0, proxy.requestCount());
        } finally {
            ProxySelector.setDefault(original);
        }
    }

    @Test
    public void overDeepSuccessBodyIsMalformedAndKeepsTheStatus() {
        // given
        this.server.respondWith(200, withDeepField(completion(REPLY_TEXT)));

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.MALFORMED_REPLY, reply.failure);
        assertEquals(200, reply.httpStatus);
    }

    @Test
    public void overDeepStreamChunkIsMalformed() {
        // given
        this.server.respondWithEvents(event(withDeepField(delta(CONTENT, REPLY_TEXT, "stop"))), DONE);

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertEquals(ChatFailure.MALFORMED_REPLY, reply.failure);
    }

    @Test
    public void overDeepModelListIsMalformed() {
        // given
        this.server.respondWith(200, withDeepField("{\"object\":\"list\",\"data\":[{\"id\":\"" + MODEL + "\"}]}"));

        // when
        ModelList models = client(this.server.baseUrl(), MODEL, API_KEY).listModels();

        // then
        assertEquals(ChatFailure.MALFORMED_REPLY, models.failure.failure);
    }

    @Test
    public void overDeepErrorBodyKeepsTheStatusAndIsRecordedAsSent() {
        // given
        String body = withDeepField("{\"error\":{\"message\":\"Deep failure\"}}");
        this.server.respondWith(500, body);
        ChatClient client = client(this.server.baseUrl(), MODEL, API_KEY);
        Exchange exchange = new Exchange();
        client.recordExchange(exchange);

        // when
        ChatReply reply = client.complete(MESSAGES);

        // then
        assertEquals(ChatFailure.PROVIDER_ERROR, reply.failure);
        assertEquals(500, reply.httpStatus);
        assertEquals("", reply.providerMessage);
        assertEquals(body, exchange.responseBody);
    }

    @Test
    public void nestingHiddenBehindAndroidCommentSyntaxIsMalformed() {
        // given
        String body = completion(REPLY_TEXT);
        this.server.respondWith(200, body.substring(0, body.length() - 1) + ",\"x\":[/*\"*/" + nested() + "]}");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertEquals(ChatFailure.MALFORMED_REPLY, reply.failure);
    }

    @Test
    public void bracketsInsideStringsAreNotNesting() {
        // given
        String content = repeat('[', OVER_DEEP_NESTING) + " \\\"quoted\\\" " + repeat('{', OVER_DEEP_NESTING);
        this.server.respondWith(200, "{\"choices\":[{\"message\":{\"content\":\"" + content + "\"}}]}");

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).complete(MESSAGES);

        // then
        assertTrue(reply.isSuccess());
        assertTrue(reply.text.startsWith(repeat('[', OVER_DEEP_NESTING) + " \"quoted\""));
    }

    @Test
    public void refusedFirstAddressFallsBackToTheNextValidatedAddress() throws UnknownHostException {
        // given
        ChatClient client = clientResolvingTo(InetAddress.getByName(REFUSING_LOOPBACK),
                InetAddress.getLoopbackAddress());

        // when
        ChatReply reply = client.complete(MESSAGES);

        // then
        assertEquals(REPLY_TEXT, reply.text);
        assertEquals(1, this.server.requestCount());
    }

    @Test
    public void modelListFallsBackToTheNextValidatedAddress() throws UnknownHostException {
        // given
        this.server.respondWith(200, "{\"object\":\"list\",\"data\":[{\"id\":\"" + MODEL + "\"}]}");
        ChatClient client = clientResolvingTo(InetAddress.getByName(REFUSING_LOOPBACK),
                InetAddress.getLoopbackAddress());

        // when
        ModelList models = client.listModels();

        // then
        assertTrue(models.isSuccess());
        assertEquals(1, this.server.requestCount());
    }

    @Test
    public void writtenRequestIsNeverResentToAnotherAddress() throws IOException, InterruptedException {
        // given
        InetAddress first = InetAddress.getByName(REFUSING_LOOPBACK);
        try (ServerSocket dropper = new ServerSocket(this.server.port(), 50, first)) {
            AtomicInteger requests = new AtomicInteger();
            Thread dropping = new Thread(() -> dropEveryRequest(dropper, requests));
            dropping.start();
            ChatClient client = clientResolvingTo(first, InetAddress.getLoopbackAddress());

            // when
            ChatReply reply = client.complete(MESSAGES);

            // then
            assertEquals(ChatFailure.UNREACHABLE, reply.failure);
            assertEquals(1, requests.get());
            assertEquals(0, this.server.requestCount());
        }
    }

    @Test
    public void cancelOnTheDeltaThatFillsTheAnswerIsCancelled() {
        // given
        this.server.respondWithEvents(event(delta(CONTENT, repeat('b', ChatClient.MAX_ANSWER_CHARS + 10))));
        this.server.holdAfterEvents();
        AtomicReference<ChatClient> client = new AtomicReference<>();
        client.set(new ChatClient(ProviderFixtures.config(this.server.baseUrl(), MODEL, API_KEY, KeyState.SAVED),
                CANCEL_TIMEOUT_MS, CANCEL_TIMEOUT_MS, new QueuedBackgroundExecutor()));
        ChatProgressListener cancelOnAnswer = new ChatProgressListener() {
            @Override
            public void onThinking(String delta) {
            }

            @Override
            public void onAnswer(String delta) {
                client.get().cancel();
            }
        };

        // when
        ChatReply reply = client.get().stream(MESSAGES, cancelOnAnswer);

        // then
        assertEquals(ChatFailure.CANCELLED, reply.failure);
        assertEquals(ChatClient.MAX_ANSWER_CHARS, reply.partialText.length());
    }

    @Test
    public void echoedQueryValuesNeverReachTheRequestLog() {
        // given
        this.server.respondWithReason(400, "Bad token " + QUERY_SECRET,
                "Unknown request /v1/chat/completions?token=" + QUERY_SECRET + "&api-version=1");
        String baseUrl = this.server.baseUrl() + "?token=" + QUERY_SECRET + "&api-version=1";
        RequestLog log = ChatFixtures.requestLog();
        log.clear();
        ChatRequest request = new ChatRequest(new Handler(Looper.getMainLooper()), null, log, RequestKind.SUMMARY);

        // when
        request.complete(client(baseUrl, MODEL, API_KEY), MESSAGES);

        // then
        String details = log.entries().get(0).details();
        assertFalse(details, details.contains(QUERY_SECRET));
        assertTrue(details, details.contains("Bad token <redacted>"));
        assertTrue(details, details.contains("api-version=1"));
        log.clear();
    }

    @Test
    public void echoedQueryValuesInAJsonErrorNeverReachTheRequestLog() {
        // given
        this.server.respondWith(401,
                "{\"error\":{\"message\":\"Bad token in https:\\/\\/host\\/v1?token=" + QUERY_SECRET + "\"}}");
        String baseUrl = this.server.baseUrl() + "?token=" + QUERY_SECRET;
        RequestLog log = ChatFixtures.requestLog();
        log.clear();
        ChatRequest request = new ChatRequest(new Handler(Looper.getMainLooper()), null, log, RequestKind.SUMMARY);

        // when
        request.complete(androidClient(baseUrl), MESSAGES);

        // then
        String details = log.entries().get(0).details();
        assertFalse(details, details.contains(QUERY_SECRET));
        assertTrue(details, details.contains("Bad token in https://host/v1?token=<redacted>"));
        log.clear();
    }

    @Test
    public void doneWithinTheByteCapCompletesDespiteSurplusInTheSameRead() {
        // given
        String start = event(delta(CONTENT, REPLY_TEXT));
        String filler = commentLines(
                ChatClient.MAX_STREAM_BODY_BYTES - STREAM_BUDGET_LEFT_AFTER_FILLER - start.length());
        String finalChunk = "data: [DONE]\n\n: " + repeat('s', 100) + "\n";
        this.server.respondWithEvents(start, filler, finalChunk);
        this.server.delayEventsBy(FINAL_CHUNK_PAUSE_MS);

        // when
        ChatReply reply = client(this.server.baseUrl(), MODEL, API_KEY).stream(MESSAGES, new RecordingProgress());

        // then
        assertNull(reply.failure);
        assertEquals(REPLY_TEXT, reply.text);
    }

    private ChatClient clientResolvingTo(InetAddress... addresses) {
        String baseUrl = "http://" + UNRESOLVABLE_HOST + ":" + this.server.port() + "/v1";
        return new ChatClient(ProviderFixtures.config(baseUrl, MODEL, API_KEY, KeyState.SAVED), CANCEL_TIMEOUT_MS,
                CANCEL_TIMEOUT_MS, new QueuedBackgroundExecutor(), (host) -> addresses);
    }

    private static URLConnection openWithAndroidHttp(URL target) throws IOException {
        try {
            URLStreamHandler android = (URLStreamHandler) Class.forName(ANDROID_HTTP_HANDLER)
                .getDeclaredConstructor()
                .newInstance();
            return new URL(null, target.toString(), android).openConnection(Proxy.NO_PROXY);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static void dropEveryRequest(ServerSocket dropper, AtomicInteger requests) {
        while (!dropper.isClosed()) {
            try (Socket connection = dropper.accept()) {
                InputStream input = connection.getInputStream();
                StringBuilder headers = new StringBuilder();
                while (!headers.toString().endsWith("\r\n\r\n")) {
                    int next = input.read();
                    if (next < 0) {
                        break;
                    }
                    headers.append((char) next);
                }
                Matcher length = CONTENT_LENGTH.matcher(headers);
                int remaining = length.find() ? Integer.parseInt(length.group(1)) : 0;
                while (remaining > 0 && input.read() >= 0) {
                    remaining--;
                }
                requests.incrementAndGet();
            } catch (IOException ex) {
                return;
            }
        }
    }

    private static String commentLines(int bytes) {
        StringBuilder lines = new StringBuilder(bytes);
        int remaining = bytes;
        while (remaining > 0) {
            int length = Math.min(remaining, FILLER_LINE_BYTES);
            if (remaining - length == 1) {
                length--;
            }
            lines.append(':').append(repeat('x', length - 2)).append('\n');
            remaining -= length;
        }
        return lines.toString();
    }

    private static String nested() {
        return repeat('[', OVER_DEEP_NESTING) + repeat(']', OVER_DEEP_NESTING);
    }

    private static String withDeepField(String json) {
        return json.substring(0, json.length() - 1) + ",\"deep\":" + nested() + "}";
    }

    private ChatClient clientFor(String host, String sessionId) {
        String baseUrl = "http://" + host + ":" + this.server.port() + "/v1";
        return new ChatClient(ProviderFixtures.config(baseUrl, MODEL, API_KEY, KeyState.SAVED).withSession(sessionId),
                CANCEL_TIMEOUT_MS, CANCEL_TIMEOUT_MS, new QueuedBackgroundExecutor(),
                (lookup) -> new InetAddress[] { InetAddress.getLoopbackAddress() });
    }

    private static ChatClient androidClient(String baseUrl) {
        return new ChatClient(ProviderFixtures.config(baseUrl, MODEL, API_KEY, KeyState.SAVED), CANCEL_TIMEOUT_MS,
                CANCEL_TIMEOUT_MS, new QueuedBackgroundExecutor(), InetAddress::getAllByName,
                ChatClientTest::openWithAndroidHttp);
    }

    private static ChatClient client(String baseUrl, String model, String apiKey) {
        KeyState state = apiKey.isEmpty() ? KeyState.NONE : KeyState.SAVED;
        return new ChatClient(ProviderFixtures.config(baseUrl, model, apiKey, state));
    }

    private static String repeat(char character, int count) {
        char[] characters = new char[count];
        Arrays.fill(characters, character);
        return new String(characters);
    }

    private static String event(String json) {
        return "data: " + json + "\n\n";
    }

    private static String delta(String field, String value) {
        return delta(field, value, null);
    }

    private static String event(String json, String finishReason) {
        return event(withFinishReason(json, finishReason));
    }

    private static String delta(String field, String value, String finishReason) {
        try {
            JSONObject choice = new JSONObject().put("index", 0)
                .put("delta", new JSONObject().put(field, value))
                .put("finish_reason", (finishReason != null) ? finishReason : JSONObject.NULL);
            return new JSONObject().put("object", "chat.completion.chunk")
                .put("choices", new JSONArray().put(choice))
                .toString();
        } catch (JSONException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static String withFinishReason(String chunk, String finishReason) {
        try {
            JSONObject root = new JSONObject(chunk);
            root.getJSONArray("choices").getJSONObject(0).put("finish_reason", finishReason);
            return root.toString();
        } catch (JSONException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static String completion(String content) {
        try {
            JSONObject message = new JSONObject().put("role", "assistant").put("content", content);
            return new JSONObject().put("choices", new JSONArray().put(new JSONObject().put("message", message)))
                .toString();
        } catch (JSONException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static final class RecordingProgress implements ChatProgressListener {

        private final StringBuffer thinking = new StringBuffer();

        private final List<String> answerDeltas = new CopyOnWriteArrayList<>();

        private final CountDownLatch firstAnswer = new CountDownLatch(1);

        @Override
        public void onThinking(String delta) {
            this.thinking.append(delta);
        }

        @Override
        public void onAnswer(String delta) {
            this.answerDeltas.add(delta);
            this.firstAnswer.countDown();
        }

        String thinking() {
            return this.thinking.toString();
        }

        String answer() {
            StringBuilder answer = new StringBuilder();
            for (String delta : this.answerDeltas) {
                answer.append(delta);
            }
            return answer.toString();
        }

        List<String> answerDeltas() {
            return new ArrayList<>(this.answerDeltas);
        }

        boolean awaitAnswer() throws InterruptedException {
            return this.firstAnswer.await(JOIN_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        }

    }

}
