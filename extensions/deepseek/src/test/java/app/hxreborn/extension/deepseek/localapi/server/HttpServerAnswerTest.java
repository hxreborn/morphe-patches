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
package app.hxreborn.extension.deepseek.localapi.server;

import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.After;
import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

public final class HttpServerAnswerTest {

    private static final String GET = "GET / HTTP/1.1\r\n\r\n";

    private static final String STREAM_HEAD = "HTTP/1.1 200 OK\r\nContent-Type: text/event-stream; charset=utf-8\r\n"
            + "Cache-Control: no-store\r\nX-Content-Type-Options: nosniff\r\nx-request-id: ID\r\n";

    private static final String CHUNKED_HEAD = STREAM_HEAD + "Transfer-Encoding: chunked\r\nConnection: close\r\n\r\n";

    private static final String SECRET = "private marker";

    @Rule
    public final Timeout timeout = new Timeout(20, TimeUnit.SECONDS);

    private final RecordingLog log = new RecordingLog();

    private HttpServer server;

    @After
    public void stopServer() {
        this.server.stop();
    }

    @Test
    public void writesResponseByteForByte() throws IOException {
        Assert.assertEquals(
                "HTTP/1.1 429 Too Many Requests\r\nContent-Type: application/json; charset=utf-8\r\n"
                        + "Cache-Control: no-store\r\nX-Content-Type-Options: nosniff\r\nRetry-After: 3\r\n"
                        + "x-request-id: ID\r\nContent-Length: 2\r\nConnection: close\r\n\r\n{}",
                answer((request, exchange) -> exchange
                    .send(HttpResponse.json(HttpStatus.TOO_MANY_REQUESTS, "{}").withHeader("Retry-After", "3")), GET));
    }

    @Test
    public void countsContentLengthInBytes() throws IOException {
        String answer = answer((request, exchange) -> exchange.send(HttpResponse.json(HttpStatus.OK, "\u00e9\u20ac")),
                GET);
        Assert.assertTrue(answer, answer.contains("Content-Length: 5\r\n"));
    }

    @Test
    public void omitsBodyOfHeadResponse() throws IOException {
        String answer = answer((request, exchange) -> exchange.send(ok()), "HEAD / HTTP/1.1\r\n\r\n");
        Assert.assertTrue(answer, answer.endsWith("Content-Length: 2\r\nConnection: close\r\n\r\n"));
    }

    @Test
    public void writesEventStreamByteForByte() throws IOException {
        HttpHandler handler = (request, exchange) -> {
            EventStream stream = exchange.openEventStream();
            stream.data("{\"a\":1}");
            stream.comment("keep-alive");
        };
        Assert.assertEquals(CHUNKED_HEAD + "f\r\ndata: {\"a\":1}\n\n\r\n" + "e\r\n: keep-alive\n\n\r\n0\r\n\r\n",
                answer(handler, GET));
    }

    @Test
    public void writesOneDataLinePerPayloadLine() throws IOException {
        Assert.assertEquals(CHUNKED_HEAD + "20\r\ndata: a\ndata: b\ndata: \ndata: c\n\n\r\n0\r\n\r\n",
                answer((request, exchange) -> exchange.openEventStream().data("a\nb\r\n\rc"), GET));
    }

    @Test
    public void countsChunkSizeInBytes() throws IOException {
        Assert.assertEquals(CHUNKED_HEAD + "a\r\ndata: \u00e9\n\n\r\n0\r\n\r\n",
                answer((request, exchange) -> exchange.openEventStream().data("\u00e9"), GET));
    }

    @Test
    public void streamsWithoutChunksToHttp10Client() throws IOException {
        Assert.assertEquals(STREAM_HEAD + "Connection: close\r\n\r\ndata: a\n\n",
                answer((request, exchange) -> exchange.openEventStream().data("a"), "GET / HTTP/1.0\r\n\r\n"));
    }

    @Test
    public void deliversEventBeforeHandlerReturns() throws IOException {
        CountDownLatch received = new CountDownLatch(1);
        int port = start((request, exchange) -> {
            exchange.openEventStream().data("a");
            await(received);
        });
        try (RawClient client = new RawClient(port)) {
            client.send(GET);
            Assert.assertTrue(withFixedId(client.readUntil("data: a\n\n\r\n")).startsWith(CHUNKED_HEAD));
        } finally {
            received.countDown();
        }
    }

    @Test
    public void rejectsSecondSend() throws Exception {
        assertSecondAnswerFails((request, exchange) -> {
            exchange.send(ok());
            exchange.send(ok());
        });
    }

    @Test
    public void rejectsSendAfterStreamOpened() throws Exception {
        assertSecondAnswerFails((request, exchange) -> {
            exchange.openEventStream();
            exchange.send(ok());
        });
    }

    @Test
    public void rejectsStreamAfterSend() throws Exception {
        assertSecondAnswerFails((request, exchange) -> {
            exchange.send(ok());
            exchange.openEventStream();
        });
    }

    @Test
    public void answers500WhenHandlerIsSilent() throws IOException {
        assertInternalError((request, exchange) -> {
        });
    }

    @Test
    public void answers500WhenHandlerFails() throws IOException {
        assertInternalError((request, exchange) -> {
            throw new IllegalArgumentException(SECRET);
        });
    }

    @Test
    public void answers500WhenHandlerOverflowsStack() throws IOException {
        assertInternalError((request, exchange) -> {
            throw new StackOverflowError();
        });
    }

    @Test
    public void answers500WhenHandlerCannotLinkClass() throws IOException {
        assertInternalError((request, exchange) -> {
            throw new NoClassDefFoundError(SECRET);
        });
    }

    @Test
    public void answers500WhenHandlerThrowsUndeclaredException() throws IOException {
        assertInternalError((request, exchange) -> throwUndeclared(new InterruptedException(SECRET)));
    }

    @Test
    public void answers500ForResponseHeaderWithLineBreak() throws IOException {
        assertInternalError((request, exchange) -> exchange.send(ok().withHeader("X", "a\r\nB: c")));
    }

    @Test
    public void answers500ForRequestIdOfHandler() throws IOException {
        assertInternalError((request, exchange) -> exchange.send(ok().withHeader("X-Request-Id", "a")));
    }

    @Test
    public void answers500ForCorsHeader() throws IOException {
        assertInternalError((request, exchange) -> exchange.send(ok().withHeader("Access-Control-Allow-Origin", "*")));
    }

    @Test
    public void closesWithoutAnswerOnHandlerIoFailure() throws IOException {
        Assert.assertEquals("", answer((request, exchange) -> {
            throw new IOException(SECRET);
        }, GET));
    }

    @Test
    public void leavesStreamUnfinishedWhenHandlerFails() throws IOException {
        Assert.assertEquals(CHUNKED_HEAD + "9\r\ndata: a\n\n\r\n", answer((request, exchange) -> {
            exchange.openEventStream().data("a");
            throw new IllegalStateException(SECRET);
        }, GET));
    }

    @Test
    public void keepsRequestAndFailureOutOfLog() throws IOException {
        answer((request, exchange) -> {
            throw new IllegalStateException(SECRET);
        }, "POST /secret-path?secret-query HTTP/1.1\r\nAuthorization: secret-key\r\nContent-Length: 6\r\n\r\nsecret");
        Assert.assertEquals("[The request handler failed]", this.log.text());
    }

    @Test
    public void sendsNoCorsHeader() throws IOException {
        String preflight = "OPTIONS / HTTP/1.1\r\nOrigin: http://a\r\nAccess-Control-Request-Method: POST\r\n\r\n";
        String answer = answer((request, exchange) -> exchange.send(ok()), preflight);
        Assert.assertFalse(answer, answer.toLowerCase(Locale.ROOT).contains("access-control"));
    }

    @Test
    public void noticesClosedClient() throws Exception {
        assertNoticesDeparture(false);
    }

    @Test
    public void noticesResetClient() throws Exception {
        assertNoticesDeparture(true);
    }

    @Test
    public void treatsWaitingClientAsConnected() throws IOException {
        assertStillConnected(GET);
    }

    @Test
    public void ignoresPipelinedRequest() throws IOException {
        assertStillConnected(GET + GET);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void throwUndeclared(Throwable failure) throws T {
        throw (T) failure;
    }

    private static HttpResponse ok() {
        return HttpResponse.json(HttpStatus.OK, "{}");
    }

    private static void await(CountDownLatch latch) {
        try {
            Assert.assertTrue(latch.await(5, TimeUnit.SECONDS));
        } catch (InterruptedException ex) {
            throw new AssertionError(ex);
        }
    }

    private int start(HttpHandler handler) throws IOException {
        this.server = new HttpServer((head) -> null, handler, ServerLimits.defaults(), this.log);
        return this.server.start(0);
    }

    private String answer(HttpHandler handler, String request) throws IOException {
        return withFixedId(RawClient.exchange(start(handler), request));
    }

    private static String withFixedId(String answer) {
        return answer.replaceFirst("x-request-id: req_[0-9a-f]{32}\r\n", "x-request-id: ID\r\n");
    }

    private void assertInternalError(HttpHandler handler) throws IOException {
        String answer = answer(handler, GET);
        Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 500 ") && !answer.contains(SECRET));
    }

    private void assertSecondAnswerFails(HttpHandler handler) throws Exception {
        AtomicReference<RuntimeException> failure = new AtomicReference<>();
        CountDownLatch finished = new CountDownLatch(1);
        answer((request, exchange) -> {
            try {
                handler.handle(request, exchange);
            } catch (IllegalStateException ex) {
                failure.set(ex);
            } finally {
                finished.countDown();
            }
        }, GET);
        await(finished);
        Assert.assertNotNull(failure.get());
    }

    private void assertNoticesDeparture(boolean reset) throws Exception {
        CountDownLatch gone = new CountDownLatch(1);
        CountDownLatch handling = new CountDownLatch(1);
        int port = start((request, exchange) -> {
            handling.countDown();
            while (!exchange.clientGone()) {
                Thread.yield();
            }
            gone.countDown();
        });
        try (RawClient client = new RawClient(port)) {
            client.send(GET);
            await(handling);
            if (reset) {
                client.resetOnClose();
            }
        }
        Assert.assertTrue(gone.await(5, TimeUnit.SECONDS));
    }

    private void assertStillConnected(String request) throws IOException {
        String answer = answer((received, exchange) -> {
            boolean gone = exchange.clientGone() || exchange.clientGone();
            exchange.send(HttpResponse.json(HttpStatus.OK, "gone=" + gone));
        }, request);
        Assert.assertTrue(answer, answer.endsWith("gone=false"));
    }

}
