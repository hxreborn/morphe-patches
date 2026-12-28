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
import java.util.Map;

import app.hxreborn.extension.deepseek.localapi.server.HttpRequest;

final class RouteCalls {

    static final long NOW_MS = 1_700_000_000_999L;

    static final String WHOLE = "{\"model\":\"deepseek-chat\",\"messages\":[{\"role\":\"user\",\"content\":\"Hi\"}]}";

    static final String STREAMED = with("\"stream\":true");

    static final String STREAMED_WITH_USAGE = with("\"stream\":true,\"stream_options\":{\"include_usage\":true}");

    private RouteCalls() {
    }

    static String with(String fields) {
        return WHOLE.substring(0, WHOLE.length() - 1) + "," + fields + "}";
    }

    static void complete(FakeChatService chat, FakeHttpExchange exchange, String body) throws IOException {
        call(chat, exchange, "POST", "/v1/chat/completions", body);
    }

    static void call(FakeChatService chat, FakeHttpExchange exchange, String method, String path, String body)
            throws IOException {
        call(chat, exchange, new HttpRequest(method, path, Map.of(), body.getBytes(StandardCharsets.UTF_8)));
    }

    static void call(FakeChatService chat, FakeHttpExchange exchange, HttpRequest request) throws IOException {
        new OpenAiRoutes(chat, new FakeClock(NOW_MS), chat.clock, OpenAiRoutes.KEEP_ALIVE_INTERVAL_MS).handle(request,
                exchange);
    }

}
