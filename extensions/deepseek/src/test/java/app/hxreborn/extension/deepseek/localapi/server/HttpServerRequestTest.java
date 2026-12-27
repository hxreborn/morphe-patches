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

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

public final class HttpServerRequestTest {

    @Rule
    public final Timeout timeout = new Timeout(20, TimeUnit.SECONDS);

    private final RecordingLog log = new RecordingLog();

    private final HttpServer server = new HttpServer((head) -> null, HttpServerRequestTest::describe,
            ServerLimits.defaults(), this.log);

    private int port;

    @Before
    public void startServer() throws IOException {
        this.port = this.server.start(0);
    }

    @After
    public void stopServer() {
        this.server.stop();
    }

    @Test
    public void passesMethodAndPathWithoutQuery() throws IOException {
        Assert.assertEquals("GET|/v1/models|", echo("GET /v1/models?limit=2&x=%20 HTTP/1.1\r\nHost: a\r\n\r\n"));
    }

    @Test
    public void decodesEscapedPath() throws IOException {
        Assert.assertEquals("GET|/a b/c/\u00e9|", echo("GET /a%20b%2Fc/%C3%A9 HTTP/1.1\r\n\r\n"));
    }

    @Test
    public void passesBodyOfDeclaredLength() throws IOException {
        Assert.assertEquals("POST|/|hello", echo("POST / HTTP/1.1\r\nContent-Length: 5\r\n\r\nhello"));
    }

    @Test
    public void acceptsHttp10Request() throws IOException {
        Assert.assertEquals("GET|/|", echo("GET / HTTP/1.0\r\n\r\n"));
    }

    @Test
    public void acceptsEmptyPostBody() throws IOException {
        Assert.assertEquals("POST|/|", echo("POST / HTTP/1.1\r\nContent-Length: 0\r\n\r\n"));
    }

    @Test
    public void acceptsRepeatedEqualLengths() throws IOException {
        Assert.assertEquals("POST|/|ok", echo("POST / HTTP/1.1\r\nContent-Length: 2\r\nContent-Length: 2\r\n\r\nok"));
    }

    @Test
    public void joinsChunkedBody() throws IOException {
        Assert.assertEquals("POST|/|abc0123456789", echo("POST / HTTP/1.1\r\nTransfer-Encoding: chunked\r\n\r\n"
                + "3\r\nabc\r\n0A;x=1\r\n0123456789\r\n0\r\nX-T: 1\r\n\r\n"));
    }

    @Test
    public void rejectsRequestLineWithoutVersion() throws IOException {
        assertStatus(400, "GET /\r\n\r\n");
    }

    @Test
    public void rejectsRequestLineWithExtraSpace() throws IOException {
        assertStatus(400, "GET  / HTTP/1.1\r\n\r\n");
    }

    @Test
    public void rejectsMalformedMethod() throws IOException {
        assertStatus(400, "G@T / HTTP/1.1\r\n\r\n");
    }

    @Test
    public void rejectsAbsoluteTarget() throws IOException {
        assertStatus(400, "GET http://example.com/ HTTP/1.1\r\n\r\n");
    }

    @Test
    public void rejectsNonAsciiTarget() throws IOException {
        assertStatus(400, "GET /\u00e9 HTTP/1.1\r\n\r\n");
    }

    @Test
    public void rejectsUnknownProtocol() throws IOException {
        assertStatus(400, "GET / FTP/1.1\r\n\r\n");
    }

    @Test
    public void rejectsHttp2() throws IOException {
        assertStatus(505, "PRI * HTTP/2.0\r\n\r\n");
    }

    @Test
    public void rejectsHttp12() throws IOException {
        assertStatus(505, "GET / HTTP/1.2\r\n\r\n");
    }

    @Test
    public void rejectsInvalidEscape() throws IOException {
        assertStatus(400, "GET /%zz HTTP/1.1\r\n\r\n");
    }

    @Test
    public void rejectsTruncatedEscape() throws IOException {
        assertStatus(400, "GET /%4 HTTP/1.1\r\n\r\n");
    }

    @Test
    public void rejectsEscapedNul() throws IOException {
        assertStatus(400, "GET /a%00b HTTP/1.1\r\n\r\n");
    }

    @Test
    public void rejectsInvalidUtf8Path() throws IOException {
        assertStatus(400, "GET /%FF HTTP/1.1\r\n\r\n");
    }

    @Test
    public void rejectsBareLineFeed() throws IOException {
        assertStatus(400, "GET / HTTP/1.1\nHost: a\n\n");
    }

    @Test
    public void rejectsBareCarriageReturn() throws IOException {
        assertStatus(400, "GET / HTTP/1.1\r\nA: b\rC: d\r\n\r\n");
    }

    @Test
    public void rejectsHeaderWithoutColon() throws IOException {
        assertStatus(400, "GET / HTTP/1.1\r\nHost\r\n\r\n");
    }

    @Test
    public void rejectsEmptyHeaderName() throws IOException {
        assertStatus(400, "GET / HTTP/1.1\r\n: a\r\n\r\n");
    }

    @Test
    public void rejectsWhitespaceBeforeColon() throws IOException {
        assertStatus(400, "GET / HTTP/1.1\r\nHost : a\r\n\r\n");
    }

    @Test
    public void rejectsFoldedHeader() throws IOException {
        assertStatus(400, "GET / HTTP/1.1\r\nA: b\r\n c\r\n\r\n");
    }

    @Test
    public void rejectsNulInHeaderValue() throws IOException {
        assertStatus(400, "GET / HTTP/1.1\r\nA: b\0c\r\n\r\n");
    }

    @Test
    public void rejectsLengthWithTransferEncoding() throws IOException {
        assertStatus(400, "POST / HTTP/1.1\r\nContent-Length: 3\r\nTransfer-Encoding: chunked\r\n\r\n0\r\n\r\n");
    }

    @Test
    public void rejectsDifferingLengths() throws IOException {
        assertStatus(400, "POST / HTTP/1.1\r\nContent-Length: 3\r\nContent-Length: 4\r\n\r\nabcd");
    }

    @Test
    public void rejectsDifferingLengthsInOneHeader() throws IOException {
        assertStatus(400, "POST / HTTP/1.1\r\nContent-Length: 3, 4\r\n\r\nabcd");
    }

    @Test
    public void rejectsSignedLength() throws IOException {
        assertStatus(400, "POST / HTTP/1.1\r\nContent-Length: +3\r\n\r\nabc");
    }

    @Test
    public void rejectsEmptyLength() throws IOException {
        assertStatus(400, "POST / HTTP/1.1\r\nContent-Length:\r\n\r\nabc");
    }

    @Test
    public void rejectsTransferEncodingInHttp10() throws IOException {
        assertStatus(400, "POST / HTTP/1.0\r\nTransfer-Encoding: chunked\r\n\r\n0\r\n\r\n");
    }

    @Test
    public void rejectsUnsupportedTransferEncoding() throws IOException {
        assertStatus(501, "POST / HTTP/1.1\r\nTransfer-Encoding: gzip, chunked\r\n\r\n");
    }

    @Test
    public void rejectsMalformedChunkSize() throws IOException {
        assertStatus(400, "POST / HTTP/1.1\r\nTransfer-Encoding: chunked\r\n\r\n-1\r\n\r\n");
    }

    @Test
    public void rejectsChunkLongerThanItsSize() throws IOException {
        assertStatus(400, "POST / HTTP/1.1\r\nTransfer-Encoding: chunked\r\n\r\n2\r\nabc\r\n0\r\n\r\n");
    }

    @Test
    public void rejectsPostWithoutLength() throws IOException {
        assertStatus(411, "POST / HTTP/1.1\r\nHost: a\r\n\r\n");
    }

    @Test
    public void rejectsUnknownExpectation() throws IOException {
        assertStatus(417, "POST / HTTP/1.1\r\nContent-Length: 1\r\nExpect: magic\r\n\r\na");
    }

    @Test
    public void joinsRepeatedHeaders() throws IOException {
        String answer = RawClient.exchange(this.port, "GET / HTTP/1.1\r\nX-Echo: a\r\nx-echo: b\r\n\r\n");
        Assert.assertTrue(answer, answer.contains("X-Echo: a, b\r\n"));
    }

    @Test
    public void rejectsBodyThatEndsEarly() throws IOException {
        try (RawClient client = new RawClient(this.port)) {
            client.send("POST / HTTP/1.1\r\nContent-Length: 9\r\n\r\nabc");
            client.endInput();
            String answer = client.readToEnd();
            Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 400 "));
        }
    }

    @Test
    public void asksForBodyWhenClientExpectsIt() throws IOException {
        try (RawClient client = new RawClient(this.port)) {
            client.send("POST / HTTP/1.1\r\nContent-Length: 2\r\nExpect: 100-continue\r\n\r\n");
            Assert.assertEquals("HTTP/1.1 100 Continue\r\n\r\n", client.readUntil("\r\n\r\n"));
            client.send("ok");
            Assert.assertTrue(client.readToEnd().endsWith("POST|/|ok"));
        }
    }

    @Test
    public void answersErrorsWithJson() throws IOException {
        String answer = RawClient.exchange(this.port, "GET /%zz HTTP/1.1\r\n\r\n");
        Assert.assertTrue(answer, answer.endsWith("\r\n\r\n{\"error\":{\"message\":"
                + "\"The path has an invalid percent escape\",\"type\":\"invalid_request_error\"}}"));
    }

    private static void describe(HttpRequest request, HttpExchange exchange) throws IOException {
        HttpResponse response = HttpResponse.json(HttpStatus.OK,
                request.method + "|" + request.path + "|" + request.bodyText());
        String echo = request.header("x-echo");
        exchange.send((echo != null) ? response.withHeader("X-Echo", echo) : response);
    }

    private String echo(String request) throws IOException {
        String answer = RawClient.exchange(this.port, request);
        return answer.substring(answer.indexOf("\r\n\r\n") + "\r\n\r\n".length());
    }

    private void assertStatus(int status, String request) throws IOException {
        String answer = RawClient.exchange(this.port, request);
        Assert.assertTrue(answer, answer.startsWith("HTTP/1.1 " + status + " "));
    }

}
