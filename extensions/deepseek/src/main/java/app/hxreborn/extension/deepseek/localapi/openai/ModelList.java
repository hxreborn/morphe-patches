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

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatModel;
import app.hxreborn.extension.deepseek.localapi.chat.ChatService;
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
        List<ChatModel> models;
        try {
            models = this.chat.models();
        } catch (ChatFailure ex) {
            exchange.send(OpenAiErrors.failure(ex));
            return;
        }
        exchange.send(HttpResponse.json(HttpStatus.OK, json(models)));
    }

    private static String json(List<ChatModel> models) {
        JSONArray data = new JSONArray();
        for (ChatModel model : models) {
            data.put(new JsonFields().with("id", model.id)
                .with("object", "model")
                .with("created", 0)
                .with("owned_by", "deepseek")
                .json());
        }
        return new JsonFields().with("object", "list").with("data", data).json().toString();
    }

}
