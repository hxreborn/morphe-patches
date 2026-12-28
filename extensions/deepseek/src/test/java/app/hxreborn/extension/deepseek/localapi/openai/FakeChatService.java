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

import java.util.List;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatModel;
import app.hxreborn.extension.deepseek.localapi.chat.ChatReply;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRequest;
import app.hxreborn.extension.deepseek.localapi.chat.ChatService;

final class FakeChatService implements ChatService {

    final FakeClock clock = new FakeClock(0L);

    final FakeChatReply reply = new FakeChatReply(this.clock);

    List<ChatModel> models = List.of();

    ChatFailure modelsFailure;

    ChatRequest opened;

    @Override
    public List<ChatModel> models() throws ChatFailure {
        if (this.modelsFailure != null) {
            throw this.modelsFailure;
        }
        return this.models;
    }

    @Override
    public ChatReply open(ChatRequest request) {
        this.opened = request;
        return this.reply;
    }

}
