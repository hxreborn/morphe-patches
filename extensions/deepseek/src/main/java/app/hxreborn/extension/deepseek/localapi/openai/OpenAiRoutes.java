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

import app.hxreborn.extension.deepseek.localapi.chat.ChatClock;
import app.hxreborn.extension.deepseek.localapi.chat.ChatService;
import app.hxreborn.extension.deepseek.localapi.server.HttpExchange;
import app.hxreborn.extension.deepseek.localapi.server.HttpHandler;
import app.hxreborn.extension.deepseek.localapi.server.HttpRequest;

public final class OpenAiRoutes implements HttpHandler {

    public static final long KEEP_ALIVE_INTERVAL_MS = 15_000L;

    private static final long MILLISECOND_NS = 1_000_000L;

    private static final String VERSION = "/v1";

    private static final String MODEL_PREFIX = "/models/";

    private static final List<String> READ_METHODS = List.of("GET", "HEAD");

    private final ModelList models;

    private final HttpHandler completions;

    public OpenAiRoutes(ChatService chat, long keepAliveIntervalMs) {
        this(chat, System::currentTimeMillis, () -> System.nanoTime() / MILLISECOND_NS, keepAliveIntervalMs);
    }

    OpenAiRoutes(ChatService chat, ChatClock wallClock, ChatClock elapsedClock, long keepAliveIntervalMs) {
        this.models = new ModelList(chat);
        this.completions = new ChatCompletions(chat, wallClock, elapsedClock, keepAliveIntervalMs);
    }

    @Override
    public void handle(HttpRequest request, HttpExchange exchange) throws IOException {
        String path = withoutVersion(withoutTrailingSlash(request.path));
        if (path.startsWith(MODEL_PREFIX)) {
            String id = path.substring(MODEL_PREFIX.length());
            handleMethods(READ_METHODS, (ignored, answered) -> this.models.sendModel(id, answered), request, exchange);
            return;
        }
        switch (path) {
            case "/models":
                handleMethods(READ_METHODS, this.models, request, exchange);
                break;
            case "/chat/completions":
                handleMethods(List.of("POST"), this.completions, request, exchange);
                break;
            default:
                exchange.send(OpenAiErrors.unknownPath());
                break;
        }
    }

    private static String withoutTrailingSlash(String path) {
        return path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
    }

    private static String withoutVersion(String path) {
        return path.startsWith(VERSION + "/") ? path.substring(VERSION.length()) : path;
    }

    private static void handleMethods(List<String> allowed, HttpHandler handler, HttpRequest request,
            HttpExchange exchange) throws IOException {
        if (allowed.contains(request.method)) {
            handler.handle(request, exchange);
        } else {
            exchange.send(OpenAiErrors.wrongMethod(String.join(", ", allowed)));
        }
    }

}
