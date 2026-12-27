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

import app.hxreborn.extension.deepseek.localapi.chat.ChatEvent;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFinish;
import app.hxreborn.extension.deepseek.localapi.server.HttpExchange;
import app.hxreborn.extension.deepseek.localapi.server.HttpResponse;
import app.hxreborn.extension.deepseek.localapi.server.HttpStatus;

final class WholeAnswer implements CompletionAnswer {

    private final HttpExchange exchange;

    private final CompletionJson json;

    private final ToolCallReader toolCalls;

    private final StringBuilder reasoning = new StringBuilder();

    private final StringBuilder content = new StringBuilder();

    WholeAnswer(HttpExchange exchange, CompletionJson json, ToolOptions tools) {
        this.exchange = exchange;
        this.json = json;
        this.toolCalls = new ToolCallReader(tools);
    }

    @Override
    public void write(ChatEvent event) throws IOException {
        switch (event.kind) {
            case REASONING:
                this.reasoning.append(event.text);
                break;
            case TEXT:
                this.content.append(this.toolCalls.append(event.text));
                break;
            case FINISHED:
                finish(event.finish);
                break;
            case FAILED:
            default:
                this.exchange.send(OpenAiErrors.failure(event.failure));
                break;
        }
    }

    @Override
    public void keepAlive() {
    }

    private void finish(ChatFinish finish) throws IOException {
        AnswerEnd end = this.toolCalls.finish(finish.reason);
        this.content.append(end.text);
        this.exchange.send(HttpResponse.json(HttpStatus.OK,
                this.json.completion(this.reasoning.toString(), this.content.toString(), end.calls, finish)));
    }

}
