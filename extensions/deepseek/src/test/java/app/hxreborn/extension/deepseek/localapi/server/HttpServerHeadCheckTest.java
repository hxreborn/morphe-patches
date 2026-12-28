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
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.After;
import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

public final class HttpServerHeadCheckTest {

    private static final int LARGE_BODY_BYTES = 8 * 1024 * 1024;

    private static final String SECRET = "private marker";

    @Rule
    public final Timeout timeout = new Timeout(20, TimeUnit.SECONDS);

    private final RecordingLog log = new RecordingLog();

    private final AtomicInteger handled = new AtomicInteger();

    private HttpServer server;

    @After
    public void stopServer() {
        this.server.stop();
    }

    @Test
    public void refusesWithoutWaitingForDeclaredBody() throws IOException {
        assertRefused(answer(HttpServerHeadCheckTest::refuse, post("Content-Length: " + LARGE_BODY_BYTES + "\r\n")));
    }

    @Test
    public void refusesWithoutWaitingForChunks() throws IOException {
        assertRefused(answer(HttpServerHeadCheckTest::refuse, post("Transfer-Encoding: chunked\r\n")));
    }

    @Test
    public void refusesWithoutAskingForBody() throws IOException {
        assertRefused(answer(HttpServerHeadCheckTest::refuse,
                post("Content-Length: " + LARGE_BODY_BYTES + "\r\nExpect: 100-continue\r\n")));
    }

    @Test
    public void deliversRefusalToClientThatSendsItsBody() throws IOException {
        String body = new String(new char[LARGE_BODY_BYTES]).replace('\0', 'a');
        assertRefused(
                answer(HttpServerHeadCheckTest::refuse, post("Content-Length: " + LARGE_BODY_BYTES + "\r\n") + body));
    }

    @Test
    public void omitsBodyOfRefusedHeadRequest() throws IOException {
        String answer = answer(HttpServerHeadCheckTest::refuse, "HEAD / HTTP/1.1\r\n\r\n");
        Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 403 ") && answer.endsWith("\r\n\r\n"));
    }

    @Test
    public void checksHeadWithoutBody() throws IOException {
        HeadCheck check = (head) -> (head.body.length == 0 && "/".equals(head.path) && "b".equals(head.header("a")))
                ? null : refuse(head);
        String answer = answer(check, post("A: b\r\nContent-Length: 5\r\n") + "hello");
        Assert.assertTrue(answer, answer.endsWith("\r\n\r\nhello"));
    }

    @Test
    public void answers500WhenCheckFails() throws IOException {
        String answer = answer((head) -> {
            throw new IllegalStateException(SECRET);
        }, post("Content-Length: 5\r\n"));
        Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 500 ") && !answer.contains(SECRET));
        Assert.assertEquals("[The head check failed]", this.log.text());
        Assert.assertEquals(0, this.handled.get());
    }

    private static HttpResponse refuse(HttpRequest head) {
        return HttpResponse.json(HttpStatus.FORBIDDEN, "{}");
    }

    private static String post(String headers) {
        return "POST / HTTP/1.1\r\n" + headers + "\r\n";
    }

    private String answer(HeadCheck check, String request) throws IOException {
        this.server = new HttpServer(check, (received, exchange) -> {
            this.handled.incrementAndGet();
            exchange.send(HttpResponse.json(HttpStatus.OK, received.bodyText()));
        }, ServerLimits.defaults(), this.log);
        return RawClient.exchange(this.server.start(0), request);
    }

    private void assertRefused(String answer) {
        Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 403 ") && answer.contains("Connection: close\r\n"));
        Assert.assertEquals(0, this.handled.get());
    }

}
