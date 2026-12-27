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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

public final class HttpServerLimitsTest {

    private static final int HEADER_BYTES = 1024;

    private static final int BODY_BYTES = 10_000;

    private static final int LONG_MS = 10_000;

    private static final int SHORT_MS = 300;

    private static final int DRIP_MS = 20;

    @Rule
    public final Timeout timeout = new Timeout(20, TimeUnit.SECONDS);

    private final RecordingLog log = new RecordingLog();

    private HttpServer server;

    @After
    public void stopServer() {
        this.server.stop();
    }

    @Test
    public void rejectsOversizedHeaders() throws IOException {
        assertStatus(431, get("X: " + filled(HEADER_BYTES) + "\r\n"));
    }

    @Test
    public void rejectsOversizedRequestLine() throws IOException {
        assertStatus(431, "GET /" + filled(HEADER_BYTES) + " HTTP/1.1\r\n\r\n");
    }

    @Test
    public void rejectsHeadersOversizedInTotal() throws IOException {
        String header = "X: " + filled(HEADER_BYTES / 3) + "\r\n";
        assertStatus(431, get(header + header + header));
    }

    @Test
    public void rejectsTooManyHeaders() throws IOException {
        StringBuilder headers = new StringBuilder();
        for (int index = 0; index <= 100; index++) {
            headers.append("a:b\r\n");
        }
        assertStatus(431, get(headers.toString()));
    }

    @Test
    public void acceptsHeadOfExactlyTheLimit() throws IOException {
        String head = get("X: \r\n");
        assertStatus(200, get("X: " + filled(HEADER_BYTES - head.length()) + "\r\n"));
    }

    @Test
    public void acceptsBodyOfExactlyTheLimit() throws IOException {
        assertStatus(200, post(BODY_BYTES, filled(BODY_BYTES)));
    }

    @Test
    public void rejectsBodyOverTheLimit() throws IOException {
        assertStatus(413, post(BODY_BYTES + 1, filled(BODY_BYTES + 1)));
    }

    @Test
    public void rejectsLengthBeyondLongRange() throws IOException {
        assertStatus(413, "POST / HTTP/1.1\r\nContent-Length: 99999999999999999999999\r\n\r\n");
    }

    @Test
    public void rejectsChunksOverTheLimitInTotal() throws IOException {
        String chunk = "1388\r\n" + filled(5_000) + "\r\n";
        assertStatus(413, "POST / HTTP/1.1\r\nTransfer-Encoding: chunked\r\n\r\n" + chunk + chunk + "1\r\na\r\n");
    }

    @Test
    public void rejectsOversizedTrailers() throws IOException {
        assertStatus(431,
                "POST / HTTP/1.1\r\nTransfer-Encoding: chunked\r\n\r\n0\r\nX: " + filled(HEADER_BYTES) + "\r\n\r\n");
    }

    @Test
    public void timesOutSilentClient() throws IOException {
        int port = start(1, SHORT_MS);
        String answer = RawClient.exchange(port, "");
        Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 408 "));
    }

    @Test
    public void timesOutClientThatSendsByteByByte() throws IOException {
        int port = start(1, SHORT_MS);
        long started = System.nanoTime();
        try (RawClient client = new RawClient(port)) {
            client.send("GET / HTTP/1.1\r\nX: ");
            boolean answered = false;
            while (!answered) {
                client.send("a");
                answered = client.answersWithin(DRIP_MS);
            }
        }
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
        Assert.assertTrue("Took " + elapsedMs + " ms", elapsedMs >= SHORT_MS && elapsedMs < LONG_MS);
    }

    @Test
    public void timesOutUnfinishedBody() throws IOException {
        String answer = RawClient.exchange(start(1, SHORT_MS), post(2, "a"));
        Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 408 "));
    }

    @Test
    public void refusesNinthConnectionByDefault() throws IOException {
        this.server = new HttpServer((head) -> null, HttpServerLimitsTest::accept, ServerLimits.defaults(), this.log);
        int port = this.server.start(0);
        List<RawClient> clients = new ArrayList<>();
        try {
            for (int index = 0; index < 8; index++) {
                clients.add(new RawClient(port));
            }
            Assert.assertTrue(RawClient.exchange(port, get("")).startsWith("HTTP/1.1 503 "));
            for (RawClient client : clients) {
                client.send(get(""));
                Assert.assertTrue(client.readToEnd().startsWith("HTTP/1.1 200 "));
            }
        } finally {
            for (RawClient client : clients) {
                client.close();
            }
        }
    }

    @Test
    public void refusesConnectionOverTheLimit() throws IOException {
        int port = start(1, LONG_MS);
        try (RawClient first = new RawClient(port)) {
            first.send("GET / HTTP/1.1\r\n");
            String answer = RawClient.exchange(port, get(""));
            Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 503 ") && answer.contains("Retry-After: 1\r\n"));
        }
    }

    @Test
    public void servesAgainAfterConnectionEnds() throws IOException {
        int port = start(1, LONG_MS);
        new RawClient(port).close();
        String answer = RawClient.exchange(port, get(""));
        while (answer.startsWith("HTTP/1.1 503 ")) {
            answer = RawClient.exchange(port, get(""));
        }
        Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 200 "));
    }

    private static void accept(HttpRequest request, HttpExchange exchange) throws IOException {
        exchange.send(HttpResponse.json(HttpStatus.OK, "{}"));
    }

    private static String get(String headers) {
        return "GET / HTTP/1.1\r\n" + headers + "\r\n";
    }

    private static String post(int length, String body) {
        return "POST / HTTP/1.1\r\nContent-Length: " + length + "\r\n\r\n" + body;
    }

    private static String filled(int length) {
        return new String(new char[length]).replace('\0', 'a');
    }

    private int start(int openConnections, int requestMs) throws IOException {
        this.server = new HttpServer((head) -> null, HttpServerLimitsTest::accept,
                new ServerLimits(openConnections, HEADER_BYTES, BODY_BYTES, requestMs), this.log);
        return this.server.start(0);
    }

    private void assertStatus(int status, String request) throws IOException {
        String answer = RawClient.exchange(start(1, LONG_MS), request);
        Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 " + status + " "));
    }

}
