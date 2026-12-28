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
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.After;
import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

public final class HttpServerRequestIdTest {

    private static final Pattern ID_HEADER = Pattern.compile("\r\nx-request-id: (req_[0-9a-f]{32})\r\n");

    private static final String GET = "GET / HTTP/1.1\r\n\r\n";

    @Rule
    public final Timeout timeout = new Timeout(20, TimeUnit.SECONDS);

    private HttpServer server;

    @After
    public void stopServer() {
        this.server.stop();
    }

    @Test
    public void namesAnswer() throws IOException {
        assertNamed(200, RawClient.exchange(start(HttpServerRequestIdTest::accept), GET));
    }

    @Test
    public void namesEventStream() throws IOException {
        int port = start((request, exchange) -> exchange.openEventStream().data("a"));
        assertNamed(200, RawClient.exchange(port, GET));
    }

    @Test
    public void namesFailureOfHandler() throws IOException {
        int port = start((request, exchange) -> {
            throw new IllegalStateException();
        });
        assertNamed(500, RawClient.exchange(port, GET));
    }

    @Test
    public void namesRefusalOfHeadCheck() throws IOException {
        int port = start((head) -> HttpResponse.json(HttpStatus.FORBIDDEN, "{}"), HttpServerRequestIdTest::accept,
                ServerLimits.defaults());
        assertNamed(403, RawClient.exchange(port, GET));
    }

    @Test
    public void namesFailureOfHeadCheck() throws IOException {
        int port = start((head) -> {
            throw new IllegalStateException();
        }, HttpServerRequestIdTest::accept, ServerLimits.defaults());
        assertNamed(500, RawClient.exchange(port, GET));
    }

    @Test
    public void namesRefusalOfMalformedRequest() throws IOException {
        assertNamed(400, RawClient.exchange(start(HttpServerRequestIdTest::accept), "GET /%zz HTTP/1.1\r\n\r\n"));
    }

    @Test
    public void namesRefusalOverConnectionLimit() throws IOException {
        int port = start((head) -> null, HttpServerRequestIdTest::accept, new ServerLimits(1, 1024, 1024, 10_000));
        try (RawClient first = new RawClient(port)) {
            first.send("GET / HTTP/1.1\r\n");
            assertNamed(503, RawClient.exchange(port, GET));
        }
    }

    @Test
    public void namesEveryRequestDifferently() throws IOException {
        int port = start(HttpServerRequestIdTest::accept);
        Assert.assertNotEquals(id(RawClient.exchange(port, GET)), id(RawClient.exchange(port, GET)));
    }

    @Test
    public void ignoresIdOfClient() throws IOException {
        int port = start(HttpServerRequestIdTest::accept);
        String answer = RawClient.exchange(port, "GET / HTTP/1.1\r\nX-Request-Id: mine\r\n\r\n");
        Assert.assertFalse(answer, answer.contains("mine"));
    }

    private static void accept(HttpRequest request, HttpExchange exchange) throws IOException {
        exchange.send(HttpResponse.json(HttpStatus.OK, "{}"));
    }

    private int start(HttpHandler handler) throws IOException {
        return start((head) -> null, handler, ServerLimits.defaults());
    }

    private int start(HeadCheck check, HttpHandler handler, ServerLimits limits) throws IOException {
        this.server = new HttpServer(check, handler, limits, new RecordingLog());
        return this.server.start(0);
    }

    private static void assertNamed(int status, String answer) {
        Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 " + status + " "));
        id(answer);
    }

    private static String id(String answer) {
        Matcher header = ID_HEADER.matcher(answer);
        Assert.assertTrue(answer, header.find());
        return header.group(1);
    }

}
