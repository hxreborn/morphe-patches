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
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import app.hxreborn.extension.deepseek.localapi.chat.ChatEvent;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

@RunWith(Parameterized.class)
public final class FailureMappingTest {

    private static final String MESSAGE = "It did not work";

    private static final Map<FailureKind, String> FIXED_MESSAGES = Map.of(FailureKind.SIGNED_OUT,
            "DeepSeek is signed out on this phone. Open DeepSeek and sign in.", FailureKind.VERIFICATION_NEEDED,
            "DeepSeek asks for a captcha, so Local API is paused. Open DeepSeek on the phone, "
                    + "send a message, solve the captcha, then switch Local API off and on.");

    private static final Set<FailureKind> NEVER_RETRIED = Set.of(FailureKind.SIGNED_OUT,
            FailureKind.VERIFICATION_NEEDED);

    private final FakeChatService chat = new FakeChatService();

    private final FakeHttpExchange exchange = new FakeHttpExchange();

    private final FailureKind kind;

    private final int status;

    private final String type;

    private final String code;

    public FailureMappingTest(FailureKind kind, int status, String type, String code) {
        this.kind = kind;
        this.status = status;
        this.type = type;
        this.code = code;
    }

    @Parameterized.Parameters(name = "{0}")
    public static Collection<Object[]> failures() {
        return Arrays
            .asList(new Object[][] { { FailureKind.INVALID_REQUEST, 400, "invalid_request_error", "invalid_request" },
                    { FailureKind.UNKNOWN_MODEL, 404, "invalid_request_error", "model_not_found" },
                    { FailureKind.SIGNED_OUT, 503, "api_error", "deepseek_signed_out" },
                    { FailureKind.VERIFICATION_NEEDED, 503, "api_error", "deepseek_verification_needed" },
                    { FailureKind.NO_NETWORK, 503, "api_error", "no_network" },
                    { FailureKind.RATE_LIMITED, 429, "rate_limit_error", "rate_limit_exceeded" },
                    { FailureKind.UPSTREAM_BUSY, 503, "api_error", "server_busy" },
                    { FailureKind.QUEUE_FULL, 429, "rate_limit_error", "queue_full" },
                    { FailureKind.TIMEOUT, 504, "api_error", "timeout" },
                    { FailureKind.UPSTREAM_ERROR, 502, "api_error", "upstream_error" },
                    { FailureKind.UNAVAILABLE, 503, "api_error", "unavailable" } });
    }

    @Test
    public void answersWholeRequestWithStatus() throws IOException, JSONException {
        this.chat.reply.then(failed());

        RouteCalls.complete(this.chat, this.exchange, RouteCalls.WHOLE);

        assertHttpError();
    }

    @Test
    public void answersStreamRequestWithStatusBeforeFirstText() throws IOException, JSONException {
        this.chat.reply.thenEmptyPolls(14).then(failed());

        RouteCalls.complete(this.chat, this.exchange, RouteCalls.STREAMED);

        assertHttpError();
    }

    @Test
    public void endsOpenStreamWithErrorEvent() throws IOException, JSONException {
        this.chat.reply.then(ChatEvent.text("Hel")).then(failed());

        RouteCalls.complete(this.chat, this.exchange, RouteCalls.STREAMED);

        Assert.assertEquals(3, this.exchange.written.size());
        assertError(this.exchange.chunk(2).getJSONObject("error"));
    }

    @Test
    public void answersLateFailureWithStatusWhenStreamIsStillClosed() throws IOException, JSONException {
        this.chat.reply.thenEmptyPolls(14).thenAfter(1500L, failed());

        RouteCalls.complete(this.chat, this.exchange, RouteCalls.STREAMED);

        assertHttpError();
    }

    @Test
    public void endsWaitingStreamWithErrorEvent() throws IOException, JSONException {
        this.chat.reply.thenEmptyPolls(15).then(failed());

        RouteCalls.complete(this.chat, this.exchange, RouteCalls.STREAMED);

        Assert.assertEquals(2, this.exchange.written.size());
        Assert.assertEquals(": keep-alive", this.exchange.written.get(0));
        assertError(this.exchange.chunk(1).getJSONObject("error"));
    }

    private ChatEvent failed() {
        return ChatEvent.failed(new ChatFailure(this.kind, MESSAGE, 1500L));
    }

    private void assertHttpError() throws JSONException {
        Assert.assertEquals(this.status, this.exchange.response.status);
        Assert.assertEquals(NEVER_RETRIED.contains(this.kind) ? null : "2",
                this.exchange.response.headers.get("Retry-After"));
        assertError(this.exchange.error());
    }

    private void assertError(JSONObject error) throws JSONException {
        Assert.assertEquals(FIXED_MESSAGES.getOrDefault(this.kind, MESSAGE), error.getString("message"));
        Assert.assertEquals(this.type, error.getString("type"));
        Assert.assertEquals(this.code, error.getString("code"));
        Assert.assertTrue(error.isNull("param"));
    }

}
