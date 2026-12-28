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
import java.util.List;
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

public final class WaitingStreamTest {

    private static final String KEY = "sk-hx-0123456789abcdef";

    private static final String KEEP_ALIVE = ": keep-alive\n\n";

    private static final String STREAM_END = "0\r\n\r\n";

    private static final String CAPTCHA_CODE = "deepseek_verification_needed";

    private static final long KEEP_ALIVE_INTERVAL_MS = 50L;

    private static final long QUEUE_WAIT_MS = 60_000L;

    @Rule
    public final Timeout timeout = new Timeout(30, TimeUnit.SECONDS);

    private final ScriptedBackend backend = new ScriptedBackend();

    private final AtomicLong queueClockMs = new AtomicLong();

    private final CaptchaHold hold = new UnsavedCaptchaHold();

    private final LocalApi api = new LocalApi(this.backend, () -> KEY, this.queueClockMs::get, (message) -> {
    }, this.hold, KEEP_ALIVE_INTERVAL_MS);

    private int port;

    @Before
    public void startApi() throws IOException {
        this.port = this.api.start(0);
    }

    @After
    public void stopApi() {
        this.api.stop();
    }

    @Test
    public void keepsQueuedStreamAliveUntilItsAnswer() throws Exception {
        try (RawClient first = sendStreamRequest(); RawClient queued = waitBehind(first)) {
            // given
            ScriptedCall firstCall = this.backend.awaitCall();
            String waiting = queued.readUntil(KEEP_ALIVE) + queued.readUntil(KEEP_ALIVE);

            // when
            firstCall.answer("One");
            this.backend.awaitCall().answer("Two");

            // then
            RawAnswer answer = RawAnswer.parse(waiting + queued.readUntil(STREAM_END));
            List<String> events = answer.events();
            Assert.assertEquals(200, answer.status);
            Assert.assertEquals("text/event-stream; charset=utf-8", answer.header("Content-Type"));
            Assert.assertTrue(answer.body, answer.body.contains("\"content\":\"Two\""));
            Assert.assertEquals("[DONE]", events.get(events.size() - 1));
        }
    }

    @Test
    public void endsQueuedStreamWithErrorEventAfterLongestWait() throws Exception {
        try (RawClient first = sendStreamRequest(); RawClient queued = waitBehind(first)) {
            // given
            this.backend.awaitCall();
            String waiting = queued.readUntil(KEEP_ALIVE);

            // when
            this.queueClockMs.addAndGet(QUEUE_WAIT_MS);

            // then
            RawAnswer answer = RawAnswer.parse(waiting + queued.readUntil(STREAM_END));
            Assert.assertEquals(1, answer.events().size());
            Assert.assertTrue(answer.body, answer.events().get(0).contains("\"code\":\"timeout\""));
        }
    }

    @Test
    public void endsWaitingStreamWithErrorEventAndPausesAfterCaptcha() throws Exception {
        try (RawClient first = sendStreamRequest(); RawClient queued = waitBehind(first)) {
            // given
            ScriptedCall call = this.backend.awaitCall();
            String waiting = queued.readUntil(KEEP_ALIVE);

            // when
            call.fail(FailureKind.VERIFICATION_NEEDED, 0L);

            // then
            String end = first.readUntil(STREAM_END);
            Assert.assertTrue(end, end.contains(CAPTCHA_CODE));
            Assert.assertFalse(end, end.contains("[DONE]"));
            RawAnswer answer = RawAnswer.parse(waiting + queued.readUntil(STREAM_END));
            Assert.assertEquals(1, answer.events().size());
            Assert.assertTrue(answer.body, answer.events().get(0).contains(CAPTCHA_CODE));
            Assert.assertTrue(this.hold.isPending());
            Assert.assertNull(this.backend.pollCall(0L));
        }
    }

    @Test
    public void refusesStreamWithoutOpeningItWhilePaused() throws Exception {
        this.hold.setPending(true);

        try (RawClient refused = sendStreamRequest()) {
            RawAnswer answer = RawAnswer.parse(refused.readUntil("}}"));

            Assert.assertEquals(503, answer.status);
            Assert.assertEquals("application/json; charset=utf-8", answer.header("Content-Type"));
            Assert.assertEquals("false", answer.header("x-should-retry"));
            Assert.assertNull(answer.header("Retry-After"));
            Assert.assertEquals(CAPTCHA_CODE, answer.error().getString("code"));
        }
        Assert.assertNull(this.backend.pollCall(0L));
    }

    @Test
    public void cancelsWaitingStreamWhenClientLeaves() throws Exception {
        ScriptedCall call;
        try (RawClient leaving = sendStreamRequest()) {
            call = this.backend.awaitCall();
            leaving.readUntil(KEEP_ALIVE);
        }

        Assert.assertTrue("The backend was not cancelled", call.awaitCancel());
    }

    @Test
    public void cancelsWaitingStreamWhenServerStops() throws Exception {
        try (RawClient waiting = sendStreamRequest()) {
            ScriptedCall call = this.backend.awaitCall();
            waiting.readUntil(KEEP_ALIVE);

            this.api.stop();

            Assert.assertTrue("The backend was not cancelled", call.awaitCancel());
        }
    }

    private RawClient waitBehind(RawClient running) throws IOException {
        running.readUntil(KEEP_ALIVE);
        return sendStreamRequest();
    }

    private RawClient sendStreamRequest() throws IOException {
        String body = "{\"model\":\"fake-chat\",\"stream\":true,\"messages\":[{\"role\":\"user\",\"content\":\"Hi\"}]}";
        RawClient client = new RawClient(this.port);
        client.send("POST /v1/chat/completions HTTP/1.1\r\nHost: 127.0.0.1\r\nAuthorization: Bearer " + KEY
                + "\r\nContent-Length: " + body.length() + "\r\n\r\n" + body);
        return client;
    }

}
