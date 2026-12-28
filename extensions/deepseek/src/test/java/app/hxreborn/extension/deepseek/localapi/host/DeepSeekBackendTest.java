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
package app.hxreborn.extension.deepseek.localapi.host;

import java.io.IOException;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import android.content.Context;
import android.content.SharedPreferences;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.localapi.chat.ChatCall;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatMessage;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRequest;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRole;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;
import app.hxreborn.extension.deepseek.localapi.chat.ReasoningChoice;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class DeepSeekBackendTest {

    private static final String MODEL = "deepseek-default";

    private static final long LONG_MS = 20_000L;

    private static final long SHORT_MS = 150L;

    private static final String CREATE = DeepSeekApi.CREATE_PATH;

    private static final String COMPLETION = DeepSeekApi.COMPLETION_PATH;

    private static final String STOP = DeepSeekApi.STOP_PATH;

    private static final String DELETE = DeepSeekApi.DELETE_PATH;

    private static final String PROOF_REFUSED = "{\"code\":40301,\"msg\":\"private\",\"data\":null}";

    private final SharedPreferences preferences = RuntimeEnvironment.getApplication()
        .getSharedPreferences("sessions", Context.MODE_PRIVATE);

    private final RecordingLog log = new RecordingLog();

    private final FakeHost host = new FakeHost();

    private final OwnedSessions sessions = new OwnedSessions(this.preferences, new HiddenSessions(() -> 0L));

    private final AwaitedSink sink = new AwaitedSink(this.host.calls);

    @After
    public void clearSessions() {
        this.preferences.edit().clear().commit();
    }

    @Test
    public void plainReplyIsStreamedAndItsChatDeleted() throws InterruptedException {
        answerWith(CapturedStreams.PLAIN);

        send(MODEL);

        RecordingSink reply = this.sink.awaitEnd();
        reply.assertDeltas("text:p", "text:ong");
        reply.assertFinished(FinishReason.STOP);
        Assert.assertEquals(69, reply.finish.usage.totalTokens);
        assertCalls(CREATE, "deviceId", "proofOfWork", COMPLETION, DELETE, AwaitedSink.TERMINAL);
        Assert.assertFalse(this.sessions.hasLeftovers());
        Assert.assertEquals(List.of("Local API request finished"), this.log.messages);
        Assert.assertEquals(Collections.emptyList(), this.log.warnings);
    }

    @Test
    public void completionCarriesChatPromptAndDevice() throws InterruptedException {
        answerWith(CapturedStreams.PLAIN);

        send(MODEL);

        this.sink.awaitEnd();
        String body = this.host.bodySentTo(COMPLETION);
        Assert.assertTrue(body.contains("\"chat_session_id\":\"session-1\""));
        Assert.assertTrue(body.contains("\"prompt\":\"Hello\""));
        Assert.assertTrue(body.contains("\"shumei_device_id\":\"device-1\""));
    }

    @Test
    public void thinkingReplySendsReasoning() throws InterruptedException {
        answerWith(CapturedStreams.THINKING);

        send(MODEL);

        RecordingSink reply = this.sink.awaitEnd();
        Assert.assertEquals("reasoning:We", reply.deltas.get(0));
        reply.assertFinished(FinishReason.STOP);
    }

    @Test
    public void readingStopsAtFinalStatus() throws InterruptedException {
        this.host.answer(COMPLETION, () -> FakeResponse.stream(new HangingStream(CapturedStreams.PLAIN)));

        send(MODEL);

        this.sink.awaitEnd().assertFinished(FinishReason.STOP);
    }

    @Test
    public void chatIsStoredBeforeCompletionIsSent() throws InterruptedException {
        String[] stored = new String[1];
        this.host.answer(COMPLETION, () -> {
            stored[0] = this.preferences.getString(PatchSettings.LOCAL_API_OWNED_SESSIONS, "");
            return FakeResponse.stream(CapturedStreams.PLAIN);
        });

        send(MODEL);

        this.sink.awaitEnd();
        Assert.assertEquals("account-1/session-1\n", stored[0]);
    }

    @Test
    public void signedOutAppFailsWithoutRequest() throws InterruptedException {
        this.host.signedIn = false;

        send(MODEL);

        this.sink.awaitEnd().assertFailed(FailureKind.SIGNED_OUT);
        assertCalls(AwaitedSink.TERMINAL);
    }

    @Test
    public void signedOutAppHasNoModels() {
        this.host.signedIn = false;

        ChatFailure failure = Assert.assertThrows(ChatFailure.class, () -> backend(LONG_MS, LONG_MS).models());

        Assert.assertEquals(FailureKind.SIGNED_OUT, failure.kind);
    }

    @Test
    public void unconnectedHostIsUnavailable() throws InterruptedException {
        this.host.connected = false;

        send(MODEL);

        this.sink.awaitEnd().assertFailed(FailureKind.UNAVAILABLE);
        ChatFailure failure = Assert.assertThrows(ChatFailure.class, () -> backend(LONG_MS, LONG_MS).models());
        Assert.assertEquals(FailureKind.UNAVAILABLE, failure.kind);
    }

    @Test
    public void undeclaredLookupFailureIsUnavailable() throws InterruptedException {
        this.host.lookupFailure = new Exception("private");

        send(MODEL);

        this.sink.awaitEnd().assertFailed(FailureKind.UNAVAILABLE);
        ChatFailure failure = Assert.assertThrows(ChatFailure.class, () -> backend(LONG_MS, LONG_MS).models());
        Assert.assertEquals(FailureKind.UNAVAILABLE, failure.kind);
    }

    @Test
    public void networkBlockedAfterTheChatOpenedStopsBeforeTheProofOfWork() throws InterruptedException {
        this.host.answer(CREATE, () -> {
            this.host.mayUseNetwork = false;
            return FakeResponse.json(FakeHost.CREATED);
        });

        send(MODEL);

        this.sink.awaitEnd().assertFailed(FailureKind.UNAVAILABLE);
        assertCalls(CREATE, "deviceId", AwaitedSink.TERMINAL);
        Assert.assertTrue(this.sessions.hasLeftovers());
    }

    @Test
    public void networkBlockedAfterTheProofOfWorkStopsBeforeTheCompletion() throws InterruptedException {
        this.host.blockedAfterProofOfWork = true;

        send(MODEL);

        this.sink.awaitEnd().assertFailed(FailureKind.UNAVAILABLE);
        assertCalls(CREATE, "deviceId", "proofOfWork", AwaitedSink.TERMINAL);
        Assert.assertTrue(this.sessions.hasLeftovers());
    }

    @Test
    public void blockedBackgroundNetworkIsUnavailable() throws InterruptedException {
        this.host.mayUseNetwork = false;

        send(MODEL);

        RecordingSink reply = this.sink.awaitEnd();
        reply.assertFailed(FailureKind.UNAVAILABLE);
        Assert.assertEquals("Local API is paused by Android. Open DeepSeek on this phone to start it again.",
                reply.failure.getMessage());
        assertCalls(AwaitedSink.TERMINAL);
    }

    @Test
    public void unknownModelFailsWithoutRequest() throws InterruptedException {
        send("gpt-5");

        this.sink.awaitEnd().assertFailed(FailureKind.UNKNOWN_MODEL);
        assertCalls(AwaitedSink.TERMINAL);
    }

    @Test
    public void promptOverModelLimitIsInvalid() throws InterruptedException {
        this.host.modelSettings = "[{\"model_type\":\"default\",\"is_default\":true,\"enabled\":true,"
                + "\"switchable\":true,\"input_character_limit\":4}]";

        send(MODEL);

        RecordingSink reply = this.sink.awaitEnd();
        reply.assertFailed(FailureKind.INVALID_REQUEST);
        Assert.assertEquals("The messages have 5 characters together, and this model accepts 4",
                reply.failure.getMessage());
        assertCalls(AwaitedSink.TERMINAL);
    }

    @Test
    public void missingProofOfWorkFailsAndDeletesChat() throws InterruptedException {
        this.host.proofOfWork = null;

        send(MODEL);

        this.sink.awaitEnd().assertFailed(FailureKind.UPSTREAM_ERROR);
        assertCalls(CREATE, "deviceId", "proofOfWork", DELETE, AwaitedSink.TERMINAL);
    }

    @Test
    public void refusedProofOfWorkIsReplacedOnce() throws InterruptedException {
        this.host.answer(COMPLETION, () -> FakeResponse.json(PROOF_REFUSED),
                () -> FakeResponse.stream(CapturedStreams.PLAIN));

        send(MODEL);

        this.sink.awaitEnd().assertFinished(FinishReason.STOP);
        assertCalls(CREATE, "deviceId", "proofOfWork", COMPLETION, "proofOfWork", COMPLETION, DELETE,
                AwaitedSink.TERMINAL);
    }

    @Test
    public void secondRefusalOfProofOfWorkFails() throws InterruptedException {
        this.host.answer(COMPLETION, () -> FakeResponse.json(PROOF_REFUSED));

        send(MODEL);

        this.sink.awaitEnd().assertFailed(FailureKind.UPSTREAM_ERROR);
        assertCalls(CREATE, "deviceId", "proofOfWork", COMPLETION, "proofOfWork", COMPLETION, DELETE,
                AwaitedSink.TERMINAL);
    }

    @Test
    public void rateLimitCodeIsRateLimited() throws InterruptedException {
        assertRefusal(40029, FailureKind.RATE_LIMITED);
    }

    @Test
    public void captchaCodeNeedsVerification() throws InterruptedException {
        assertRefusal(40303, FailureKind.VERIFICATION_NEEDED);
    }

    @Test
    public void logsTheCodeOfARefusal() throws InterruptedException {
        assertRefusal(40303, FailureKind.VERIFICATION_NEEDED);

        assertLogEndsWith(" (DeepSeek code 40303)");
    }

    @Test
    public void logsTheBizCodeOfARefusal() throws InterruptedException {
        this.host.answer(COMPLETION, () -> FakeResponse
            .json("{\"code\":0,\"msg\":\"\",\"data\":{\"biz_code\":5,\"biz_msg\":\"private\",\"biz_data\":null}}"));

        send(MODEL);

        assertPrivateFailure(FailureKind.RATE_LIMITED);
        assertLogEndsWith(" (DeepSeek code 0, biz code 5)");
    }

    @Test
    public void logsTheHttpStatusOfARefusal() throws InterruptedException {
        this.host.answer(COMPLETION, () -> FakeResponse.status(403));

        send(MODEL);

        assertPrivateFailure(FailureKind.VERIFICATION_NEEDED);
        assertLogEndsWith(" (HTTP 403)");
    }

    @Test
    public void expiredSignInCodeIsSignedOut() throws InterruptedException {
        assertRefusal(40003, FailureKind.SIGNED_OUT);
    }

    @Test
    public void errorStatusOfResponseIsMapped() throws InterruptedException {
        this.host.answer(COMPLETION, () -> FakeResponse.status(429));

        send(MODEL);

        assertPrivateFailure(FailureKind.RATE_LIMITED);
    }

    @Test
    public void errorStatusThrownByClientIsMapped() throws InterruptedException {
        this.host.answer(COMPLETION, () -> {
            throw new HttpRefusedException(503);
        });

        send(MODEL);

        assertPrivateFailure(FailureKind.UPSTREAM_ERROR);
        Assert.assertEquals("DeepSeek refused the request (HTTP 503)", this.sink.received.failure.getMessage());
    }

    @Test
    public void lostConnectionWithNetworkIsUpstreamError() throws InterruptedException {
        this.host.answer(COMPLETION, () -> {
            throw new IOException("private");
        });

        send(MODEL);

        assertPrivateFailure(FailureKind.UPSTREAM_ERROR);
    }

    @Test
    public void lostConnectionWithoutNetworkIsNoNetwork() throws InterruptedException {
        this.host.hasNetwork = false;
        this.host.answer(COMPLETION, () -> {
            throw new IllegalStateException("private", new IOException("private"));
        });

        send(MODEL);

        assertPrivateFailure(FailureKind.NO_NETWORK);
    }

    @Test
    public void unresolvedHostIsNoNetwork() throws InterruptedException {
        this.host.answer(CREATE, () -> {
            throw new IllegalStateException(new UnknownHostException("private"));
        });

        send(MODEL);

        assertPrivateFailure(FailureKind.NO_NETWORK);
        assertCalls(CREATE, AwaitedSink.TERMINAL);
    }

    @Test
    public void brokenStreamIsStoppedAndDeleted() throws InterruptedException {
        answerWith(CapturedStreams.INTERRUPTED);

        send(MODEL);

        this.sink.awaitEnd().assertFailed(FailureKind.UPSTREAM_ERROR);
        Assert.assertEquals("{\"chat_session_id\":\"session-1\",\"message_id\":2}", this.host.bodySentTo(STOP));
        assertCalls(CREATE, "deviceId", "proofOfWork", COMPLETION, STOP, DELETE, AwaitedSink.TERMINAL);
    }

    @Test
    public void errorHintDoesNotPassServerTextOn() throws InterruptedException {
        answerWith("event: hint\ndata: {\"type\":\"error\",\"content\":\"private\"}\n\n");

        send(MODEL);

        assertPrivateFailure(FailureKind.UPSTREAM_ERROR);
    }

    @Test
    public void cancelWhileWaitingForHeadersStopsClientStream() throws InterruptedException {
        CountDownLatch waiting = new CountDownLatch(1);
        this.host.answer(COMPLETION, () -> {
            waiting.countDown();
            new CountDownLatch(1).await();
            return null;
        });

        ChatCall call = send(MODEL);
        Assert.assertTrue(waiting.await(10, TimeUnit.SECONDS));
        call.cancel();

        this.sink.awaitEnd().assertFailed(FailureKind.CANCELLED);
        Assert.assertTrue(this.host.bodySentTo(STOP).contains("\"client_stream_id\":"));
        assertCalls(CREATE, "deviceId", "proofOfWork", COMPLETION, STOP, DELETE, AwaitedSink.TERMINAL);
        Assert.assertEquals(Collections.emptyList(), this.log.warnings);
    }

    @Test
    public void cancelWhileChatOpensDeletesTheChat() throws InterruptedException {
        CountDownLatch opening = new CountDownLatch(1);
        CountDownLatch cancelled = new CountDownLatch(1);
        this.host.answer(CREATE, () -> {
            opening.countDown();
            cancelled.await();
            return FakeResponse.json(FakeHost.CREATED);
        });

        ChatCall call = send(MODEL);
        Assert.assertTrue(opening.await(10, TimeUnit.SECONDS));
        call.cancel();
        cancelled.countDown();

        this.sink.awaitEnd().assertFailed(FailureKind.CANCELLED);
        assertCalls(CREATE, DELETE, AwaitedSink.TERMINAL);
        Assert.assertFalse(this.sessions.hasLeftovers());
    }

    @Test
    public void cancelDuringStreamStopsMessageAndDeletesChat() throws InterruptedException {
        HangingStream stream = new HangingStream(CapturedStreams.INTERRUPTED);
        this.host.answer(COMPLETION, () -> FakeResponse.stream(stream));

        ChatCall call = send(MODEL);
        Assert.assertTrue(stream.hanging.await(10, TimeUnit.SECONDS));
        call.cancel();
        call.cancel();

        this.sink.awaitEnd().assertFailed(FailureKind.CANCELLED);
        Assert.assertEquals("{\"chat_session_id\":\"session-1\",\"message_id\":2}", this.host.bodySentTo(STOP));
        assertCalls(CREATE, "deviceId", "proofOfWork", COMPLETION, STOP, DELETE, AwaitedSink.TERMINAL);
        Assert.assertFalse(this.sessions.hasLeftovers());
    }

    @Test
    public void cancelAfterEndChangesNothing() throws InterruptedException {
        answerWith(CapturedStreams.PLAIN);
        ChatCall call = send(MODEL);
        this.sink.awaitEnd();

        call.cancel();

        this.sink.awaitEnd().assertFinished(FinishReason.STOP);
    }

    @Test
    public void silentStreamTimesOut() throws InterruptedException {
        this.host.answer(COMPLETION, () -> FakeResponse.stream(new HangingStream(CapturedStreams.INTERRUPTED)));

        send(backend(LONG_MS, SHORT_MS), MODEL);

        this.sink.awaitEnd().assertFailed(FailureKind.TIMEOUT);
        assertCalls(CREATE, "deviceId", "proofOfWork", COMPLETION, STOP, DELETE, AwaitedSink.TERMINAL);
    }

    @Test
    public void endlessStreamTimesOut() throws InterruptedException {
        this.host.answer(COMPLETION, () -> FakeResponse.stream(new DrippingStream(SHORT_MS / 10)));

        send(backend(2 * SHORT_MS, LONG_MS), MODEL);

        this.sink.awaitEnd().assertFailed(FailureKind.TIMEOUT);
    }

    @Test
    public void hangingCreateTimesOut() throws InterruptedException {
        this.host.answer(CREATE, () -> {
            new CountDownLatch(1).await();
            return null;
        });

        send(new DeepSeekBackend(this.host, this.sessions, new RequestTimer(LONG_MS, LONG_MS, SHORT_MS, LONG_MS),
                this.log), MODEL);

        this.sink.awaitEnd().assertFailed(FailureKind.TIMEOUT);
        assertCalls(CREATE, AwaitedSink.TERMINAL);
    }

    @Test
    public void hangingDeleteDoesNotHoldTheReply() throws InterruptedException {
        answerWith(CapturedStreams.PLAIN);
        this.host.answer(DELETE, () -> {
            new CountDownLatch(1).await();
            return null;
        });

        send(new DeepSeekBackend(this.host, this.sessions, new RequestTimer(LONG_MS, LONG_MS, LONG_MS, SHORT_MS),
                this.log), MODEL);

        this.sink.awaitEnd().assertFinished(FinishReason.STOP);
        Assert.assertEquals(List.of("session-1"), this.sessions.leftoversOf("account-1"));
    }

    @Test
    public void failedDeleteKeepsReplyAndStoredChat() throws InterruptedException {
        answerWith(CapturedStreams.PLAIN);
        this.host.answer(DELETE, () -> FakeResponse.json("{\"code\":50000,\"msg\":\"private\",\"data\":null}"));

        send(MODEL);

        this.sink.awaitEnd().assertFinished(FinishReason.STOP);
        Assert.assertEquals(List.of("session-1"), this.sessions.leftoversOf("account-1"));
        Assert.assertEquals(List.of("DeepSeek refused to delete a Local API chat"), this.log.warnings);
    }

    private void assertRefusal(int code, FailureKind kind) throws InterruptedException {
        this.host.answer(COMPLETION,
                () -> FakeResponse.json("{\"code\":" + code + ",\"msg\":\"private\",\"data\":null}"));

        send(MODEL);

        assertPrivateFailure(kind);
        assertCalls(CREATE, "deviceId", "proofOfWork", COMPLETION, DELETE, AwaitedSink.TERMINAL);
    }

    private void assertPrivateFailure(FailureKind kind) throws InterruptedException {
        RecordingSink reply = this.sink.awaitEnd();
        reply.assertFailed(kind);
        Assert.assertFalse(reply.failure.getMessage().contains("private"));
        Assert.assertEquals(List.of("Local API request failed: " + kind + ", " + reply.failure.getMessage()),
                this.log.warnings);
    }

    private void assertLogEndsWith(String codes) {
        String line = this.log.warnings.get(0);
        Assert.assertTrue(line, line.endsWith(codes));
    }

    private void assertCalls(String... expected) {
        Assert.assertEquals(Arrays.asList(expected), this.host.pathsCalled());
    }

    private void answerWith(String stream) {
        this.host.answer(COMPLETION, () -> FakeResponse.stream(stream));
    }

    private DeepSeekBackend backend(long totalMs, long silenceMs) {
        return new DeepSeekBackend(this.host, this.sessions, new RequestTimer(totalMs, silenceMs, LONG_MS, LONG_MS),
                this.log);
    }

    private ChatCall send(String model) {
        return send(backend(LONG_MS, LONG_MS), model);
    }

    private ChatCall send(DeepSeekBackend backend, String model) {
        return backend.send(new ChatRequest(model, List.of(new ChatMessage(ChatRole.USER, "Hello")),
                ReasoningChoice.MODEL_DEFAULT, false), this.sink);
    }

}
