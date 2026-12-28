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
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

import app.hxreborn.extension.deepseek.localapi.server.RawClient;

public final class RestPracticeTest {

    private static final String KEY = "sk-hx-0123456789abcdef";

    private static final String MODELS = "/v1/models";

    private static final String COMPLETIONS = "/v1/chat/completions";

    private static final String MARKER = "privatemarker";

    @Rule
    public final Timeout timeout = new Timeout(30, TimeUnit.SECONDS);

    private final LocalApi api = new LocalApi(new ScriptedBackend(), () -> KEY, () -> 1_000_000L, (message) -> {
    }, new UnsavedCaptchaHold());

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
    public void hidesRoutesFromCallerWithoutKey() throws IOException {
        String known = keyless("GET", MODELS).body;
        for (RawAnswer answer : List.of(keyless("GET", "/v1/unknown"), keyless("DELETE", MODELS),
                keyless("GET", COMPLETIONS), keyless("PUT", "/"), keyless("GET", "/models"),
                keyless("GET", MODELS + "/fake-chat"), keyless("POST", "/chat/completions"))) {
            Assert.assertEquals(401, answer.status);
            Assert.assertEquals(known, answer.body);
            Assert.assertNull(answer.header("Allow"));
            Assert.assertEquals("Bearer", answer.header("WWW-Authenticate"));
        }
    }

    @Test
    public void answersUnknownPathWith404() throws IOException {
        Assert.assertEquals(404, keyed("GET", "/v1/unknown", "", "").status);
    }

    @Test
    public void namesAllowedMethods() throws IOException {
        RawAnswer models = keyed("DELETE", MODELS, "", "");
        RawAnswer completions = keyed("HEAD", COMPLETIONS, "", "");

        Assert.assertEquals(405, models.status);
        Assert.assertEquals("GET, HEAD", models.header("Allow"));
        Assert.assertEquals(405, completions.status);
        Assert.assertEquals("POST", completions.header("Allow"));
    }

    @Test
    public void answersHeadWithoutBody() throws IOException {
        RawAnswer got = keyed("GET", MODELS, "", "");
        RawAnswer head = keyed("HEAD", MODELS, "", "");

        Assert.assertEquals(200, head.status);
        Assert.assertEquals("", head.body);
        Assert.assertEquals(got.header("Content-Length"), head.header("Content-Length"));
        Assert.assertEquals(got.header("Content-Type"), head.header("Content-Type"));
    }

    @Test
    public void ignoresQueryAndTrailingSlash() throws IOException {
        String models = keyed("GET", MODELS, "", "").body;

        Assert.assertEquals(models, keyed("GET", MODELS + "?limit=2", "", "").body);
        Assert.assertEquals(models, keyed("GET", MODELS + "/?limit=2", "", "").body);
    }

    @Test
    public void refusesForeignHostOnEveryRoute() throws IOException {
        for (String path : List.of(MODELS, "/models", "/models/fake-chat", "/chat/completions")) {
            RawAnswer answer = exchange(
                    "GET " + path + " HTTP/1.1\r\nHost: evil.example\r\nAuthorization: Bearer " + KEY + "\r\n\r\n");
            Assert.assertEquals(path, 403, answer.status);
        }
    }

    @Test
    public void checksKeyBeforeContentType() throws IOException {
        Assert.assertEquals(401, keyless("POST", COMPLETIONS).status);
        Assert.assertEquals(415, keyed("POST", COMPLETIONS, "Content-Type: text/plain\r\n", "{}").status);
    }

    @Test
    public void protectsAndMeasuresEveryJsonAnswer() throws IOException {
        for (RawAnswer answer : List.of(keyed("GET", MODELS, "", ""), keyless("GET", MODELS),
                keyed("GET", "/v1/unknown", "", ""), keyed("POST", COMPLETIONS, "", "{}"),
                exchange("GET /%zz HTTP/1.1\r\n\r\n"))) {
            Assert.assertEquals("no-store", answer.header("Cache-Control"));
            Assert.assertEquals("nosniff", answer.header("X-Content-Type-Options"));
            Assert.assertTrue(answer.header("x-request-id").matches("req_[0-9a-f]{32}"));
            Assert.assertEquals(String.valueOf(answer.body.getBytes(StandardCharsets.UTF_8).length),
                    answer.header("Content-Length"));
        }
    }

    @Test
    public void keepsRequestOutOfErrors() throws IOException {
        String header = "X-Note: " + MARKER + "\r\n";
        String message = "{\"role\":\"user\",\"content\":\"" + MARKER + "\"}";
        for (RawAnswer answer : List.of(keyed("GET", "/v1/" + MARKER, header, ""), keyed(MARKER, MODELS, header, ""),
                keyed("POST", COMPLETIONS, header, MARKER),
                keyed("POST", COMPLETIONS, header, "{\"messages\":[" + message + "]}"),
                keyed("POST", COMPLETIONS, header, "{\"model\":\"fake-chat\",\"n\":2,\"messages\":[" + message + "]}"),
                keyed("POST", COMPLETIONS, header + "Content-Type: text/" + MARKER + "\r\n", message),
                exchange("GET /" + MARKER + " HTTP/1.1\r\nHost: " + MARKER + "\r\n\r\n"),
                exchange("GET / HTTP/1.1\r\nHost: 127.0.0.1\r\nx-api-key: " + MARKER + "\r\n\r\n"),
                exchange("GET /" + MARKER + "%zz HTTP/1.1\r\n\r\n"))) {
            Assert.assertTrue(answer.status >= 400);
            Assert.assertFalse(answer.body, answer.body.contains(MARKER));
        }
    }

    private RawAnswer keyless(String method, String path) throws IOException {
        return request(method, path, "Content-Type: text/plain\r\n", "");
    }

    private RawAnswer keyed(String method, String path, String headers, String body) throws IOException {
        return request(method, path, "Authorization: Bearer " + KEY + "\r\n" + headers, body);
    }

    private RawAnswer request(String method, String path, String headers, String body) throws IOException {
        return exchange(method + " " + path + " HTTP/1.1\r\nHost: 127.0.0.1\r\n" + headers + "Content-Length: "
                + body.length() + "\r\n\r\n" + body);
    }

    private RawAnswer exchange(String request) throws IOException {
        return RawAnswer.parse(RawClient.exchange(this.port, request));
    }

}
