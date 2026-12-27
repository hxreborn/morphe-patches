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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.server.RawClient;

public final class LocalApiCaptchaPauseTest {

    private static final String KEY = "sk-hx-0123456789abcdef";

    private static final String COMPLETIONS = "/v1/chat/completions";

    private static final String COMPLETION = "{\"model\":\"fake-chat\","
            + "\"messages\":[{\"role\":\"user\",\"content\":\"Hi\"}]}";

    private static final String STOPPED_COMPLETION = COMPLETION.replace("{\"model\"", "{\"stop\":\"END\",\"model\"");

    private static final String TOOL_COMPLETION = COMPLETION.replace("{\"model\"",
            "{\"tools\":[{\"type\":\"function\",\"function\":{\"name\":\"get_time\"}}],\"model\"");

    private static final String TOOL_BLOCK = "<<<TOOL_CALLS>>>{\"calls\":[{\"name\":\"get_time\"}]}"
            + "<<<END_TOOL_CALLS>>>";

    private static final String VERIFICATION_CODE = "deepseek_verification_needed";

    private static final int ANY_PORT = 0;

    private static final long CLOCK_MS = 1_000_000L;

    private static final long NO_CALL_WAIT_MS = 300L;

    private static final long CHECK_INTERVAL_MS = 10L;

    @Rule
    public final Timeout timeout = new Timeout(30, TimeUnit.SECONDS);

    private final ScriptedBackend backend = new ScriptedBackend();

    private final CaptchaHold hold = new UnsavedCaptchaHold();

    private final ExecutorService clients = Executors.newCachedThreadPool();

    private LocalApi api;

    private int port;

    private ApiClient client;

    @Before
    public void startApi() throws IOException {
        this.api = new LocalApi(this.backend, () -> KEY, () -> CLOCK_MS, (message) -> {
        }, this.hold);
        this.port = this.api.start(ANY_PORT);
        this.client = new ApiClient(this.port, KEY);
    }

    @After
    public void stopApi() {
        this.api.stop();
        this.clients.shutdownNow();
    }

    @Test
    public void refusesTheNextRequestWithoutAskingDeepSeek() throws Exception {
        failWithCaptcha();

        assertRefusedWithoutCall();
        assertRefusedWithoutCall();
        Assert.assertEquals(FailureKind.VERIFICATION_NEEDED, this.api.lastFailure());
    }

    @Test
    public void refusesTheRequestThatWaitedInTheQueue() throws Exception {
        // given
        Future<ApiAnswer> first = postInBackground();
        ScriptedCall call = this.backend.awaitCall();
        Future<ApiAnswer> waiting = postInBackground();
        Assert.assertNull("The second request did not wait", this.backend.pollCall(NO_CALL_WAIT_MS));

        // when
        call.fail(FailureKind.VERIFICATION_NEEDED, 0L);

        // then
        assertVerificationNeeded(first.get());
        assertVerificationNeeded(waiting.get());
        Assert.assertNull(this.backend.pollCall(0L));
    }

    @Test
    public void pausesWhenTheClientLeftBeforeTheCaptchaAnswer() throws Exception {
        // given
        CancelIgnoringBackend slow = new CancelIgnoringBackend(this.backend);
        LocalApi slowApi = new LocalApi(slow, () -> KEY, () -> CLOCK_MS, (message) -> {
        }, this.hold);
        ScriptedCall call = leaveDuringRequest(slowApi.start(ANY_PORT));
        while (!slow.isCancelled()) {
            Thread.sleep(CHECK_INTERVAL_MS);
        }

        // when
        call.fail(FailureKind.VERIFICATION_NEEDED, 0L);
        slowApi.stop();

        // then
        Assert.assertTrue(this.hold.isPending());
    }

    @Test
    public void answerEndedAtStopTextStartsNoPause() throws Exception {
        Future<ApiAnswer> stopped = postInBackground(STOPPED_COMPLETION);
        ScriptedCall call = this.backend.awaitCall();
        call.sink.text("One END");

        Assert.assertEquals("One ", stopped.get().message().getString("content"));
        Assert.assertTrue("The backend was not cancelled", call.awaitCancel());

        Assert.assertFalse(this.hold.isPending());
    }

    @Test
    public void toolCallStartsNoPause() throws Exception {
        Future<ApiAnswer> pending = postInBackground(TOOL_COMPLETION);
        this.backend.awaitCall().answer(TOOL_BLOCK);

        Assert.assertTrue(pending.get().message().has("tool_calls"));

        Assert.assertFalse(this.hold.isPending());
    }

    @Test
    public void cancelledRequestStartsNoPause() throws Exception {
        ScriptedCall call = leaveDuringRequest(this.port);

        Assert.assertTrue("The backend was not cancelled", call.awaitCancel());
        Assert.assertFalse(this.hold.isPending());
    }

    @Test
    public void answerEndedAtStopTextKeepsThePause() throws Exception {
        // given
        Future<ApiAnswer> stopped = postInBackground(STOPPED_COMPLETION);
        ScriptedCall call = this.backend.awaitCall();
        this.hold.setPending(true);

        // when
        call.sink.text("One END");

        // then
        Assert.assertEquals("One ", stopped.get().message().getString("content"));
        Assert.assertTrue("The backend was not cancelled", call.awaitCancel());
        Assert.assertTrue(this.hold.isPending());
        assertRefusedWithoutCall();
    }

    @Test
    public void staysPausedAfterARestart() throws Exception {
        failWithCaptcha();
        this.api.stop();

        startApi();

        Assert.assertEquals(FailureKind.VERIFICATION_NEEDED, this.api.lastFailure());
        assertRefusedWithoutCall();
    }

    @Test
    public void staysPausedAfterAModelList() throws Exception {
        failWithCaptcha();

        Assert.assertEquals(200, this.client.get("/v1/models").status);

        Assert.assertEquals(FailureKind.VERIFICATION_NEEDED, this.api.lastFailure());
        assertRefusedWithoutCall();
    }

    @Test
    public void answersAgainRightAfterThePauseEnds() throws Exception {
        // given
        failWithCaptcha();

        // when
        this.hold.setPending(false);
        Future<ApiAnswer> pending = postInBackground();
        this.backend.awaitCall().answer("Hello");

        // then
        Assert.assertEquals(200, pending.get().status);
        Assert.assertNull(this.api.lastFailure());
        Assert.assertFalse(this.hold.isPending());
    }

    @Test
    public void pausesAgainWhenTheCaptchaWasNotSolved() throws Exception {
        failWithCaptcha();
        this.hold.setPending(false);

        failWithCaptcha();

        assertRefusedWithoutCall();
    }

    private void failWithCaptcha() throws Exception {
        Future<ApiAnswer> pending = postInBackground();
        this.backend.awaitCall().fail(FailureKind.VERIFICATION_NEEDED, 0L);
        assertVerificationNeeded(pending.get());
    }

    private void assertRefusedWithoutCall() throws Exception {
        assertVerificationNeeded(this.client.post(COMPLETIONS, COMPLETION));
        Assert.assertNull(this.backend.pollCall(0L));
    }

    private static void assertVerificationNeeded(ApiAnswer answer) throws Exception {
        Assert.assertEquals(503, answer.status);
        Assert.assertEquals(VERIFICATION_CODE, answer.errorCode());
    }

    private ScriptedCall leaveDuringRequest(int apiPort) throws Exception {
        try (RawClient leaving = new RawClient(apiPort)) {
            leaving.send("POST " + COMPLETIONS + " HTTP/1.1\r\nHost: 127.0.0.1\r\nAuthorization: Bearer " + KEY
                    + "\r\nContent-Length: " + COMPLETION.length() + "\r\n\r\n" + COMPLETION);
            return this.backend.awaitCall();
        }
    }

    private Future<ApiAnswer> postInBackground() {
        return postInBackground(COMPLETION);
    }

    private Future<ApiAnswer> postInBackground(String body) {
        return this.clients.submit(() -> this.client.post(COMPLETIONS, body));
    }

}
