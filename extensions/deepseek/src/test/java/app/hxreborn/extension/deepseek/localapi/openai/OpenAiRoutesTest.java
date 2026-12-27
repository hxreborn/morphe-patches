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
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatModel;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

public final class OpenAiRoutesTest {

    private static final String MODELS = "/v1/models";

    private final FakeChatService chat = new FakeChatService();

    private final FakeHttpExchange exchange = new FakeHttpExchange();

    @Test
    public void listsModelsInOrder() throws IOException, JSONException {
        this.chat.models = List.of(new ChatModel("deepseek-chat", false), new ChatModel("deepseek-reasoner", true));

        RouteCalls.call(this.chat, this.exchange, "GET", MODELS, "");

        JSONArray data = this.exchange.responseJson().getJSONArray("data");
        Assert.assertEquals("deepseek-chat", data.getJSONObject(0).getString("id"));
        Assert.assertEquals("deepseek-reasoner", data.getJSONObject(1).getString("id"));
    }

    @Test
    public void writesModelFields() throws IOException, JSONException {
        this.chat.models = List.of(new ChatModel("deepseek-chat", false));

        RouteCalls.call(this.chat, this.exchange, "GET", MODELS, "");

        String expected = "{\"object\":\"list\",\"data\":[{\"id\":\"deepseek-chat\",\"object\":\"model\",\"created\":0,"
                + "\"owned_by\":\"deepseek\"}]}";
        Assert.assertEquals(200, this.exchange.response.status);
        JsonAssert.assertSame(expected, this.exchange.responseJson());
    }

    @Test
    public void reportsModelsFailure() throws IOException, JSONException {
        this.chat.modelsFailure = new ChatFailure(FailureKind.SIGNED_OUT, "Sign in to DeepSeek");

        RouteCalls.call(this.chat, this.exchange, "GET", MODELS, "");

        Assert.assertEquals(503, this.exchange.response.status);
        Assert.assertEquals("deepseek_signed_out", this.exchange.error().getString("code"));
    }

    @Test
    public void answersUnknownPathWith404() throws IOException, JSONException {
        RouteCalls.call(this.chat, this.exchange, "GET", "/v1/embeddings", "");

        Assert.assertEquals(404, this.exchange.response.status);
        Assert.assertEquals("unknown_url", this.exchange.error().getString("code"));
    }

    @Test
    public void answersPostOnModelsWith405() throws IOException {
        RouteCalls.call(this.chat, this.exchange, "POST", MODELS, "{}");

        Assert.assertEquals(405, this.exchange.response.status);
        Assert.assertEquals("GET, HEAD", this.exchange.response.headers.get("Allow"));
    }

    @Test
    public void answersHeadOnModelsLikeGet() throws IOException {
        FakeHttpExchange got = new FakeHttpExchange();

        RouteCalls.call(this.chat, got, "GET", MODELS, "");
        RouteCalls.call(this.chat, this.exchange, "HEAD", MODELS, "");

        Assert.assertEquals(200, this.exchange.response.status);
        Assert.assertEquals(got.response.headers, this.exchange.response.headers);
        Assert.assertArrayEquals(got.response.body, this.exchange.response.body);
    }

    @Test
    public void ignoresTrailingSlash() throws IOException {
        FakeHttpExchange refused = new FakeHttpExchange();

        RouteCalls.call(this.chat, this.exchange, "GET", MODELS + "/", "");
        RouteCalls.call(this.chat, refused, "POST", "/v1/chat/completions/", "[]");

        Assert.assertEquals(200, this.exchange.response.status);
        Assert.assertEquals(400, refused.response.status);
    }

    @Test
    public void answersGetOnCompletionsWith405() throws IOException {
        RouteCalls.call(this.chat, this.exchange, "GET", "/v1/chat/completions", "");

        Assert.assertEquals(405, this.exchange.response.status);
        Assert.assertEquals("POST", this.exchange.response.headers.get("Allow"));
    }

    @Test
    public void refusesInvalidBodyBeforeOpeningChat() throws IOException, JSONException {
        RouteCalls.complete(this.chat, this.exchange, "[]");

        Assert.assertEquals(400, this.exchange.response.status);
        Assert.assertEquals("invalid_request", this.exchange.error().getString("code"));
        Assert.assertNull(this.chat.opened);
    }

}
