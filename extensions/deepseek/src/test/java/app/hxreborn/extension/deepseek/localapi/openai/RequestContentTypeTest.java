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
package app.hxreborn.extension.deepseek.localapi.openai;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.json.JSONException;
import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.server.HttpRequest;

public final class RequestContentTypeTest {

    private static final String INVALID_JSON = "[]";

    @Test
    public void acceptsJson() throws IOException {
        for (String type : List.of("application/json", "application/json; charset=utf-8", "application/json;charset=x",
                "Application/JSON ; Charset=UTF-8", "application/vnd.api+json", "application/problem+JSON; a=b")) {
            Assert.assertEquals(type, 400, statusFor(Map.of("Content-Type", type)));
        }
    }

    @Test
    public void acceptsMissingType() throws IOException {
        Assert.assertEquals(400, statusFor(Map.of()));
    }

    @Test
    public void refusesOtherTypesBeforeParsing() throws IOException {
        for (String type : List.of("text/plain", "application/x-www-form-urlencoded", "multipart/form-data; boundary=a",
                "text/json", "application/jsonp", "application/json-seq", "application/+json",
                "text/plain; a=application/json", "application/json, text/plain", "")) {
            Assert.assertEquals(type, 415, statusFor(Map.of("Content-Type", type)));
        }
    }

    @Test
    public void writesOpenAiErrorWithoutTheSentType() throws IOException, JSONException {
        FakeHttpExchange exchange = send(Map.of("Content-Type", "text/private"));

        JsonAssert.assertSame(
                "{\"error\":{\"message\":\"The Content-Type must be application/json.\","
                        + "\"type\":\"invalid_request_error\",\"param\":null,\"code\":\"unsupported_media_type\"}}",
                exchange.responseJson());
    }

    private static int statusFor(Map<String, String> headers) throws IOException {
        return send(headers).response.status;
    }

    private static FakeHttpExchange send(Map<String, String> headers) throws IOException {
        FakeHttpExchange exchange = new FakeHttpExchange();
        RouteCalls.call(new FakeChatService(), exchange, new HttpRequest("POST", "/v1/chat/completions", headers,
                INVALID_JSON.getBytes(StandardCharsets.UTF_8)));
        return exchange;
    }

}
