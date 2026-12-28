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
import java.util.ArrayList;
import java.util.List;

import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.server.EventStream;
import app.hxreborn.extension.deepseek.localapi.server.HttpExchange;
import app.hxreborn.extension.deepseek.localapi.server.HttpResponse;

final class FakeHttpExchange implements HttpExchange, EventStream {

    private static final int NEVER = -1;

    final List<String> written = new ArrayList<>();

    HttpResponse response;

    boolean streamOpened;

    boolean clientGone;

    int failingWrite = NEVER;

    @Override
    public void send(HttpResponse sent) throws IOException {
        if (this.response != null || this.streamOpened) {
            throw new AssertionError("Answered twice");
        }
        if (this.failingWrite == 0) {
            throw new IOException("Broken pipe");
        }
        this.response = sent;
    }

    @Override
    public EventStream openEventStream() {
        if (this.response != null || this.streamOpened) {
            throw new AssertionError("Answered twice");
        }
        this.streamOpened = true;
        return this;
    }

    @Override
    public boolean clientGone() {
        return this.clientGone;
    }

    @Override
    public void data(String payload) throws IOException {
        write(payload);
    }

    @Override
    public void comment(String text) throws IOException {
        write(": " + text);
    }

    JSONObject responseJson() throws JSONException {
        return new JSONObject(new String(this.response.body, StandardCharsets.UTF_8));
    }

    JSONObject error() throws JSONException {
        return responseJson().getJSONObject("error");
    }

    JSONObject chunk(int index) throws JSONException {
        return new JSONObject(this.written.get(index));
    }

    JSONObject delta(int index) throws JSONException {
        return chunk(index).getJSONArray("choices").getJSONObject(0).getJSONObject("delta");
    }

    private void write(String payload) throws IOException {
        if (this.written.size() == this.failingWrite) {
            throw new IOException("Broken pipe");
        }
        this.written.add(payload);
    }

}
