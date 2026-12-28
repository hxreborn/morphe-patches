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
package app.hxreborn.extension.deepseek.localapi.mock;

import java.io.IOException;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.host.StreamScript;
import app.hxreborn.extension.deepseek.localapi.server.HttpExchange;
import app.hxreborn.extension.deepseek.localapi.server.HttpHandler;
import app.hxreborn.extension.deepseek.localapi.server.HttpRequest;
import app.hxreborn.extension.deepseek.localapi.server.HttpResponse;
import app.hxreborn.extension.deepseek.localapi.server.HttpStatus;

final class PromptLog implements StreamScript, HttpHandler {

    private final JSONArray entries = new JSONArray();

    @Override
    public String answerFor(String prompt, boolean thinking) throws InterruptedException {
        String scenario = Scenarios.nameIn(prompt);
        record(scenario, prompt, thinking);
        Thread.sleep(Scenarios.delayMs(scenario));
        return Scenarios.answer(scenario);
    }

    @Override
    public void handle(HttpRequest request, HttpExchange exchange) throws IOException {
        boolean known = "GET".equals(request.method) && "/__mock/log".equals(request.path);
        exchange.send(known ? HttpResponse.json(HttpStatus.OK, json()) : HttpResponse.json(HttpStatus.NOT_FOUND, "{}"));
    }

    private synchronized void record(String scenario, String prompt, boolean thinking) {
        try {
            this.entries
                .put(new JSONObject().put("scenario", scenario).put("prompt", prompt).put("thinking", thinking));
        } catch (JSONException ex) {
            throw new IllegalStateException("Cannot record the prompt", ex);
        }
    }

    private synchronized String json() {
        return this.entries.toString();
    }

}
