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

import org.json.JSONArray;
import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatModel;
import app.hxreborn.extension.deepseek.localapi.chat.ChatService;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.server.HttpExchange;
import app.hxreborn.extension.deepseek.localapi.server.HttpHandler;
import app.hxreborn.extension.deepseek.localapi.server.HttpRequest;
import app.hxreborn.extension.deepseek.localapi.server.HttpResponse;
import app.hxreborn.extension.deepseek.localapi.server.HttpStatus;

final class ModelList implements HttpHandler {

    private final ChatService chat;

    ModelList(ChatService chat) {
        this.chat = chat;
    }

    @Override
    public void handle(HttpRequest request, HttpExchange exchange) throws IOException {
        try {
            JSONArray data = new JSONArray();
            for (ChatModel model : this.chat.models()) {
                data.put(json(model));
            }
            send(new JsonFields().with("object", "list").with("data", data).json(), exchange);
        } catch (ChatFailure ex) {
            exchange.send(OpenAiErrors.failure(ex));
        }
    }

    void sendModel(String id, HttpExchange exchange) throws IOException {
        try {
            send(json(model(id)), exchange);
        } catch (ChatFailure ex) {
            exchange.send(OpenAiErrors.failure(ex));
        }
    }

    private ChatModel model(String id) throws ChatFailure {
        for (ChatModel model : this.chat.models()) {
            if (model.id.equals(id)) {
                return model;
            }
        }
        throw new ChatFailure(FailureKind.UNKNOWN_MODEL,
                "This model does not exist. GET /v1/models lists the available models.");
    }

    private static JSONObject json(ChatModel model) {
        return new JsonFields().with("id", model.id)
            .with("object", "model")
            .with("created", 0)
            .with("owned_by", "deepseek")
            .json();
    }

    private static void send(JSONObject json, HttpExchange exchange) throws IOException {
        exchange.send(HttpResponse.json(HttpStatus.OK, json.toString()));
    }

}
