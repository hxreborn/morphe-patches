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
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.server.RawClient;

public final class LocalApiLastFailureTest {

    private static final String KEY = "sk-hx-0123456789abcdef";

    private static final String MODELS = "/v1/models";

    private static final String COMPLETIONS = "/v1/chat/completions";

    private static final String COMPLETION = completion(false);

    private static final int ANY_PORT = 0;

    private static final int WAITING_PLACES = 4;

    private static final long QUEUE_WAIT_MS = 60_000L;

    private static final long NO_CALL_WAIT_MS = 300L;

    private static final long CHECK_INTERVAL_MS = 10L;

    private static final int UNREAD_DELTAS = 32;

    private static final int UNREAD_DELTA_CHARACTERS = 1024 * 1024;

    private static final List<FailureKind> RECORDED_KINDS = List.of(FailureKind.SIGNED_OUT, FailureKind.NO_NETWORK,
            FailureKind.RATE_LIMITED, FailureKind.UPSTREAM_BUSY, FailureKind.UPSTREAM_ERROR, FailureKind.TIMEOUT,
            FailureKind.UNAVAILABLE);

    private static final List<FailureKind> CLIENT_KINDS = List.of(FailureKind.INVALID_REQUEST,
            FailureKind.UNKNOWN_MODEL, FailureKind.QUEUE_FULL, FailureKind.CANCELLED);

    @Rule
    public final Timeout timeout = new Timeout(30, TimeUnit.SECONDS);

    private final ScriptedBackend backend = new ScriptedBackend();

    private final AtomicLong clockMs = new AtomicLong();

    private final ExecutorService clients = Executors.newCachedThreadPool();

    private final CaptchaHold hold = new UnsavedCaptchaHold();

    private final LocalApi api = new LocalApi(this.backend, () -> KEY, this.clockMs::get, (message) -> {
    }, this.hold);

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
    public void startsWithoutFailure() {
        Assert.assertNull(this.api.lastFailure());
    }

    @Test
    public void recordsFailedChat() throws Exception {
        for (FailureKind kind : RECORDED_KINDS) {
            failChat(kind);
            Assert.assertEquals(kind, this.api.lastFailure());
            this.clockMs.addAndGet(QUEUE_WAIT_MS);
        }
    }

    @Test
    public void clearsFailureAfterFinishedChat() throws Exception {
        failChat(FailureKind.NO_NETWORK);

        Future<ApiAnswer> pending = postInBackground();
        this.backend.awaitCall().answer("Hello");
        pending.get();

        Assert.assertNull(this.api.lastFailure());
    }

    @Test
    public void clearsFailureAfterAnswerEndedAtStopText() throws Exception {
        failChat(FailureKind.NO_NETWORK);
        String body = COMPLETION.replace("\"stream\":false", "\"stop\":\"END\"");

        Future<ApiAnswer> pending = this.clients.submit(() -> this.client.post(COMPLETIONS, body));
        ScriptedCall call = this.backend.awaitCall();
        call.sink.text("Hello END");

        Assert.assertEquals("Hello ", pending.get().message().getString("content"));
        Assert.assertTrue("The backend was not cancelled", call.awaitCancel());
        Assert.assertNull(this.api.lastFailure());
    }

    @Test
    public void clearsFailureAtFirstReasoning() throws Exception {
        // given
        failChat(FailureKind.NO_NETWORK);
        Future<ApiAnswer> pending = postInBackground();
        ScriptedCall call = this.backend.awaitCall();

        // when
        call.sink.reasoning("Hm");

        // then
        while (this.api.lastFailure() != null) {
            Thread.sleep(CHECK_INTERVAL_MS);
        }
        call.fail(FailureKind.UPSTREAM_BUSY, 0L);
        pending.get();
        Assert.assertEquals(FailureKind.UPSTREAM_BUSY, this.api.lastFailure());
    }

    @Test
    public void forgetsEarlierFailureAfterCaptcha() throws Exception {
        failChat(FailureKind.NO_NETWORK);
        failChat(FailureKind.VERIFICATION_NEEDED);
        Assert.assertEquals(FailureKind.VERIFICATION_NEEDED, this.api.lastFailure());

        this.hold.setPending(false);

        Assert.assertNull(this.api.lastFailure());
    }

    @Test
    public void keepsFailureAfterClientMistake() throws Exception {
        failChat(FailureKind.NO_NETWORK);

        failChat(FailureKind.INVALID_REQUEST);
        failChat(FailureKind.UNKNOWN_MODEL);
        this.client.post(COMPLETIONS, "{");

        Assert.assertEquals(FailureKind.NO_NETWORK, this.api.lastFailure());
    }

    @Test
    public void keepsFailureWhenQueueIsFull() throws Exception {
        // given
        failChat(FailureKind.NO_NETWORK);
        postInBackground();
        this.backend.awaitCall();
        CompletionService<ApiAnswer> later = new ExecutorCompletionService<>(this.clients);

        // when
        for (int index = 0; index <= WAITING_PLACES; index++) {
            later.submit(() -> this.client.post(COMPLETIONS, COMPLETION));
        }

        // then
        Assert.assertEquals("queue_full", later.take().get().errorCode());
        Assert.assertEquals(FailureKind.NO_NETWORK, this.api.lastFailure());
    }

    @Test
    public void keepsFailureWhenClientLeaves() throws Exception {
        // given
        failChat(FailureKind.NO_NETWORK);
        ScriptedCall call;
        try (RawClient leaving = new RawClient(this.port)) {
            leaving.send(streamRequest());
            call = this.backend.awaitCall();
        }

        // when
        Assert.assertTrue("The backend was not cancelled", call.awaitCancel());
        failChat(FailureKind.INVALID_REQUEST);

        // then
        Assert.assertEquals(FailureKind.NO_NETWORK, this.api.lastFailure());
    }

    @Test
    public void recordsTimeoutInQueue() throws Exception {
        // given
        postInBackground();
        this.backend.awaitCall();
        Future<ApiAnswer> waiting = postInBackground();
        Assert.assertNull("The second request did not wait", this.backend.pollCall(NO_CALL_WAIT_MS));

        // when
        this.clockMs.addAndGet(QUEUE_WAIT_MS);

        // then
        Assert.assertEquals(504, waiting.get().status);
        Assert.assertEquals(FailureKind.TIMEOUT, this.api.lastFailure());
    }

    @Test
    public void recordsFailureClientDidNotRead() throws Exception {
        // given
        String delta = String.join("", Collections.nCopies(UNREAD_DELTA_CHARACTERS, "a"));
        try (RawClient leaving = new RawClient(this.port)) {
            leaving.send(streamRequest());
            ScriptedCall call = this.backend.awaitCall();

            // when
            for (int index = 0; index < UNREAD_DELTAS; index++) {
                call.sink.text(delta);
            }
            call.fail(FailureKind.SIGNED_OUT, 0L);
        }

        // then
        while (this.api.lastFailure() != FailureKind.SIGNED_OUT) {
            Thread.sleep(CHECK_INTERVAL_MS);
        }
    }

    @Test
    public void recordsFailedModelList() throws Exception {
        for (FailureKind kind : RECORDED_KINDS) {
            failModels(kind);
            Assert.assertEquals(kind, this.api.lastFailure());
        }
    }

    @Test
    public void keepsFailureAfterModelListMistake() throws Exception {
        failModels(FailureKind.SIGNED_OUT);
        for (FailureKind kind : CLIENT_KINDS) {
            this.backend.failModels(kind);
            RawClient.exchange(this.port, head("GET", MODELS, ""));
            Assert.assertEquals(FailureKind.SIGNED_OUT, this.api.lastFailure());
        }
    }

    @Test
    public void clearsFailureAfterModelList() throws Exception {
        failModels(FailureKind.SIGNED_OUT);
        this.backend.restoreModels();

        Assert.assertEquals(200, this.client.get(MODELS).status);
        Assert.assertNull(this.api.lastFailure());
    }

    private void failChat(FailureKind kind) throws Exception {
        Future<ApiAnswer> pending = postInBackground();
        this.backend.awaitCall().fail(kind, 0L);
        pending.get();
    }

    private void failModels(FailureKind kind) throws IOException {
        this.backend.failModels(kind);
        this.client.get(MODELS);
    }

    private Future<ApiAnswer> postInBackground() {
        return this.clients.submit(() -> this.client.post(COMPLETIONS, COMPLETION));
    }

    private static String streamRequest() {
        String body = completion(true);
        return head("POST", COMPLETIONS, "Content-Length: " + body.length() + "\r\n") + body;
    }

    private static String head(String method, String path, String headers) {
        return method + " " + path + " HTTP/1.1\r\nHost: 127.0.0.1\r\nAuthorization: Bearer " + KEY + "\r\n" + headers
                + "\r\n";
    }

    private static String completion(boolean stream) {
        return "{\"model\":\"fake-chat\",\"stream\":" + stream
                + ",\"messages\":[{\"role\":\"user\",\"content\":\"Hi\"}]}";
    }

}
