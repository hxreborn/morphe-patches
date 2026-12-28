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

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.server.HttpResponse;

public final class OpenAiErrorsTest {

    @Test
    public void writesAllFourErrorFields() throws JSONException {
        String expected = "{\"error\":{\"message\":\"Slow down\",\"type\":\"rate_limit_error\","
                + "\"param\":null,\"code\":\"queue_full\"}}";

        HttpResponse response = OpenAiErrors.failure(new ChatFailure(FailureKind.QUEUE_FULL, "Slow down"));

        JsonAssert.assertSame(expected, json(response));
    }

    @Test
    public void writesMessageWhenFailureHasNone() throws JSONException {
        HttpResponse response = OpenAiErrors.failure(new ChatFailure(FailureKind.UPSTREAM_ERROR, null));

        Assert.assertEquals("The request failed.", json(response).getJSONObject("error").getString("message"));
    }

    @Test
    public void givesTemporaryFailureWithoutDelayDefaultRetryAfter() {
        for (FailureKind kind : List.of(FailureKind.RATE_LIMITED, FailureKind.QUEUE_FULL, FailureKind.UPSTREAM_BUSY,
                FailureKind.NO_NETWORK, FailureKind.UNAVAILABLE)) {
            Assert.assertEquals(kind.name(), "30", retryAfter(kind, 0L));
        }
    }

    @Test
    public void omitsRetryAfterWhereWaitingDoesNotHelp() {
        for (FailureKind kind : List.of(FailureKind.SIGNED_OUT, FailureKind.VERIFICATION_NEEDED,
                FailureKind.INVALID_REQUEST, FailureKind.UNKNOWN_MODEL, FailureKind.UPSTREAM_ERROR,
                FailureKind.TIMEOUT)) {
            Assert.assertNull(kind.name(), retryAfter(kind, 0L));
        }
    }

    @Test
    public void tellsClientsNotToRetryWhereRetryCannotHelp() {
        List<FailureKind> hopeless = List.of(FailureKind.SIGNED_OUT, FailureKind.VERIFICATION_NEEDED,
                FailureKind.TIMEOUT);
        for (FailureKind kind : FailureKind.values()) {
            Assert.assertEquals(kind.name(), hopeless.contains(kind) ? "false" : null,
                    OpenAiErrors.failure(new ChatFailure(kind, "Failed")).headers.get("x-should-retry"));
        }
    }

    @Test
    public void roundsRetryAfterUp() {
        Assert.assertEquals("2", retryAfter(FailureKind.RATE_LIMITED, 1001L));
        Assert.assertEquals("1", retryAfter(FailureKind.RATE_LIMITED, 1L));
    }

    @Test
    public void keepsWholeSecondsOfRetryAfter() {
        Assert.assertEquals("3", retryAfter(FailureKind.RATE_LIMITED, 3000L));
    }

    @Test
    public void rejectsMissingKey() throws JSONException {
        assertError(OpenAiErrors.missingKey(), 401, "authentication_error", "invalid_api_key");
    }

    @Test
    public void rejectsWrongKey() throws JSONException {
        assertError(OpenAiErrors.wrongKey(), 401, "authentication_error", "invalid_api_key");
    }

    @Test
    public void namesBearerSchemeWithEveryKeyRefusal() {
        Assert.assertEquals("Bearer", OpenAiErrors.missingKey().headers.get("WWW-Authenticate"));
        Assert.assertEquals("Bearer", OpenAiErrors.wrongKey().headers.get("WWW-Authenticate"));
    }

    @Test
    public void rejectsForeignHost() throws JSONException {
        assertError(OpenAiErrors.foreignHost(), 403, "permission_error", "foreign_host");
        Assert.assertEquals("The Host header must name 127.0.0.1.",
                json(OpenAiErrors.foreignHost()).getJSONObject("error").getString("message"));
    }

    @Test
    public void rejectsCrossOrigin() throws JSONException {
        assertError(OpenAiErrors.crossOrigin(), 403, "permission_error", "cross_origin");
    }

    private static String retryAfter(FailureKind kind, long retryAfterMs) {
        return OpenAiErrors.failure(new ChatFailure(kind, "Failed", retryAfterMs)).headers.get("Retry-After");
    }

    private static void assertError(HttpResponse response, int status, String type, String code) throws JSONException {
        JSONObject error = json(response).getJSONObject("error");
        Assert.assertEquals(status, response.status);
        Assert.assertEquals(type, error.getString("type"));
        Assert.assertEquals(code, error.getString("code"));
    }

    private static JSONObject json(HttpResponse response) throws JSONException {
        return new JSONObject(new String(response.body, StandardCharsets.UTF_8));
    }

}
